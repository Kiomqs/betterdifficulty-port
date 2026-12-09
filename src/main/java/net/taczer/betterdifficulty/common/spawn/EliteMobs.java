package net.taczer.betterdifficulty.common.spawn;

import java.util.Optional;
import net.minecraft.world.entity.EntityTypes;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.level.storage.loot.LootParams.Builder;
import net.minecraft.server.MinecraftServer;
import net.taczer.betterdifficulty.common.api.GameStage;

public final class EliteMobs {
   public static final String TAG = "bd_elite";
   static final String SUMMONED_TAG = "bd_elite_summoned";
   static final float EXPERT_CHANCE = 0.04F;
   static final float MASTER_CHANCE = 0.08F;
   static final float MASTER_SECOND_TRAIT_CHANCE = 0.5F;
   static final double HEALTH_BONUS = 0.5;
   static final float VAMPIRIC_HEAL_RATIO = 0.5F;
   static final int SUMMONED_HELPERS = 2;
   static final int EXPLOSION_DELAY_TICKS = 30;
   static final float EXPLOSION_POWER = 2.5F;
   static final int EXTRA_XP_MULTIPLIER = 2;
   private static final int PARTICLE_INTERVAL_TICKS = 10;
   private static final double PARTICLE_RANGE = 24.0;
   private static final Set<EntityType<?>> EXCLUDED = Set.of(
      EntityTypes.WITHER,
      EntityTypes.WARDEN,
      EntityTypes.ELDER_GUARDIAN,
      EntityTypes.GIANT,
      EntityTypes.VEX,
      EntityTypes.ENDERMITE,
      EntityTypes.SILVERFISH
   );
   private static final List<EliteMobs.PendingExplosion> PENDING_EXPLOSIONS = new ArrayList<>();

   private EliteMobs() {
   }

   public static boolean isElite(Entity entity) {
      return entity.entityTags().contains("bd_elite");
   }

   public static void tryApply(ServerLevel level, Monster monster, GameStage stage) {
      if (stage.atLeast(GameStage.EXPERT) && !EXCLUDED.contains(monster.getType()) && !monster.hasCustomName()) {
         float chance = stage == GameStage.MASTER ? 0.08F : 0.04F;
         if (!(level.getRandom().nextFloat() >= chance)) {
            List<EliteMobs.Trait> pool = new ArrayList<>(List.of(EliteMobs.Trait.values()));
            if (monster instanceof Creeper) {
               pool.remove(EliteMobs.Trait.EXPLOSIVE);
            }

            int count = stage == GameStage.MASTER && level.getRandom().nextFloat() < 0.5F ? 2 : 1;
            List<EliteMobs.Trait> traits = new ArrayList<>();

            for (int i = 0; i < count; i++) {
               traits.add(pool.remove(level.getRandom().nextInt(pool.size())));
            }

            makeElite(monster, traits);
         }
      }
   }

   static void makeElite(Mob mob, List<EliteMobs.Trait> traits) {
      mob.addTag("bd_elite");
      traits.forEach(trait -> mob.addTag(trait.tag()));
      addModifier(mob, Attributes.MAX_HEALTH, "elite_health", 0.5, Operation.ADD_MULTIPLIED_BASE);
      if (traits.contains(EliteMobs.Trait.ARMORED)) {
         addModifier(mob, Attributes.ARMOR, "elite_armor", 6.0, Operation.ADD_VALUE);
         addModifier(mob, Attributes.ARMOR_TOUGHNESS, "elite_armor_toughness", 2.0, Operation.ADD_VALUE);
         addModifier(mob, Attributes.KNOCKBACK_RESISTANCE, "elite_knockback_resistance", 0.5, Operation.ADD_VALUE);
      }

      if (traits.contains(EliteMobs.Trait.SWIFT)) {
         addModifier(mob, Attributes.MOVEMENT_SPEED, "elite_speed", 0.3, Operation.ADD_MULTIPLIED_BASE);
      }

      mob.setHealth(mob.getMaxHealth());
      MutableComponent traitNames = Component.empty();

      for (int i = 0; i < traits.size(); i++) {
         if (i > 0) {
            traitNames.append(" ");
         }

         traitNames.append(Component.translatable(traits.get(i).translationKey()));
      }

      mob.setCustomName(
         Component.translatable("betterdifficulty.elite.name", new Object[]{traitNames, mob.getType().getDescription()}).withStyle(ChatFormatting.GOLD)
      );
   }

   public static void afterDamage(LivingEntity victim, DamageSource source, float damage) {
      if (!(damage <= 0.0F) && victim.level() instanceof ServerLevel level) {
         if (source.getEntity() instanceof Mob attacker && attacker != victim && attacker.isAlive() && EliteMobs.Trait.VAMPIRIC.isOn(attacker)) {
            attacker.heal(damage * 0.5F);
         }

         if (victim instanceof Mob elite
            && elite.isAlive()
            && EliteMobs.Trait.SUMMONER.isOn(elite)
            && source.getEntity() instanceof LivingEntity attacker
            && attacker != victim
            && elite.addTag("bd_elite_summoned")) {
            summonHelpers(level, elite, attacker);
         }
      }
   }

