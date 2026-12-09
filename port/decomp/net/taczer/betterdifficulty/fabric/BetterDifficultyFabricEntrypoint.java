package net.taczer.betterdifficulty.fabric;

import com.mojang.logging.LogUtils;
import java.util.EnumMap;
import java.util.Map;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStarted;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopped;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents.ModifyEntries;
import net.minecraft.class_1792;
import net.minecraft.class_2378;
import net.minecraft.class_2960;
import net.minecraft.class_7706;
import net.minecraft.class_7923;
import net.taczer.betterdifficulty.common.BetterDifficultyCommonBootstrap;
import net.taczer.betterdifficulty.common.api.TreasureBagType;
import org.slf4j.Logger;

public final class BetterDifficultyFabricEntrypoint implements ModInitializer {
   public static final String MOD_ID = "betterdifficulty";
   public static final Logger LOGGER = LogUtils.getLogger();
   public static final Map<TreasureBagType, class_1792> TREASURE_BAGS = new EnumMap<>(TreasureBagType.class);

   public void onInitialize() {
      BetterDifficultyCommonBootstrap.init("fabric", FabricDifficultyRuntime.CONFIG, FabricDifficultyRuntime.STAGE_SERVICE, FabricDifficultyRuntime.WORLD_STATE);
      registerItems();
      registerCreativeTab();
      FabricNetworking.init();
      FabricGameplayEvents.register();
      FabricDifficultyCommands.register();
      ServerLifecycleEvents.SERVER_STARTED.register((ServerStarted)server -> {
         FabricDifficultyRuntime.bindServer(server);
         FabricDifficultySavedData.get(server);
         LOGGER.info("Loaded BetterDifficulty Fabric runtime for {}", server.method_3818());
      });
      ServerLifecycleEvents.SERVER_STOPPED.register((ServerStopped)server -> FabricDifficultyRuntime.unbindServer());
   }

   public static class_2960 id(String path) {
      return class_2960.method_60655("betterdifficulty", path);
   }

   private static void registerItems() {
      if (TREASURE_BAGS.isEmpty()) {
         TREASURE_BAGS.put(TreasureBagType.ANGLER, registerItem("angler_treasure_bag", new FabricTreasureBagItem(TreasureBagType.ANGLER)));
         TREASURE_BAGS.put(
            TreasureBagType.ELDER_GUARDIAN, registerItem("elder_guardian_treasure_bag", new FabricTreasureBagItem(TreasureBagType.ELDER_GUARDIAN))
         );
         TREASURE_BAGS.put(TreasureBagType.ENDER_DRAGON, registerItem("ender_dragon_treasure_bag", new FabricTreasureBagItem(TreasureBagType.ENDER_DRAGON)));
         TREASURE_BAGS.put(TreasureBagType.PILLAGER, registerItem("pillager_treasure_bag", new FabricTreasureBagItem(TreasureBagType.PILLAGER)));
         TREASURE_BAGS.put(TreasureBagType.WARDEN, registerItem("warden_treasure_bag", new FabricTreasureBagItem(TreasureBagType.WARDEN)));
         TREASURE_BAGS.put(TreasureBagType.WITHER, registerItem("wither_treasure_bag", new FabricTreasureBagItem(TreasureBagType.WITHER)));
         TREASURE_BAGS.put(TreasureBagType.ELDER, registerItem("elder_treasure_bag", new FabricTreasureBagItem(TreasureBagType.ELDER)));
      }
   }

   private static class_1792 registerItem(String path, class_1792 item) {
      return (class_1792)class_2378.method_10230(class_7923.field_41178, id(path), item);
   }

   private static void registerCreativeTab() {
      ItemGroupEvents.modifyEntriesEvent(class_7706.field_40202).register((ModifyEntries)entries -> {
         for (class_1792 item : TREASURE_BAGS.values()) {
            entries.method_45421(item);
         }
      });
   }
}
