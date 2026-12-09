package net.taczer.betterdifficulty.common.feature;

import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.taczer.betterdifficulty.common.BetterDifficultyCommonBootstrap;

public final class DeadlierExplosions {
   static final float RADIUS_MULTIPLIER = 1.2599F;
   static final float FIRE_CHANCE = 0.75F;

   private DeadlierExplosions() {
   }

   public static DeadlierExplosions.Result apply(class_1937 level, double x, double y, double z, float radius, boolean fire) {
      if (!level.method_8608() && BetterDifficultyCommonBootstrap.config().difficultyFeatures.isEnabled("deadlier_explosions")) {
         float crd = level.method_8404(class_2338.method_49637(x, y, z)).method_5458();
         return crd <= 0.0F ? null : new DeadlierExplosions.Result(scaledRadius(radius, crd), fire || level.field_9229.method_43057() < 0.75F * crd);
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
