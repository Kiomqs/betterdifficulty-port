package net.taczer.betterdifficulty.common.spawn;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1299;
import net.minecraft.class_1304;
import net.minecraft.class_1613;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2281;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2595;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_52;
import net.minecraft.class_5321;
import net.taczer.betterdifficulty.common.api.GameStage;

public final class CursedArmor {
   public static final String TAG = "bd_cursed_armor";
   static final float ITEM_DROP_CHANCE = 0.2F;
   private static final Map<class_2960, CursedArmor.Location> LOCATIONS = new HashMap<>();

   private CursedArmor() {
   }

   private static void register(CursedArmor.Tier tier, float chance, String... lootTables) {
      for (String lootTable : lootTables) {
         LOCATIONS.put(class_2960.method_60656(lootTable), new CursedArmor.Location(tier, chance));
      }
   }

   public static void onChestUse(class_3218 level, class_2338 pos, class_1657 player, GameStage stage) {
      if (stage.atLeast(GameStage.EXPERT) && !player.method_7325()) {
         if (level.method_8321(pos) instanceof class_2595 chest) {
            class_5321<class_52> lootTable = chest.method_54869();
            CursedArmor.Location location = lootTable == null ? null : LOCATIONS.get(lootTable.method_29177());
            if (location != null) {
               chest.method_54873(player);
               if (level.field_9229.method_43057() < location.chance()) {
                  spawn(level, pos, chest.method_11010(), location.tier());
               }
            }
         }
      }
   }

   static void spawn(class_3218 level, class_2338 chestPos, class_2680 chestState, CursedArmor.Tier tier) {
      class_2350 facing = chestState.method_28500(class_2281.field_10768).orElse(class_2350.field_11043);
      class_243 spot = null;

      for (class_2338 candidate : List.of(chestPos.method_10093(facing), chestPos.method_10084())) {
         class_243 bottom = class_243.method_24955(candidate);
         if (level.method_18026(class_1299.field_6137.method_58629(bottom.field_1352, bottom.field_1351, bottom.field_1350))) {
            spot = bottom;
            break;
         }
      }

      if (spot != null) {
         class_1613 armor = (class_1613)class_1299.field_6137.method_5883(level);
         if (armor != null) {
            armor.method_5808(spot.field_1352, spot.field_1351, spot.field_1350, facing.method_10144(), 0.0F);
            armor.method_5780("bd_spawn_processed");
            armor.method_5780("bd_cursed_armor");
            armor.method_6092(new class_1293(class_1294.field_5905, -1, 0, false, false));
            armor.method_5673(class_1304.field_6169, new class_1799(tier.head));
            armor.method_5673(class_1304.field_6174, new class_1799(tier.chest));
            armor.method_5673(class_1304.field_6172, new class_1799(tier.legs));
            armor.method_5673(class_1304.field_6166, new class_1799(tier.feet));
            armor.method_5673(class_1304.field_6173, new class_1799(tier.weapon));
            armor.method_5673(class_1304.field_6171, new class_1799(class_1802.field_8255));

            for (class_1304 slot : class_1304.values()) {
               armor.method_5946(slot, 0.2F);
            }

            armor.method_5665(class_2561.method_43471("entity.betterdifficulty.cursed_armor"));
            level.method_8649(armor);
            level.method_14199(class_2398.field_11251, spot.field_1352, spot.field_1351 + 1.0, spot.field_1350, 25, 0.3, 0.6, 0.3, 0.02);
            level.method_8396(null, class_2338.method_49638(spot), (class_3414)class_3417.field_15191.comp_349(), class_3419.field_15251, 1.0F, 0.7F);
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
      DUNGEON(class_1802.field_8267, class_1802.field_8577, class_1802.field_8570, class_1802.field_8370, class_1802.field_8528),
      STRONGHOLD(class_1802.field_8283, class_1802.field_8873, class_1802.field_8218, class_1802.field_8313, class_1802.field_8371),
      GOLDEN(class_1802.field_8862, class_1802.field_8678, class_1802.field_8416, class_1802.field_8753, class_1802.field_8845),
      END(class_1802.field_8805, class_1802.field_8058, class_1802.field_8348, class_1802.field_8285, class_1802.field_8556);

      private final class_1792 head;
      private final class_1792 chest;
      private final class_1792 legs;
      private final class_1792 feet;
      private final class_1792 weapon;

      private Tier(class_1792 head, class_1792 chest, class_1792 legs, class_1792 feet, class_1792 weapon) {
         this.head = head;
         this.chest = chest;
         this.legs = legs;
         this.feet = feet;
         this.weapon = weapon;
      }
   }
}
