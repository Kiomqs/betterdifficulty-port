package net.taczer.betterdifficulty.common.spawn;

import net.minecraft.class_1299;
import net.minecraft.class_1588;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3730;

public final class SpawnHelpers {
   private static final int FREE_SPOT_ATTEMPTS = 8;
   private static final double COMPANION_SPREAD = 1.5;

   private SpawnHelpers() {
   }

   public static class_243 findFreeSpot(class_3218 level, class_1299<?> type, class_243 origin, double spread) {
      for (int attempt = 0; attempt < 8; attempt++) {
         double x = origin.field_1352 + (level.field_9229.method_43058() * 2.0 - 1.0) * spread;
         double z = origin.field_1350 + (level.field_9229.method_43058() * 2.0 - 1.0) * spread;
         if (level.method_18026(type.method_58629(x, origin.field_1351, z))) {
            return new class_243(x, origin.field_1351, z);
         }
      }

      return null;
   }

   public static void spawnCompanion(class_1588 original, String tag) {
      if (original.method_37908() instanceof class_3218 level) {
         if (original.method_5864().method_5883(level) instanceof class_1588 companion) {
            class_243 spot = findFreeSpot(level, companion.method_5864(), original.method_19538(), 1.5);
            if (spot != null) {
               companion.method_5808(spot.field_1352, spot.field_1351, spot.field_1350, level.field_9229.method_43057() * 360.0F, 0.0F);
               companion.method_5780(tag);
               companion.method_5943(level, level.method_8404(class_2338.method_49638(spot)), class_3730.field_16467, null);
               level.method_30771(companion);
            }
         }
      }
   }
}
