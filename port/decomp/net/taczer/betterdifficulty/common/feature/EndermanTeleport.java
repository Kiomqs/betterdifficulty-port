package net.taczer.betterdifficulty.common.feature;

import net.minecraft.class_1282;
import net.minecraft.class_1309;
import net.minecraft.class_1560;
import net.minecraft.class_3218;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.taczer.betterdifficulty.common.BetterDifficultyCommonBootstrap;
import net.taczer.betterdifficulty.common.api.GameStage;

public final class EndermanTeleport {
   static final float CHANCE = 0.5F;
   static final double OFFSET = 6.0;
   private static final int ATTEMPTS = 8;

   private EndermanTeleport() {
   }

   public static void afterDamage(class_1309 victim, class_1282 source) {
      if (victim.method_37908() instanceof class_3218 level && victim.method_5805()) {
         if (source.method_5529() instanceof class_1560 && source.method_60489()) {
            if (BetterDifficultyCommonBootstrap.config().difficultyFeatures.isEnabled("enderman_teleport_attack")
               && BetterDifficultyCommonBootstrap.globalStage().atLeast(GameStage.MASTER)) {
               float crd = level.method_8404(victim.method_24515()).method_5458();
               if (!(level.field_9229.method_43057() >= 0.5F * crd)) {
                  teleportNearby(level, victim);
               }
            }
         }
      }
   }

   static boolean teleportNearby(class_3218 level, class_1309 victim) {
      double fromX = victim.method_23317();
      double fromY = victim.method_23318();
      double fromZ = victim.method_23321();

      for (int attempt = 0; attempt < 8; attempt++) {
         double x = fromX + (level.field_9229.method_43058() * 2.0 - 1.0) * 6.0;
         double z = fromZ + (level.field_9229.method_43058() * 2.0 - 1.0) * 6.0;
         double y = fromY + level.field_9229.method_43048(4);
         if (victim.method_6082(x, y, z, true)) {
            level.method_43128(null, fromX, fromY, fromZ, class_3417.field_14879, class_3419.field_15251, 1.0F, 1.0F);
            victim.method_5783(class_3417.field_14879, 1.0F, 1.0F);
            return true;
         }
      }

      return false;
   }
}
