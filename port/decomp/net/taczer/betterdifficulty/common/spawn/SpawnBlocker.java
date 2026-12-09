package net.taczer.betterdifficulty.common.spawn;

import net.minecraft.class_1308;
import net.minecraft.class_1588;
import net.minecraft.class_1937;
import net.minecraft.class_3218;
import net.taczer.betterdifficulty.common.BetterDifficultyCommonBootstrap;

public final class SpawnBlocker {
   static final int RADIUS = 32;

   private SpawnBlocker() {
   }

   public static boolean blocksNaturalSpawn(class_3218 level, class_1308 mob) {
      if (!(mob instanceof class_1588) || level.method_27983() != class_1937.field_25179 || BetterDifficultyCommonBootstrap.bloodMoonActive()) {
         return false;
      } else {
         return !BetterDifficultyCommonBootstrap.config().difficultyFeatures.isEnabled("spawn_blocker")
            ? false
            : mob.method_24515().method_10262(level.method_43126()) <= 1024.0;
      }
   }
}
