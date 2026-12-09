package net.taczer.betterdifficulty.common.bloodmoon;

import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import net.taczer.betterdifficulty.common.config.DifficultyConfig;
import net.taczer.betterdifficulty.common.state.WorldStateStore;

public final class BloodMoonSleep {
   private BloodMoonSleep() {
   }

   public static boolean shouldBlockSleep(ServerPlayer player, DifficultyConfig config, WorldStateStore worldState) {
      if (config.bloodMoon.enabled && config.bloodMoon.preventSleep && worldState.bloodMoonActive()) {
         if (player.level().dimension() != Level.OVERWORLD) {
            return false;
         } else {
            long dayTime = player.level().getOverworldClockTime() % 24000L;
            return dayTime >= config.bloodMoon.startTime && dayTime <= config.bloodMoon.endTime;
         }
      } else {
         return false;
      }
   }
}
