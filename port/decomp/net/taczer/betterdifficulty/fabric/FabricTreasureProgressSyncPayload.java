package net.taczer.betterdifficulty.fabric;

import java.util.UUID;
import net.minecraft.class_4844;
import net.minecraft.class_8710;
import net.minecraft.class_9129;
import net.minecraft.class_9135;
import net.minecraft.class_9139;
import net.minecraft.class_8710.class_9154;
import net.taczer.betterdifficulty.common.api.TreasureBagType;

public record FabricTreasureProgressSyncPayload(UUID playerId, TreasureBagType bagType, int unlocked, int total) implements class_8710 {
   public static final class_9154<FabricTreasureProgressSyncPayload> TYPE = new class_9154(BetterDifficultyFabricEntrypoint.id("treasure_progress_sync"));
   public static final class_9139<class_9129, FabricTreasureProgressSyncPayload> STREAM_CODEC = class_9139.method_56905(
      class_4844.field_48453,
      FabricTreasureProgressSyncPayload::playerId,
      class_9135.field_48550,
      payload -> payload.bagType().ordinal(),
      class_9135.field_48550,
      FabricTreasureProgressSyncPayload::unlocked,
      class_9135.field_48550,
      FabricTreasureProgressSyncPayload::total,
      (playerId, bagOrdinal, unlocked, total) -> new FabricTreasureProgressSyncPayload(playerId, TreasureBagType.fromOrdinal(bagOrdinal), unlocked, total)
   );

   public class_9154<FabricTreasureProgressSyncPayload> method_56479() {
      return TYPE;
   }
}
