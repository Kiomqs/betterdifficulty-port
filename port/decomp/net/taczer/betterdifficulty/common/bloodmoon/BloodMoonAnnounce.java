package net.taczer.betterdifficulty.common.bloodmoon;

import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_5250;

public final class BloodMoonAnnounce {
   public static final String NOTIFY_KEY = "text.bloodmoon.notify";
   public static final String END_KEY = "betterdifficulty.blood_moon.ended";
   public static final String NO_SLEEP_KEY = "text.bloodmoon.nosleep";
   public static final String FORCE_KEY = "text.bloodmoon.force";
   public static final String STOP_KEY = "text.bloodmoon.stop";

   private BloodMoonAnnounce() {
   }

   public static class_5250 started() {
      return class_2561.method_43471("text.bloodmoon.notify").method_27692(class_124.field_1061);
   }

   public static class_5250 ended() {
      return class_2561.method_43471("betterdifficulty.blood_moon.ended").method_27692(class_124.field_1061);
   }

   public static class_5250 noSleep() {
      return class_2561.method_43471("text.bloodmoon.nosleep").method_27692(class_124.field_1061);
   }

   public static class_5250 forced() {
      return class_2561.method_43471("text.bloodmoon.force");
   }

   public static class_5250 stopped() {
      return class_2561.method_43471("text.bloodmoon.stop");
   }
}
