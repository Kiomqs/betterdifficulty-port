package net.taczer.betterdifficulty.common.bloodmoon;

import net.minecraft.class_310;
import net.minecraft.class_3532;

public final class BloodMoonClientState {
   private static boolean networkActive;
   private static float serverTintScale = 1.0F;
   private static long startTime = 12300L;
   private static long endTime = 23600L;
   private static float colorRatio;
   private static float skyRedAdd;
   private static float fogRemove;

   private BloodMoonClientState() {
   }

   public static void applyFromServer(boolean active, float clientVisualScale, long scheduleStart, long scheduleEnd) {
      networkActive = active;
      serverTintScale = class_3532.method_15363(clientVisualScale, 0.0F, 2.0F);
      startTime = scheduleStart;
      endTime = scheduleEnd;
   }

   public static void clientTick() {
      class_310 minecraft = class_310.method_1551();
      if (minecraft.field_1687 == null) {
         resetComputedValues();
      } else if (networkActive && !(serverTintScale <= 0.0F)) {
         long relative = minecraft.field_1687.method_8532() % 24000L;
         if (relative >= startTime && relative <= endTime) {
            double span = Math.max(1.0, (double)(endTime - startTime));
            double phase = (relative - startTime) * (Math.PI / span);
            float pulse = class_3532.method_15363((float)Math.sin(phase), 0.0F, 1.0F);
            colorRatio = pulse * serverTintScale;
            skyRedAdd = colorRatio * 0.1F;
            fogRemove = colorRatio * 0.4F;
         } else {
            resetComputedValues();
         }
      } else {
         resetComputedValues();
      }
   }

   public static float getColorRatio() {
      return colorRatio;
   }

   public static float getSkyRedAdd() {
      return skyRedAdd;
   }

   public static float getFogRemove() {
      return fogRemove;
   }

   public static float getMoonTintStrength() {
      return colorRatio;
   }

   public static boolean isVisualActive() {
      return networkActive && serverTintScale > 0.0F;
   }

   private static void resetComputedValues() {
      colorRatio = 0.0F;
      skyRedAdd = 0.0F;
      fogRemove = 0.0F;
   }

   public static void reset() {
      networkActive = false;
      resetComputedValues();
   }
}