   private static void summonHelpers(ServerLevel level, Mob elite, LivingEntity attacker) {
      for (int i = 0; i < 2; i++) {
         if (elite.getType().create(level, EntitySpawnReason.EVENT) instanceof Mob helper) {
            Vec3 free = SpawnHelpers.findFreeSpot(level, helper.getType(), elite.position(), 2.0);
            Vec3 spot = free != null ? free : elite.position();
            helper.snapTo(spot.x, spot.y, spot.z, level.getRandom().nextFloat() * 360.0F, 0.0F);
            helper.addTag("bd_spawn_processed");
            helper.finalizeSpawn(level, level.getCurrentDifficultyAt(BlockPos.containing(spot)), EntitySpawnReason.REINFORCEMENT, null);
            helper.setTarget(attacker);
            level.addFreshEntityWithPassengers(helper);
         }
      }

      level.sendParticles(
         ParticleTypes.WITCH, elite.getX(), elite.getY() + elite.getBbHeight() * 0.5, elite.getZ(), 20, 0.6, 0.6, 0.6, 0.1
      );
      level.playSound(null, elite.blockPosition(), SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.HOSTILE, 1.0F, 1.0F);
   }

   public static void onDeath(LivingEntity entity) {
      if (entity.level() instanceof ServerLevel level && EliteMobs.Trait.EXPLOSIVE.isOn(entity)) {
         level.playSound(null, entity.blockPosition(), SoundEvents.CREEPER_PRIMED, SoundSource.HOSTILE, 1.0F, 0.5F);
         MinecraftServer server = level.getServer();
         PENDING_EXPLOSIONS.add(new EliteMobs.PendingExplosion(server, level.dimension(), entity.position(), server.getTickCount() + 30));
      }
   }

   public static void rewardKill(ServerLevel level, LivingEntity killed, ServerPlayer killer) {
      if (isElite(killed) && lootTableOf(killed).isPresent()) {
         LootTable lootTable = level.getServer().reloadableRegistries().getLootTable(lootTableOf(killed).get());
         LootParams params = new Builder(level)
            .withParameter(LootContextParams.THIS_ENTITY, killed)
            .withParameter(LootContextParams.ORIGIN, killed.position())
            .withParameter(LootContextParams.DAMAGE_SOURCE, level.damageSources().playerAttack(killer))
            .withOptionalParameter(LootContextParams.ATTACKING_ENTITY, killer)
            .withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, killer)
            .withOptionalParameter(LootContextParams.LAST_DAMAGE_PLAYER, killer)
            .create(LootContextParamSets.ENTITY);
         for (ItemStack extra : lootTable.getRandomItems(params, killed.getLootTableSeed())) {
killed.spawnAtLocation(level, extra);
}

         int experiencex = killed.getExperienceReward(level, killer) * 2;
         if (experiencex > 0) {
            ExperienceOrb.award(level, killed.position(), experiencex);
         }
      }
   }

   public static Optional<ResourceKey<LootTable>> lootTableOf(LivingEntity entity) {
      return entity instanceof Mob mob ? mob.getLootTable() : entity.getType().getDefaultLootTable();
   }

   public static void tick(MinecraftServer server) {
      int now = server.getTickCount();
      if (!PENDING_EXPLOSIONS.isEmpty()) {
         List<EliteMobs.PendingExplosion> due = new ArrayList<>();
         PENDING_EXPLOSIONS.removeIf(explosion -> explosion.server() != server);
         PENDING_EXPLOSIONS.removeIf(explosion -> explosion.dueTick() <= now && due.add(explosion));

         for (EliteMobs.PendingExplosion explosion : due) {
            ServerLevel level = server.getLevel(explosion.dimension());
            if (level != null) {
               Vec3 pos = explosion.position();
               level.explode(null, pos.x, pos.y, pos.z, 2.5F, ExplosionInteraction.MOB);
            }
         }
      }

      if (now % 10 == 0) {
         Set<Mob> shown = new HashSet<>();

         for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            ServerLevel level = player.level();

            for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(24.0), EliteMobs::isElite)) {
               if (shown.add(mob)) {
                  for (EliteMobs.Trait trait : EliteMobs.Trait.values()) {
                     if (trait.isOn(mob)) {
                        level.sendParticles(
                           trait.particle,
                           mob.getX(),
                           mob.getY() + mob.getBbHeight() * 0.6,
                           mob.getZ(),
                           2,
                           mob.getBbWidth() * 0.4,
                           mob.getBbHeight() * 0.3,
                           mob.getBbWidth() * 0.4,
                           0.0
                        );
                     }
                  }
               }
            }
         }
      }
   }

   private static void addModifier(Mob mob, Holder<Attribute> attribute, String name, double amount, Operation operation) {
      AttributeInstance instance = mob.getAttribute(attribute);
      Identifier id = Identifier.fromNamespaceAndPath("betterdifficulty", name);
      if (instance != null && !instance.hasModifier(id)) {
         instance.addPermanentModifier(new AttributeModifier(id, amount, operation));
      }
   }

   private record PendingExplosion(MinecraftServer server, ResourceKey<Level> dimension, Vec3 position, int dueTick) {
   }

   public static enum Trait {
      ARMORED("armored", ParticleTypes.CRIT),
      SWIFT("swift", ParticleTypes.CLOUD),
      VAMPIRIC("vampiric", ParticleTypes.DAMAGE_INDICATOR),
      EXPLOSIVE("explosive", ParticleTypes.SMOKE),
      SUMMONER("summoner", ParticleTypes.WITCH);

      private final String id;
      private final SimpleParticleType particle;

      private Trait(String id, SimpleParticleType particle) {
         this.id = id;
         this.particle = particle;
      }

      public String tag() {
         return "bd_elite_" + this.id;
      }

      public boolean isOn(Entity entity) {
         return entity.entityTags().contains(this.tag());
      }

      String translationKey() {
         return "betterdifficulty.elite.trait." + this.id;
      }
   }
}
