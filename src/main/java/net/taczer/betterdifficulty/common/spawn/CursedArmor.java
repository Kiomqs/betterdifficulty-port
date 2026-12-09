package net.taczer.betterdifficulty.common.spawn;

import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import net.taczer.betterdifficulty.common.api.GameStage;

public final class CursedArmor {
   public static final String TAG = "bd_cursed_armor";
   static final float ITEM_DROP_CHANCE = 0.2F;
   private static final Map<Identifier, CursedArmor.Location> LOCATIONS = new HashMap<>();

   private CursedArmor() {
   }

   private static void register(CursedArmor.Tier tier, float chance, String... lootTables) {
      for (String lootTable : lootTables) {
         LOCATIONS.put(Identifier.withDefaultNamespace(lootTable), new CursedArmor.Location(tier, chance));
      }
   }

   public static void onChestUse(ServerLevel level, BlockPos pos, Player player, GameStage stage) {
      if (stage.atLeast(GameStage.EXPERT) && !player.isSpectator()) {
         if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
            ResourceKey<LootTable> lootTable = chest.getLootTable();
            CursedArmor.Location location = lootTable == null ? null : LOCATIONS.get(lootTable.identifier());
            if (location != null) {
               chest.unpackLootTable(player);
               if (level.getRandom().nextFloat() < location.chance()) {
                  spawn(level, pos, chest.getBlockState(), location.tier());
               }
            }
         }
      }
   }

   static void spawn(ServerLevel level, BlockPos chestPos, BlockState chestState, CursedArmor.Tier tier) {
      Direction facing = chestState.getOptionalValue(ChestBlock.FACING).orElse(Direction.NORTH);
      Vec3 spot = null;

      for (BlockPos candidate : List.of(chestPos.relative(facing), chestPos.above())) {
         Vec3 bottom = Vec3.atBottomCenterOf(candidate);
         if (level.noCollision(EntityTypes.SKELETON.getSpawnAABB(bottom.x, bottom.y, bottom.z))) {
            spot = bottom;
            break;
         }
      }

      if (spot != null) {
         Skeleton armor = (Skeleton)EntityTypes.SKELETON.create(level, EntitySpawnReason.EVENT);
         if (armor != null) {
            armor.snapTo(spot.x, spot.y, spot.z, facing.toYRot(), 0.0F);
            armor.addTag("bd_spawn_processed");
            armor.addTag("bd_cursed_armor");
            armor.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, -1, 0, false, false));
            armor.setItemSlot(EquipmentSlot.HEAD, new ItemStack(tier.head));
            armor.setItemSlot(EquipmentSlot.CHEST, new ItemStack(tier.chest));
            armor.setItemSlot(EquipmentSlot.LEGS, new ItemStack(tier.legs));
            armor.setItemSlot(EquipmentSlot.FEET, new ItemStack(tier.feet));
            armor.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(tier.weapon));
            armor.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));

            for (EquipmentSlot slot : EquipmentSlot.values()) {
               armor.setDropChance(slot, 0.2F);
            }

            armor.setCustomName(Component.translatable("entity.betterdifficulty.cursed_armor"));
            level.addFreshEntity(armor);
            level.sendParticles(ParticleTypes.SMOKE, spot.x, spot.y + 1.0, spot.z, 25, 0.3, 0.6, 0.3, 0.02);
            level.playSound(null, BlockPos.containing(spot), (SoundEvent)SoundEvents.ARMOR_EQUIP_CHAIN.value(), SoundSource.HOSTILE, 1.0F, 0.7F);
         }
      }
   }

   static {
      register(CursedArmor.Tier.DUNGEON, 0.5F, "chests/simple_dungeon");
      register(CursedArmor.Tier.STRONGHOLD, 0.4F, "chests/stronghold_corridor", "chests/stronghold_crossing", "chests/stronghold_library");
      register(CursedArmor.Tier.GOLDEN, 1.0F, "chests/ruined_portal");
      register(
         CursedArmor.Tier.GOLDEN,
         0.25F,
         "chests/bastion_bridge",
         "chests/bastion_hoglin_stable",
         "chests/bastion_other",
         "chests/bastion_treasure",
         "chests/nether_bridge"
      );
      register(CursedArmor.Tier.END, 0.5F, "chests/end_city_treasure");
   }

   record Location(CursedArmor.Tier tier, float chance) {
   }

   static enum Tier {
      DUNGEON(Items.LEATHER_HELMET, Items.LEATHER_CHESTPLATE, Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS, Items.STONE_SWORD),
      STRONGHOLD(Items.CHAINMAIL_HELMET, Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_LEGGINGS, Items.CHAINMAIL_BOOTS, Items.IRON_SWORD),
      GOLDEN(Items.GOLDEN_HELMET, Items.GOLDEN_CHESTPLATE, Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS, Items.GOLDEN_SWORD),
      END(Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS, Items.DIAMOND_AXE);

      private final Item head;
      private final Item chest;
      private final Item legs;
      private final Item feet;
      private final Item weapon;

      private Tier(Item head, Item chest, Item legs, Item feet, Item weapon) {
         this.head = head;
         this.chest = chest;
         this.legs = legs;
         this.feet = feet;
         this.weapon = weapon;
      }
   }
}
