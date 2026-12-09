package net.taczer.betterdifficulty.common.feature;

import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.taczer.betterdifficulty.common.BetterDifficultyCommonBootstrap;

public final class DeadlierExplosions {
   static final float RADIUS_MULTIPLIER = 1.2599F;
   static final float FIRE_CHANCE = 0.75F;

   private DeadlierExplosions() {
   }

   public static DeadlierExplosions.Result apply(Level level, double x, double y, double z, float radius, boolean fire) {
      if (level instanceof ServerLevel serverLevel && BetterDifficultyCommonBootstrap.config().difficultyFeatures.isEnabled("deadlier_explosions")) {
         float crd = serverLevel.getCurrentDifficultyAt(BlockPos.containing(x, y, z)).getSpecialMultiplier();
         return crd <= 0.0F ? null : new DeadlierExplosions.Result(scaledRadius(radius, crd), fire || level.getRandom().nextFloat() < 0.75F * crd);
      } else {
         return null;
      }
   }

   static float scaledRadius(float radius, float crd) {
      return radius + radius * crd * 0.25989997F;
   }

   public record Result(float radius, boolean fire) {
   }
}
