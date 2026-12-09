package net.taczer.betterdifficulty.fabric;

import java.util.UUID;
import net.minecraft.class_3222;
import net.minecraft.server.MinecraftServer;
import net.taczer.betterdifficulty.common.api.PlatformHooks;
import net.taczer.betterdifficulty.common.api.PlayerTreasureProgress;
import net.taczer.betterdifficulty.common.api.TreasureBagType;

public final class FabricPlatformHooks implements PlatformHooks {
   @Override
   public void markWorldStateDirty() {
      FabricDifficultyRuntime.markDataDirty();
   }

   @Override
   public void sendTreasureProgressSync(UUID playerId, TreasureBagType bagType, PlayerTreasureProgress.BagProgress bagProgress, int[] newlyUnlockedIndices) {
      MinecraftServer server = FabricDifficultyRuntime.server();
      if (server != null) {
         class_3222 player = server.method_3760().method_14602(playerId);
         if (player != null) {
            FabricNetworking.syncTreasureProgress(player, bagType, bagProgress);
         }
      }
   }
}
