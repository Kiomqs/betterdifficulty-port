package net.taczer.betterdifficulty.fabric;

import net.minecraft.class_8710;
import net.minecraft.class_9129;
import net.minecraft.class_9135;
import net.minecraft.class_9139;
import net.minecraft.class_8710.class_9154;

public record FabricBloodMoonPayload(boolean active, float clientTint, long scheduleStart, long scheduleEnd) implements class_8710 {
   public static final class_9154<FabricBloodMoonPayload> TYPE = new class_9154(BetterDifficultyFabricEntrypoint.id("blood_moon_sync"));
   public static final class_9139<class_9129, FabricBloodMoonPayload> STREAM_CODEC = class_9139.method_56905(
      class_9135.field_48547,
      FabricBloodMoonPayload::active,
      class_9135.field_48552,
      FabricBloodMoonPayload::clientTint,
      class_9135.field_48551,
      FabricBloodMoonPayload::scheduleStart,
      class_9135.field_48551,
      FabricBloodMoonPayload::scheduleEnd,
      FabricBloodMoonPayload::new
   );

   public class_9154<FabricBloodMoonPayload> method_56479() {
      return TYPE;
   }
}
