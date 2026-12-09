package net.taczer.betterdifficulty.common.bloodmoon;

import net.minecraft.class_1937;
import net.minecraft.class_3222;
import net.taczer.betterdifficulty.common.config.DifficultyConfig;
import net.taczer.betterdifficulty.common.state.WorldStateStore;

public final class BloodMoonSleep {
   private BloodMoonSleep() {
   }

   public static boolean shouldBlockSleep(class_3222 player, DifficultyConfig config, WorldStateStore worldState) {
      if (config.bloodMoon.enabled && config.bloodMoon.preventSleep && worldState.bloodMoonActive()) {
         if (player.method_37908().method_27983() != class_1937.field_25179) {
            return false;
         } else {
            long dayTime = player.method_51469().method_8532() % 24000L;
            return dayTime >= config.bloodMoon.startTime && dayTime <= config.bloodMoon.endTime;
         }
      } else {
         return false;
      }
   }
}
