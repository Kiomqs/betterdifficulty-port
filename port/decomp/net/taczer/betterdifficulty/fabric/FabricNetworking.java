package net.taczer.betterdifficulty.fabric;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.class_3222;
import net.minecraft.server.MinecraftServer;
import net.taczer.betterdifficulty.common.api.PlayerTreasureProgress;
import net.taczer.betterdifficulty.common.api.TreasureBagType;
import net.taczer.betterdifficulty.common.bloodmoon.BloodMoonSyncView;

public final class FabricNetworking {
   private static boolean initialized;

   public static void init() {
      if (!initialized) {
         initialized = true;
         PayloadTypeRegistry.playS2C().register(FabricTreasureProgressSyncPayload.TYPE, FabricTreasureProgressSyncPayload.STREAM_CODEC);
         PayloadTypeRegistry.playS2C().register(FabricBloodMoonPayload.TYPE, FabricBloodMoonPayload.STREAM_CODEC);
      }
   }

   public static void syncAllTreasureProgress(class_3222 player) {
      for (TreasureBagType bagType : TreasureBagType.values()) {
         PlayerTreasureProgress.BagProgress bagProgress = FabricDifficultyRuntime.playerProgress(player.method_5667()).bags().get(bagType);
         if (bagProgress != null) {
            syncTreasureProgress(player, bagType, bagProgress);
         }
      }
   }

   public static void syncTreasureProgress(class_3222 player, TreasureBagType bagType, PlayerTreasureProgress.BagProgress bagProgress) {
      int unlocked = (int)bagProgress.items().stream().filter(PlayerTreasureProgress.ItemProgress::unlocked).count();
      int total = bagProgress.items().size();
      ServerPlayNetworking.send(player, new FabricTreasureProgressSyncPayload(player.method_5667(), bagType, unlocked, total));
   }

   public static void syncBloodMoonState(class_3222 player) {
      BloodMoonSyncView view = BloodMoonSyncView.from(FabricDifficultyRuntime.CONFIG, FabricDifficultyRuntime.WORLD_STATE);
      ServerPlayNetworking.send(player, new FabricBloodMoonPayload(view.active(), view.clientTint(), view.scheduleStart(), view.scheduleEnd()));
   }

   public static void broadcastBloodMoonState(MinecraftServer server) {
      BloodMoonSyncView view = BloodMoonSyncView.from(FabricDifficultyRuntime.CONFIG, FabricDifficultyRuntime.WORLD_STATE);
      FabricBloodMoonPayload payload = new FabricBloodMoonPayload(view.active(), view.clientTint(), view.scheduleStart(), view.scheduleEnd());

      for (class_3222 player : server.method_3760().method_14571()) {
         ServerPlayNetworking.send(player, payload);
      }
   }

   private FabricNetworking() {
   }
}
