package net.taczer.betterdifficulty.common.api;

import java.util.List;
import java.util.UUID;

public interface TreasureBagService {
   void awardBag(UUID var1, TreasureBagType var2, int var3);

   TreasureBagService.BagOpenResult openBag(UUID var1, TreasureBagType var2, List<String> var3);

   PlayerTreasureProgress getProgress(UUID var1);

   public record BagOpenResult(TreasureBagType bagType, List<String> generatedLootIds, List<String> newlyUnlockedIds) {
   }
}
