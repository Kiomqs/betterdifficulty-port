package net.taczer.betterdifficulty.common.bloodmoon;

import java.util.Locale;
import java.util.Optional;
import net.minecraft.server.MinecraftServer;
import net.taczer.betterdifficulty.common.config.DifficultyConfig;
import net.taczer.betterdifficulty.common.state.WorldStateStore;

public final class BloodMoonSchedule {
   static final long DAY_LENGTH = 24000L;
   static final long NIGHT_START_TIME = 12000L;
   static final long NIGHT_START_WINDOW_TICKS = 20L;

   private BloodMoonSchedule() {
   }

   public static Optional<BloodMoonSchedule.Transition> tick(MinecraftServer server, DifficultyConfig config, WorldStateStore worldState) {
      if (!config.bloodMoon.enabled) {
         if (worldState.bloodMoonActive()) {
            worldState.bloodMoonActive(false);
            return Optional.of(BloodMoonSchedule.Transition.STOPPED);
         } else {
            return Optional.empty();
         }
      } else {
         long absoluteTime = server.overworld().getOverworldClockTime();
         long dayTime = absoluteTime % 24000L;
         long dayIndex = Math.floorDiv(absoluteTime, 24000L);
         boolean active = worldState.bloodMoonActive();
         boolean scheduled = worldState.bloodMoonScheduledForNextNight();
         if (shouldStartScheduled(active, dayTime, dayIndex, worldState.bloodMoonLastRollDay(), scheduled)) {
            worldState.bloodMoonLastRollDay(dayIndex);
            worldState.bloodMoonScheduledForNextNight(false);
            worldState.bloodMoonActive(true);
            return Optional.of(BloodMoonSchedule.Transition.STARTED);
         } else {
            if (shouldAttemptStart(active, dayTime, dayIndex, worldState.bloodMoonLastRollDay())) {
               worldState.bloodMoonLastRollDay(dayIndex);
               boolean rolled = shouldStartForMode(
                  config.bloodMoon.scheduleMode,
                  dayIndex,
                  config.bloodMoon.nightTriggerChance,
                  config.bloodMoon.nthNight,
                  server.overworld().getRandom().nextFloat()
               );
               if (rolled) {
                  worldState.bloodMoonActive(true);
                  return Optional.of(BloodMoonSchedule.Transition.STARTED);
               }
            } else if (active && isOutsideNightWindow(dayTime, config.bloodMoon.endTime)) {
               worldState.bloodMoonActive(false);
               return Optional.of(BloodMoonSchedule.Transition.STOPPED);
            }

            return Optional.empty();
         }
      }
   }

   static boolean isNightStartTick(long dayTime) {
      return dayTime >= 12000L && dayTime < 12020L;
   }

   static boolean shouldAttemptStart(boolean active, long dayTime, long dayIndex, long lastRollDay) {
      return !active && isNightStartTick(dayTime) && lastRollDay != dayIndex;
   }

   static boolean shouldStartScheduled(boolean active, long dayTime, long dayIndex, long lastRollDay, boolean scheduledForNextNight) {
      return !active && scheduledForNextNight && isNightStartTick(dayTime) && lastRollDay != dayIndex;
   }

   static boolean shouldStartForMode(String scheduleMode, long dayIndex, float chance, int nthNight, float randomRoll) {
      float clampedChance = Math.max(0.0F, Math.min(1.0F, chance));
      String var7 = normalizeMode(scheduleMode);

      return switch (var7) {
         case "nth_night" -> dayIndex % Math.max(1, nthNight) == 0L;
         case "full_moon" -> dayIndex % 8L == 0L && randomRoll <= clampedChance;
         default -> randomRoll <= clampedChance;
      };
   }

   static boolean isOutsideNightWindow(long dayTime, long endTime) {
      return dayTime < 12000L || dayTime > endTime;
   }

   private static String normalizeMode(String mode) {
      if (mode == null) {
         return "chance";
      } else {
         String normalized = mode.trim().toLowerCase(Locale.ROOT);
         return !normalized.equals("chance") && !normalized.equals("nth_night") && !normalized.equals("full_moon") ? "chance" : normalized;
      }
   }

   public static enum Transition {
      STARTED,
      STOPPED;
   }
}
