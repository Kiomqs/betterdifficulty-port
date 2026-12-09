package net.taczer.betterdifficulty.fabric;

import java.util.List;
import java.util.Map;
import net.minecraft.class_124;
import net.minecraft.class_1268;
import net.minecraft.class_1271;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1814;
import net.minecraft.class_1836;
import net.minecraft.class_1937;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_7923;
import net.minecraft.class_1792.class_1793;
import net.minecraft.class_1792.class_9635;
import net.taczer.betterdifficulty.common.api.TreasureBagType;

public final class FabricTreasureBagItem extends class_1792 {
   private final TreasureBagType bagType;

   public FabricTreasureBagItem(TreasureBagType bagType) {
      super(new class_1793().method_7889(16).method_7894(class_1814.field_8907));
      this.bagType = bagType;
   }

   public TreasureBagType bagType() {
      return this.bagType;
   }

   public class_1271<class_1799> method_7836(class_1937 level, class_1657 player, class_1268 usedHand) {
      class_1799 stack = player.method_5998(usedHand);
      if (player instanceof class_3222 serverPlayer) {
         List<class_1799> generatedLoot = FabricTreasureBagLoots.generate(serverPlayer, this.bagType);

         for (class_1799 reward : generatedLoot) {
            if (!player.method_7270(reward)) {
               player.method_7328(reward, false);
            }
         }

         List<String> generatedIds = generatedLoot.stream().map(itemStack -> class_7923.field_41178.method_10221(itemStack.method_7909()).toString()).toList();
         FabricDifficultyRuntime.TREASURE_SERVICE.openBag(serverPlayer.method_5667(), this.bagType, generatedIds);
         level.method_8396(null, player.method_24515(), class_3417.field_15197, class_3419.field_15248, 1.0F, 1.0F);
         stack.method_7934(1);
         return class_1271.method_22428(stack);
      } else {
         return class_1271.method_29237(stack, level.field_9236);
      }
   }

   public void method_7851(class_1799 stack, class_9635 context, List<class_2561> tooltip, class_1836 flag) {
      class_310 minecraft = class_310.method_1551();
      if (minecraft.field_1724 != null) {
         FabricDifficultyRuntime.ProgressSnapshot snapshot = FabricDifficultyRuntime.CLIENT_PROGRESS
            .getOrDefault(minecraft.field_1724.method_5667(), Map.of())
            .get(this.bagType);
         if (snapshot != null) {
            tooltip.add(
               class_2561.method_43469("item.betterdifficulty.treasure_bag.progress", new Object[]{snapshot.unlocked(), snapshot.total()})
                  .method_27692(class_124.field_1080)
            );
         } else {
            tooltip.add(class_2561.method_43471("item.betterdifficulty.treasure_bag.progress_unknown").method_27692(class_124.field_1063));
         }
      }
   }
}
