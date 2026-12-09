package net.taczer.betterdifficulty.fabric;

import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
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
         ServerPlayer player = server.getPlayerList().getPlayer(playerId);
         if (player != null) {
            FabricNetworking.syncTreasureProgress(player, bagType, bagProgress);
         }
      }
   }
}
