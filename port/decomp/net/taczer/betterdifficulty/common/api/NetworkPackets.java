package net.taczer.betterdifficulty.common.api;

import java.util.UUID;

public interface NetworkPackets {
   void syncTreasureProgress(UUID var1, TreasureBagType var2, PlayerTreasureProgress.BagProgress var3, int[] var4);
}
