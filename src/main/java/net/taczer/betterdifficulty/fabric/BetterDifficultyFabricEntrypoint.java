package net.taczer.betterdifficulty.fabric;

import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import com.mojang.logging.LogUtils;
import java.util.EnumMap;
import java.util.Map;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStarted;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopped;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.world.item.Item;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.taczer.betterdifficulty.common.BetterDifficultyCommonBootstrap;
import net.taczer.betterdifficulty.common.api.TreasureBagType;
import org.slf4j.Logger;

public final class BetterDifficultyFabricEntrypoint implements ModInitializer {
   public static final String MOD_ID = "betterdifficulty";
   public static final Logger LOGGER = LogUtils.getLogger();
   public static final Map<TreasureBagType, Item> TREASURE_BAGS = new EnumMap<>(TreasureBagType.class);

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
         LOGGER.info("Loaded BetterDifficulty Fabric runtime for {}", server.getMotd());
      });
      ServerLifecycleEvents.SERVER_STOPPED.register((ServerStopped)server -> FabricDifficultyRuntime.unbindServer());
   }

   public static Identifier id(String path) {
      return Identifier.fromNamespaceAndPath("betterdifficulty", path);
   }

   private static void registerItems() {
      if (TREASURE_BAGS.isEmpty()) {
         TREASURE_BAGS.put(TreasureBagType.ANGLER, registerItem("angler_treasure_bag", TreasureBagType.ANGLER));
         TREASURE_BAGS.put(
            TreasureBagType.ELDER_GUARDIAN, registerItem("elder_guardian_treasure_bag", TreasureBagType.ELDER_GUARDIAN)
         );
         TREASURE_BAGS.put(TreasureBagType.ENDER_DRAGON, registerItem("ender_dragon_treasure_bag", TreasureBagType.ENDER_DRAGON));
         TREASURE_BAGS.put(TreasureBagType.PILLAGER, registerItem("pillager_treasure_bag", TreasureBagType.PILLAGER));
         TREASURE_BAGS.put(TreasureBagType.WARDEN, registerItem("warden_treasure_bag", TreasureBagType.WARDEN));
         TREASURE_BAGS.put(TreasureBagType.WITHER, registerItem("wither_treasure_bag", TreasureBagType.WITHER));
         TREASURE_BAGS.put(TreasureBagType.ELDER, registerItem("elder_treasure_bag", TreasureBagType.ELDER));
      }
   }

   private static Item registerItem(String path, TreasureBagType type) {
      ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(path));
      return Registry.register(BuiltInRegistries.ITEM, key, new FabricTreasureBagItem(type, key));
   }

   private static void registerCreativeTab() {
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(entries -> {
         for (Item item : TREASURE_BAGS.values()) {
            entries.accept(item);
         }
      });
   }
}
