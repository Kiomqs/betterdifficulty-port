package net.taczer.betterdifficulty.common.spawn;

import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.class_124;
import net.minecraft.class_1282;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1303;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1320;
import net.minecraft.class_1322;
import net.minecraft.class_1324;
import net.minecraft.class_1548;
import net.minecraft.class_1588;
import net.minecraft.class_173;
import net.minecraft.class_1799;
import net.minecraft.class_181;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2398;
import net.minecraft.class_2400;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3730;
import net.minecraft.class_5134;
import net.minecraft.class_52;
import net.minecraft.class_5250;
import net.minecraft.class_5321;
import net.minecraft.class_6880;
import net.minecraft.class_8567;
import net.minecraft.class_1322.class_1323;
import net.minecraft.class_1937.class_7867;
import net.minecraft.class_8567.class_8568;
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
   private static final Set<class_1299<?>> EXCLUDED = Set.of(
      class_1299.field_6119,
      class_1299.field_38095,
      class_1299.field_6086,
      class_1299.field_6095,
      class_1299.field_6059,
      class_1299.field_6128,
      class_1299.field_6125
   );
   private static final List<EliteMobs.PendingExplosion> PENDING_EXPLOSIONS = new ArrayList<>();

   private EliteMobs() {
   }

   public static boolean isElite(class_1297 entity) {
      return entity.method_5752().contains("bd_elite");
   }

   public static void tryApply(class_3218 level, class_1588 monster, GameStage stage) {
      if (stage.atLeast(GameStage.EXPERT) && !EXCLUDED.contains(monster.method_5864()) && !monster.method_16914()) {
         float chance = stage == GameStage.MASTER ? 0.08F : 0.04F;
         if (!(level.field_9229.method_43057() >= chance)) {
            List<EliteMobs.Trait> pool = new ArrayList<>(List.of(EliteMobs.Trait.values()));
            if (monster instanceof class_1548) {
               pool.remove(EliteMobs.Trait.EXPLOSIVE);
            }

            int count = stage == GameStage.MASTER && level.field_9229.method_43057() < 0.5F ? 2 : 1;
            List<EliteMobs.Trait> traits = new ArrayList<>();

            for (int i = 0; i < count; i++) {
               traits.add(pool.remove(level.field_9229.method_43048(pool.size())));
            }

            makeElite(monster, traits);
         }
      }
   }

   static void makeElite(class_1308 mob, List<EliteMobs.Trait> traits) {
      mob.method_5780("bd_elite");
      traits.forEach(trait -> mob.method_5780(trait.tag()));
      addModifier(mob, class_5134.field_23716, "elite_health", 0.5, class_1323.field_6330);
      if (traits.contains(EliteMobs.Trait.ARMORED)) {
         addModifier(mob, class_5134.field_23724, "elite_armor", 6.0, class_1323.field_6328);
         addModifier(mob, class_5134.field_23725, "elite_armor_toughness", 2.0, class_1323.field_6328);
         addModifier(mob, class_5134.field_23718, "elite_knockback_resistance", 0.5, class_1323.field_6328);
      }

      if (traits.contains(EliteMobs.Trait.SWIFT)) {
         addModifier(mob, class_5134.field_23719, "elite_speed", 0.3, class_1323.field_6330);
      }

      mob.method_6033(mob.method_6063());
      class_5250 traitNames = class_2561.method_43473();

      for (int i = 0; i < traits.size(); i++) {
         if (i > 0) {
            traitNames.method_27693(" ");
         }

         traitNames.method_10852(class_2561.method_43471(traits.get(i).translationKey()));
      }

      mob.method_5665(
         class_2561.method_43469("betterdifficulty.elite.name", new Object[]{traitNames, mob.method_5864().method_5897()}).method_27692(class_124.field_1065)
      );
   }

   public static void afterDamage(class_1309 victim, class_1282 source, float damage) {
      if (!(damage <= 0.0F) && victim.method_37908() instanceof class_3218 level) {
         if (source.method_5529() instanceof class_1308 attacker && attacker != victim && attacker.method_5805() && EliteMobs.Trait.VAMPIRIC.isOn(attacker)) {
            attacker.method_6025(damage * 0.5F);
         }

         if (victim instanceof class_1308 elite
            && elite.method_5805()
            && EliteMobs.Trait.SUMMONER.isOn(elite)
            && source.method_5529() instanceof class_1309 attacker
            && attacker != victim
            && elite.method_5780("bd_elite_summoned")) {
            summonHelpers(level, elite, attacker);
         }
      }
   }

   private static void summonHelpers(class_3218 level, class_1308 elite, class_1309 attacker) {
      for (int i = 0; i < 2; i++) {
         if (elite.method_5864().method_5883(level) instanceof class_1308 helper) {
            class_243 free = SpawnHelpers.findFreeSpot(level, helper.method_5864(), elite.method_19538(), 2.0);
            class_243 spot = free != null ? free : elite.method_19538();
            helper.method_5808(spot.field_1352, spot.field_1351, spot.field_1350, level.field_9229.method_43057() * 360.0F, 0.0F);
            helper.method_5780("bd_spawn_processed");
            helper.method_5943(level, level.method_8404(class_2338.method_49638(spot)), class_3730.field_16463, null);
            helper.method_5980(attacker);
            level.method_30771(helper);
         }
      }

      level.method_14199(
         class_2398.field_11249, elite.method_23317(), elite.method_23318() + elite.method_17682() * 0.5, elite.method_23321(), 20, 0.6, 0.6, 0.6, 0.1
      );
      level.method_8396(null, elite.method_24515(), class_3417.field_15193, class_3419.field_15251, 1.0F, 1.0F);
   }

   public static void onDeath(class_1309 entity) {
      if (entity.method_37908() instanceof class_3218 level && EliteMobs.Trait.EXPLOSIVE.isOn(entity)) {
         level.method_8396(null, entity.method_24515(), class_3417.field_15057, class_3419.field_15251, 1.0F, 0.5F);
         MinecraftServer server = level.method_8503();
         PENDING_EXPLOSIONS.add(new EliteMobs.PendingExplosion(server, level.method_27983(), entity.method_19538(), server.method_3780() + 30));
      }
   }

   public static void rewardKill(class_3218 level, class_1309 killed, class_3222 killer) {
      if (isElite(killed)) {
         class_52 lootTable = level.method_8503().method_58576().method_58295(killed.method_5989());
         class_8567 params = new class_8568(level)
            .method_51874(class_181.field_1226, killed)
            .method_51874(class_181.field_24424, killed.method_19538())
            .method_51874(class_181.field_1231, level.method_48963().method_48802(killer))
            .method_51877(class_181.field_1230, killer)
            .method_51877(class_181.field_1227, killer)
            .method_51877(class_181.field_1233, killer)
            .method_51875(class_173.field_1173);
         ObjectListIterator experience = lootTable.method_51879(params, killed.method_51851()).iterator();

         while (experience.hasNext()) {
            class_1799 extra = (class_1799)experience.next();
            killed.method_5775(extra);
         }

         int experiencex = killed.method_59923(level, killer) * 2;
         if (experiencex > 0) {
            class_1303.method_31493(level, killed.method_19538(), experiencex);
         }
      }
   }

   public static void tick(MinecraftServer server) {
      int now = server.method_3780();
      if (!PENDING_EXPLOSIONS.isEmpty()) {
         List<EliteMobs.PendingExplosion> due = new ArrayList<>();
         PENDING_EXPLOSIONS.removeIf(explosion -> explosion.server() != server);
         PENDING_EXPLOSIONS.removeIf(explosion -> explosion.dueTick() <= now && due.add(explosion));

         for (EliteMobs.PendingExplosion explosion : due) {
            class_3218 level = server.method_3847(explosion.dimension());
            if (level != null) {
               class_243 pos = explosion.position();
               level.method_8437(null, pos.field_1352, pos.field_1351, pos.field_1350, 2.5F, class_7867.field_40890);
            }
         }
      }

      if (now % 10 == 0) {
         Set<class_1308> shown = new HashSet<>();

         for (class_3222 player : server.method_3760().method_14571()) {
            class_3218 level = player.method_51469();

            for (class_1308 mob : level.method_8390(class_1308.class, player.method_5829().method_1014(24.0), EliteMobs::isElite)) {
               if (shown.add(mob)) {
                  for (EliteMobs.Trait trait : EliteMobs.Trait.values()) {
                     if (trait.isOn(mob)) {
                        level.method_14199(
                           trait.particle,
                           mob.method_23317(),
                           mob.method_23318() + mob.method_17682() * 0.6,
                           mob.method_23321(),
                           2,
                           mob.method_17681() * 0.4,
                           mob.method_17682() * 0.3,
                           mob.method_17681() * 0.4,
                           0.0
                        );
                     }
                  }
               }
            }
         }
      }
   }

   private static void addModifier(class_1308 mob, class_6880<class_1320> attribute, String name, double amount, class_1323 operation) {
      class_1324 instance = mob.method_5996(attribute);
      class_2960 id = class_2960.method_60655("betterdifficulty", name);
      if (instance != null && !instance.method_6196(id)) {
         instance.method_26837(new class_1322(id, amount, operation));
      }
   }

   private record PendingExplosion(MinecraftServer server, class_5321<class_1937> dimension, class_243 position, int dueTick) {
   }

   public static enum Trait {
      ARMORED("armored", class_2398.field_11205),
      SWIFT("swift", class_2398.field_11204),
      VAMPIRIC("vampiric", class_2398.field_11209),
      EXPLOSIVE("explosive", class_2398.field_11251),
      SUMMONER("summoner", class_2398.field_11249);

      private final String id;
      private final class_2400 particle;

      private Trait(String id, class_2400 particle) {
         this.id = id;
         this.particle = particle;
      }

      public String tag() {
         return "bd_elite_" + this.id;
      }

      public boolean isOn(class_1297 entity) {
         return entity.method_5752().contains(this.tag());
      }

      String translationKey() {
         return "betterdifficulty.elite.trait." + this.id;
      }
   }
}
