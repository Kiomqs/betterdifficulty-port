package net.taczer.betterdifficulty.fabric;

import net.minecraft.world.level.storage.SavedDataStorage;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.core.UUIDUtil;
import java.nio.file.Path;
import java.nio.file.Files;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.util.datafix.DataFixTypes;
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
   private static final SavedDataType<FabricDifficultySavedData> TYPE = new SavedDataType<>(
      BetterDifficultyFabricEntrypoint.id("state"),
      FabricDifficultySavedData::new,
      CompoundTag.CODEC.xmap(FabricDifficultySavedData::load, FabricDifficultySavedData::save),
      DataFixTypes.LEVEL
   );

   private FabricDifficultySavedData() {
   }

   public static FabricDifficultySavedData get(MinecraftServer server) {
      SavedDataStorage storage = server.overworld().getDataStorage();
      FabricDifficultySavedData data = storage.get(TYPE);
      if (data == null) {
         data = new FabricDifficultySavedData();
         CompoundTag legacy = readLegacy(server);
         if (legacy != null) {
            data.readIntoRuntime(legacy);
            data.setDirty();
         }

         storage.set(TYPE, data);
      }

      return data;
   }

   /** Worlds saved by the 1.21.1 version keep the state in data/betterdifficulty_state.dat. */
   private static CompoundTag readLegacy(MinecraftServer server) {
      Path file = server.getWorldPath(LevelResource.ROOT).resolve("data").resolve("betterdifficulty_state.dat");
      if (!Files.isRegularFile(file)) {
         return null;
      }

      try {
         return NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap()).getCompound("data").orElse(null);
      } catch (IOException exception) {
         BetterDifficultyFabricEntrypoint.LOGGER.warn("Could not read the old Better Difficulty save {}", file, exception);
         return null;
      }
   }

   private static FabricDifficultySavedData load(CompoundTag tag) {
      FabricDifficultySavedData data = new FabricDifficultySavedData();
      data.readIntoRuntime(tag);
      return data;
   }

   private CompoundTag save() {
      CompoundTag tag = new CompoundTag();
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
      FabricDifficultyRuntime.WORLD_STATE.globalStage(readStage(tag.getStringOr("global_stage", ""), GameStage.NORMAL));
      FabricDifficultyRuntime.WORLD_STATE.bloodMoonActive(tag.getBooleanOr("blood_moon_active", false));
      boolean scheduled = tag.getBooleanOr("blood_moon_scheduled_for_next_night", tag.getBooleanOr("force_blood_moon", false));
      FabricDifficultyRuntime.WORLD_STATE.bloodMoonScheduledForNextNight(scheduled);
      FabricDifficultyRuntime.WORLD_STATE.bloodMoonLastRollDay(tag.getLongOr("blood_moon_last_roll_day", -1L));
      loadPlayerStages(tag);
      loadTreasureProgress(tag);
      loadFishingCounter(tag);
   }

   private static ListTag savePlayerStages() {
      ListTag stages = new ListTag();

      for (Entry<UUID, GameStage> entry : FabricDifficultyRuntime.WORLD_STATE.playerStages().entrySet()) {
         CompoundTag playerTag = new CompoundTag();
         playerTag.store("player", UUIDUtil.CODEC, entry.getKey());
         playerTag.putString("stage", entry.getValue().name());
         stages.add(playerTag);
      }

      return stages;
   }

   private static ListTag saveTreasureProgress() {
      ListTag players = new ListTag();

      for (Entry<UUID, PlayerTreasureProgress> entry : FabricDifficultyRuntime.TREASURE_REPOSITORY.snapshot().entrySet()) {
         CompoundTag playerTag = new CompoundTag();
         playerTag.store("player", UUIDUtil.CODEC, entry.getKey());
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
         playerTag.store("player", UUIDUtil.CODEC, entry.getKey());
         playerTag.putInt("counter", entry.getValue());
         counters.add(playerTag);
      }

      return counters;
   }

   private static void loadPlayerStages(CompoundTag rootTag) {
      ListTag playerStages = rootTag.getListOrEmpty("player_stages");

      for (int i = 0; i < playerStages.size(); i++) {
         CompoundTag entry = playerStages.getCompoundOrEmpty(i);
         UUID playerId = entry.read("player", UUIDUtil.CODEC).orElse(null);
            if (playerId != null) {
            GameStage stage = readStage(entry.getStringOr("stage", ""), GameStage.NORMAL);
            FabricDifficultyRuntime.WORLD_STATE.playerStages().put(playerId, stage);
         }
      }
   }

   private static void loadTreasureProgress(CompoundTag rootTag) {
      ListTag players = rootTag.getListOrEmpty("treasure_progress");
      Map<UUID, PlayerTreasureProgress> loaded = new HashMap<>();

      for (int i = 0; i < players.size(); i++) {
         CompoundTag playerTag = players.getCompoundOrEmpty(i);
         UUID playerId = playerTag.read("player", UUIDUtil.CODEC).orElse(null);
            if (playerId != null) {
            PlayerTreasureProgress progress = new PlayerTreasureProgress();
            ListTag bags = playerTag.getListOrEmpty("bags");

            for (int bagIndex = 0; bagIndex < bags.size(); bagIndex++) {
               CompoundTag bagTag = bags.getCompoundOrEmpty(bagIndex);
               TreasureBagType bagType = readBagType(bagTag.getStringOr("bag", ""));
               PlayerTreasureProgress.BagProgress bagProgress = progress.getOrCreate(bagType);
               ListTag items = bagTag.getListOrEmpty("items");

               for (int itemIndex = 0; itemIndex < items.size(); itemIndex++) {
                  CompoundTag itemTag = items.getCompoundOrEmpty(itemIndex);
                  String itemId = itemTag.getStringOr("item_id", "");
                  if (!itemId.isBlank()) {
                     boolean unlocked = itemTag.getBooleanOr("unlocked", false);
                     int quality = itemTag.getIntOr("quality", 0);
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
      ListTag counters = rootTag.getListOrEmpty("fishing_counter");

      for (int i = 0; i < counters.size(); i++) {
         CompoundTag entry = counters.getCompoundOrEmpty(i);
         UUID playerId = entry.read("player", UUIDUtil.CODEC).orElse(null);
            if (playerId != null) {
            FabricDifficultyRuntime.FISHING_COUNTER.put(playerId, Math.max(0, entry.getIntOr("counter", 0)));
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
