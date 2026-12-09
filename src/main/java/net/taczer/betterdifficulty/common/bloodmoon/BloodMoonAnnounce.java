package net.taczer.betterdifficulty.common.bloodmoon;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public final class BloodMoonAnnounce {
   public static final String NOTIFY_KEY = "text.bloodmoon.notify";
   public static final String END_KEY = "betterdifficulty.blood_moon.ended";
   public static final String NO_SLEEP_KEY = "text.bloodmoon.nosleep";
   public static final String FORCE_KEY = "text.bloodmoon.force";
   public static final String STOP_KEY = "text.bloodmoon.stop";

   private BloodMoonAnnounce() {
   }

   public static MutableComponent started() {
      return Component.translatable("text.bloodmoon.notify").withStyle(ChatFormatting.RED);
   }

   public static MutableComponent ended() {
      return Component.translatable("betterdifficulty.blood_moon.ended").withStyle(ChatFormatting.RED);
   }

   public static MutableComponent noSleep() {
      return Component.translatable("text.bloodmoon.nosleep").withStyle(ChatFormatting.RED);
   }

   public static MutableComponent forced() {
      return Component.translatable("text.bloodmoon.force");
   }

   public static MutableComponent stopped() {
      return Component.translatable("text.bloodmoon.stop");
   }
}
