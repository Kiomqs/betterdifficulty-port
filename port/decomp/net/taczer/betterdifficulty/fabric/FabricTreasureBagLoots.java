package net.taczer.betterdifficulty.fabric;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_173;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_181;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_52;
import net.minecraft.class_5321;
import net.minecraft.class_7924;
import net.minecraft.class_8567;
import net.minecraft.class_8567.class_8568;
import net.taczer.betterdifficulty.common.api.TreasureBagType;
import net.taczer.betterdifficulty.common.treasure.TreasureBagDropEngine;

public final class FabricTreasureBagLoots {
   public static List<class_1799> generate(class_3222 player, TreasureBagType bagType) {
      TreasureBagDropEngine.ResolvedBagFile customFile = FabricDifficultyRuntime.CUSTOM_TREASURE_BAG_FILES.get(bagType);
      if (customFile != null) {
         return TreasureBagDropEngine.generate(customFile, player.method_59922());
      } else {
         class_3218 level = player.method_51469();
         class_2960 lootId = BetterDifficultyFabricEntrypoint.id("gameplay/treasure_bag_" + bagType.idPath());
         class_5321<class_52> lootKey = class_5321.method_29179(class_7924.field_50079, lootId);
         class_52 lootTable = level.method_8503().method_58576().method_58295(lootKey);
         class_8567 params = new class_8568(level)
            .method_51874(class_181.field_1226, player)
            .method_51874(class_181.field_24424, player.method_19538())
            .method_51875(class_173.field_16235);
         List<class_1799> generated = new ArrayList<>(lootTable.method_51878(params));
         if (generated.isEmpty()) {
            generated.addAll(fallbackLoot(bagType));
         }

         return generated;
      }
   }

   private static List<class_1799> fallbackLoot(TreasureBagType bagType) {
      List<class_1799> loot = new ArrayList<>();
      switch (bagType) {
         case ANGLER:
            loot.add(new class_1799(class_1802.field_8429, 4));
            loot.add(new class_1799(class_1802.field_8662, 2));
            break;
         case ELDER_GUARDIAN:
            loot.add(new class_1799(class_1802.field_8434, 5));
            loot.add(new class_1799(class_1802.field_8535, 1));
            break;
         case ENDER_DRAGON:
            loot.add(new class_1799(class_1802.field_8613, 2));
            loot.add(new class_1799(class_1802.field_8634, 8));
            break;
         case PILLAGER:
            loot.add(new class_1799(class_1802.field_8687, 5));
            loot.add(new class_1799(class_1802.field_8399, 1));
            break;
         case WARDEN:
            loot.add(new class_1799(class_1802.field_38746, 2));
            loot.add(new class_1799(class_1802.field_37525, 1));
            break;
         case WITHER:
            loot.add(new class_1799(class_1802.field_8137, 1));
            loot.add(new class_1799(class_1802.field_8894, 4));
            break;
         case ELDER:
            loot.add(new class_1799(class_1802.field_22021, 1));
            loot.add(new class_1799(class_1802.field_8477, 4));
            loot.add(new class_1799(class_1802.field_8287, 4));
      }

      return loot;
   }

   private FabricTreasureBagLoots() {
   }
}
