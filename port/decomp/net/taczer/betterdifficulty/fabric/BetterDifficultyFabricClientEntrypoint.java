package net.taczer.betterdifficulty.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.taczer.betterdifficulty.common.bloodmoon.BloodMoonClientState;

public final class BetterDifficultyFabricClientEntrypoint implements ClientModInitializer {
   public void onInitializeClient() {
      ClientPlayNetworking.registerGlobalReceiver(
         FabricTreasureProgressSyncPayload.TYPE,
         (payload, context) -> FabricDifficultyRuntime.updateClientSnapshot(payload.playerId(), payload.bagType(), payload.unlocked(), payload.total())
      );
      ClientPlayNetworking.registerGlobalReceiver(
         FabricBloodMoonPayload.TYPE,
         (payload, context) -> context.client()
            .execute(() -> BloodMoonClientState.applyFromServer(payload.active(), payload.clientTint(), payload.scheduleStart(), payload.scheduleEnd()))
      );
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> BloodMoonClientState.clientTick());
      ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(handler, client) -> BloodMoonClientState.reset());
   }
}
