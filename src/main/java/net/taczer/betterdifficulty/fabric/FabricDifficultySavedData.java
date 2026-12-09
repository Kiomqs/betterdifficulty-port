package net.taczer.betterdifficulty.fabric;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData.Factory;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.server.MinecraftServer;
import net.taczer.betterdifficulty.common.api.GameStage;
import net.taczer.betterdifficulty.common.api.PlayerTreasureProgress;
import net.taczer.betterdifficulty.common.api.TreasureBagType;

public final class FabricDifficultySavedData extends SavedData {
   private static final String DATA_NAME = "betterdifficulty_state";
   private static final String TAG_GLOBAL_STAGE = "global_stage";
   private static final String TAG_BLOOD_MOON = "blood_moon_active";
   private static final String TAG_BLOOD_MOON_SCHEDULED_NEXT_NIGHT = "blood_moon_scheduled_for_next_night";
   private static final String TAG_FORCE_BLOOD_MOON_LEGACY = "force_blood_moon";
   private static final String TAG_BLOOD_MOON_LAST_ROLL_DAY = "blood_moon_last_roll_day";
   private static final String TAG_PLAYER_STAGES = "player_stages";
   private static final String TAG_TREASURE_PROGRESS = "treasure_progress";
   private static final String TAG_FISHING_COUNTER = "fishing_counter";
   private static final String TAG_PLAYER_ID = "player";
   private static final String TAG_STAGE = "stage";
   private static final String TAG_COUNTER = "counter";
   private static final String TAG_BAGS = "bags";
   private static final String TAG_BAG = "bag";
   private static final String TAG_ITEMS = "items";
   private static final String TAG_ITEM_ID = "item_id";
   private static final String TAG_UNLOCKED = "unlocked";
   private static final String TAG_QUALITY = "quality";
   private static final Factory<FabricDifficultySavedData> FACTORY = new Factory(
      FabricDifficultySavedData::new, FabricDifficultySavedData::load, DataFixTypes.LEVEL
   );

   private FabricDifficultySavedData() {
   }

   public static FabricDifficultySavedData get(MinecraftServer server) {
      return (FabricDifficultySavedData)server.overworld().getDataStorage().computeIfAbsent(FACTORY, "betterdifficulty_state");
   }

   private static FabricDifficultySavedData load(CompoundTag tag, Provider registries) {
      FabricDifficultySavedData data = new FabricDifficultySavedData();
      data.readIntoRuntime(tag);
      return data;
   }

   public CompoundTag save(CompoundTag tag, Provider registries) {
      tag.putString("global_stage", FabricDifficultyRuntime.WORLD_STATE.globalStage().name());
      tag.putBoolean("blood_moon_active", FabricDifficultyRuntime.WORLD_STATE.bloodMoonActive());
      tag.putBoolean("blood_moon_scheduled_for_next_night", FabricDifficultyRuntime.WORLD_STATE.bloodMoonScheduledForNextNight());
      tag.putLong("blood_moon_last_roll_day", FabricDifficultyRuntime.WORLD_STATE.bloodMoonLastRollDay());
      tag.put("player_stages", savePlayerStages());
      tag.put("treasure_progress", saveTreasureProgress());
      tag.put("fishing_counter", saveFishingCounter());
      return tag;
   }

   private void readIntoRuntime(CompoundTag tag) {
      FabricDifficultyRuntime.resetState();
      FabricDifficultyRuntime.WORLD_STATE.globalStage(readStage(tag.getString("global_stage"), GameStage.NORMAL));
      FabricDifficultyRuntime.WORLD_STATE.bloodMoonActive(tag.getBoolean("blood_moon_active"));
      boolean scheduled = tag.contains("blood_moon_scheduled_for_next_night")
         ? tag.getBoolean("blood_moon_scheduled_for_next_night")
         : tag.getBoolean("force_blood_moon");
      FabricDifficultyRuntime.WORLD_STATE.bloodMoonScheduledForNextNight(scheduled);
      FabricDifficultyRuntime.WORLD_STATE
         .bloodMoonLastRollDay(tag.contains("blood_moon_last_roll_day") ? tag.getLong("blood_moon_last_roll_day") : -1L);
      loadPlayerStages(tag);
      loadTreasureProgress(tag);
      loadFishingCounter(tag);
   }

   private static ListTag savePlayerStages() {
      ListTag stages = new ListTag();

      for (Entry<UUID, GameStage> entry : FabricDifficultyRuntime.WORLD_STATE.playerStages().entrySet()) {
         CompoundTag playerTag = new CompoundTag();
         playerTag.putUUID("player", entry.getKey());
         playerTag.putString("stage", entry.getValue().name());
         stages.add(playerTag);
      }

      return stages;
   }

