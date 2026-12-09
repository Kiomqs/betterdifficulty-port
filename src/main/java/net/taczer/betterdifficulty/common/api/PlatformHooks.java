package net.taczer.betterdifficulty.common.api;

import java.util.UUID;

public interface PlatformHooks {
   void markWorldStateDirty();

   void sendTreasureProgressSync(UUID var1, TreasureBagType var2, PlayerTreasureProgress.BagProgress var3, int[] var4);
}