   private static ListTag saveTreasureProgress() {
      ListTag players = new ListTag();

      for (Entry<UUID, PlayerTreasureProgress> entry : FabricDifficultyRuntime.TREASURE_REPOSITORY.snapshot().entrySet()) {
         CompoundTag playerTag = new CompoundTag();
         playerTag.putUUID("player", entry.getKey());
         ListTag bags = new ListTag();

         for (Entry<TreasureBagType, PlayerTreasureProgress.BagProgress> bagEntry : entry.getValue().bags().entrySet()) {
            CompoundTag bagTag = new CompoundTag();
            bagTag.putString("bag", bagEntry.getKey().name());
            ListTag items = new ListTag();

            for (PlayerTreasureProgress.ItemProgress item : bagEntry.getValue().items()) {
               if (item.itemId() != null && !item.itemId().isBlank()) {
                  CompoundTag itemTag = new CompoundTag();
                  itemTag.putString("item_id", item.itemId());
                  itemTag.putBoolean("unlocked", item.unlocked());
                  itemTag.putInt("quality", item.quality());
                  items.add(itemTag);
               }
            }

            bagTag.put("items", items);
            bags.add(bagTag);
         }

         playerTag.put("bags", bags);
         players.add(playerTag);
      }

      return players;
   }

   private static ListTag saveFishingCounter() {
      ListTag counters = new ListTag();

      for (Entry<UUID, Integer> entry : FabricDifficultyRuntime.FISHING_COUNTER.entrySet()) {
         CompoundTag playerTag = new CompoundTag();
         playerTag.putUUID("player", entry.getKey());
         playerTag.putInt("counter", entry.getValue());
         counters.add(playerTag);
      }

      return counters;
   }

   private static void loadPlayerStages(CompoundTag rootTag) {
      ListTag playerStages = rootTag.getList("player_stages", 10);

      for (int i = 0; i < playerStages.size(); i++) {
         CompoundTag entry = playerStages.getCompound(i);
         if (entry.hasUUID("player")) {
            UUID playerId = entry.getUUID("player");
            GameStage stage = readStage(entry.getString("stage"), GameStage.NORMAL);
            FabricDifficultyRuntime.WORLD_STATE.playerStages().put(playerId, stage);
         }
      }
   }

   private static void loadTreasureProgress(CompoundTag rootTag) {
      ListTag players = rootTag.getList("treasure_progress", 10);
      Map<UUID, PlayerTreasureProgress> loaded = new HashMap<>();

      for (int i = 0; i < players.size(); i++) {
         CompoundTag playerTag = players.getCompound(i);
         if (playerTag.hasUUID("player")) {
            UUID playerId = playerTag.getUUID("player");
            PlayerTreasureProgress progress = new PlayerTreasureProgress();
            ListTag bags = playerTag.getList("bags", 10);

            for (int bagIndex = 0; bagIndex < bags.size(); bagIndex++) {
               CompoundTag bagTag = bags.getCompound(bagIndex);
               TreasureBagType bagType = readBagType(bagTag.getString("bag"));
               PlayerTreasureProgress.BagProgress bagProgress = progress.getOrCreate(bagType);
               ListTag items = bagTag.getList("items", 10);

               for (int itemIndex = 0; itemIndex < items.size(); itemIndex++) {
                  CompoundTag itemTag = items.getCompound(itemIndex);
                  String itemId = itemTag.getString("item_id");
                  if (!itemId.isBlank()) {
                     boolean unlocked = itemTag.getBoolean("unlocked");
                     int quality = itemTag.getInt("quality");
                     bagProgress.items().add(new PlayerTreasureProgress.ItemProgress(itemId, unlocked, quality));
                  }
               }
            }

            loaded.put(playerId, progress);
         }
      }

      FabricDifficultyRuntime.TREASURE_REPOSITORY.replaceAll(loaded);
   }

   private static void loadFishingCounter(CompoundTag rootTag) {
      ListTag counters = rootTag.getList("fishing_counter", 10);

      for (int i = 0; i < counters.size(); i++) {
         CompoundTag entry = counters.getCompound(i);
         if (entry.hasUUID("player")) {
            UUID playerId = entry.getUUID("player");
            FabricDifficultyRuntime.FISHING_COUNTER.put(playerId, Math.max(0, entry.getInt("counter")));
         }
      }
   }

   private static GameStage readStage(String rawStage, GameStage fallback) {
      try {
         return GameStage.valueOf(rawStage);
      } catch (IllegalArgumentException var3) {
         return fallback;
      }
   }

   private static TreasureBagType readBagType(String rawType) {
      try {
         return TreasureBagType.valueOf(rawType);
      } catch (IllegalArgumentException var2) {
         return TreasureBagType.ANGLER;
      }
   }
}
