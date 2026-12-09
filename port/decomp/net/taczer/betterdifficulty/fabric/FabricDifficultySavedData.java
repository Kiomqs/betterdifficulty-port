package net.taczer.betterdifficulty.fabric;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.class_18;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_4284;
import net.minecraft.class_18.class_8645;
import net.minecraft.class_7225.class_7874;
import net.minecraft.server.MinecraftServer;
import net.taczer.betterdifficulty.common.api.GameStage;
import net.taczer.betterdifficulty.common.api.PlayerTreasureProgress;
import net.taczer.betterdifficulty.common.api.TreasureBagType;

public final class FabricDifficultySavedData extends class_18 {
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
   private static final class_8645<FabricDifficultySavedData> FACTORY = new class_8645(
      FabricDifficultySavedData::new, FabricDifficultySavedData::load, class_4284.field_19212
   );

   private FabricDifficultySavedData() {
   }

   public static FabricDifficultySavedData get(MinecraftServer server) {
      return (FabricDifficultySavedData)server.method_30002().method_17983().method_17924(FACTORY, "betterdifficulty_state");
   }

   private static FabricDifficultySavedData load(class_2487 tag, class_7874 registries) {
      FabricDifficultySavedData data = new FabricDifficultySavedData();
      data.readIntoRuntime(tag);
      return data;
   }

   public class_2487 method_75(class_2487 tag, class_7874 registries) {
      tag.method_10582("global_stage", FabricDifficultyRuntime.WORLD_STATE.globalStage().name());
      tag.method_10556("blood_moon_active", FabricDifficultyRuntime.WORLD_STATE.bloodMoonActive());
      tag.method_10556("blood_moon_scheduled_for_next_night", FabricDifficultyRuntime.WORLD_STATE.bloodMoonScheduledForNextNight());
      tag.method_10544("blood_moon_last_roll_day", FabricDifficultyRuntime.WORLD_STATE.bloodMoonLastRollDay());
      tag.method_10566("player_stages", savePlayerStages());
      tag.method_10566("treasure_progress", saveTreasureProgress());
      tag.method_10566("fishing_counter", saveFishingCounter());
      return tag;
   }

   private void readIntoRuntime(class_2487 tag) {
      FabricDifficultyRuntime.resetState();
      FabricDifficultyRuntime.WORLD_STATE.globalStage(readStage(tag.method_10558("global_stage"), GameStage.NORMAL));
      FabricDifficultyRuntime.WORLD_STATE.bloodMoonActive(tag.method_10577("blood_moon_active"));
      boolean scheduled = tag.method_10545("blood_moon_scheduled_for_next_night")
         ? tag.method_10577("blood_moon_scheduled_for_next_night")
         : tag.method_10577("force_blood_moon");
      FabricDifficultyRuntime.WORLD_STATE.bloodMoonScheduledForNextNight(scheduled);
      FabricDifficultyRuntime.WORLD_STATE
         .bloodMoonLastRollDay(tag.method_10545("blood_moon_last_roll_day") ? tag.method_10537("blood_moon_last_roll_day") : -1L);
      loadPlayerStages(tag);
      loadTreasureProgress(tag);
      loadFishingCounter(tag);
   }

   private static class_2499 savePlayerStages() {
      class_2499 stages = new class_2499();

      for (Entry<UUID, GameStage> entry : FabricDifficultyRuntime.WORLD_STATE.playerStages().entrySet()) {
         class_2487 playerTag = new class_2487();
         playerTag.method_25927("player", entry.getKey());
         playerTag.method_10582("stage", entry.getValue().name());
         stages.add(playerTag);
      }

      return stages;
   }

   private static class_2499 saveTreasureProgress() {
      class_2499 players = new class_2499();

      for (Entry<UUID, PlayerTreasureProgress> entry : FabricDifficultyRuntime.TREASURE_REPOSITORY.snapshot().entrySet()) {
         class_2487 playerTag = new class_2487();
         playerTag.method_25927("player", entry.getKey());
         class_2499 bags = new class_2499();

         for (Entry<TreasureBagType, PlayerTreasureProgress.BagProgress> bagEntry : entry.getValue().bags().entrySet()) {
            class_2487 bagTag = new class_2487();
            bagTag.method_10582("bag", bagEntry.getKey().name());
            class_2499 items = new class_2499();

            for (PlayerTreasureProgress.ItemProgress item : bagEntry.getValue().items()) {
               if (item.itemId() != null && !item.itemId().isBlank()) {
                  class_2487 itemTag = new class_2487();
                  itemTag.method_10582("item_id", item.itemId());
                  itemTag.method_10556("unlocked", item.unlocked());
                  itemTag.method_10569("quality", item.quality());
                  items.add(itemTag);
               }
            }

            bagTag.method_10566("items", items);
            bags.add(bagTag);
         }

         playerTag.method_10566("bags", bags);
         players.add(playerTag);
      }

      return players;
   }

   private static class_2499 saveFishingCounter() {
      class_2499 counters = new class_2499();

      for (Entry<UUID, Integer> entry : FabricDifficultyRuntime.FISHING_COUNTER.entrySet()) {
         class_2487 playerTag = new class_2487();
         playerTag.method_25927("player", entry.getKey());
         playerTag.method_10569("counter", entry.getValue());
         counters.add(playerTag);
      }

      return counters;
   }

   private static void loadPlayerStages(class_2487 rootTag) {
      class_2499 playerStages = rootTag.method_10554("player_stages", 10);

      for (int i = 0; i < playerStages.size(); i++) {
         class_2487 entry = playerStages.method_10602(i);
         if (entry.method_25928("player")) {
            UUID playerId = entry.method_25926("player");
            GameStage stage = readStage(entry.method_10558("stage"), GameStage.NORMAL);
            FabricDifficultyRuntime.WORLD_STATE.playerStages().put(playerId, stage);
         }
      }
   }

   private static void loadTreasureProgress(class_2487 rootTag) {
      class_2499 players = rootTag.method_10554("treasure_progress", 10);
      Map<UUID, PlayerTreasureProgress> loaded = new HashMap<>();

      for (int i = 0; i < players.size(); i++) {
         class_2487 playerTag = players.method_10602(i);
         if (playerTag.method_25928("player")) {
            UUID playerId = playerTag.method_25926("player");
            PlayerTreasureProgress progress = new PlayerTreasureProgress();
            class_2499 bags = playerTag.method_10554("bags", 10);

            for (int bagIndex = 0; bagIndex < bags.size(); bagIndex++) {
               class_2487 bagTag = bags.method_10602(bagIndex);
               TreasureBagType bagType = readBagType(bagTag.method_10558("bag"));
               PlayerTreasureProgress.BagProgress bagProgress = progress.getOrCreate(bagType);
               class_2499 items = bagTag.method_10554("items", 10);

               for (int itemIndex = 0; itemIndex < items.size(); itemIndex++) {
                  class_2487 itemTag = items.method_10602(itemIndex);
                  String itemId = itemTag.method_10558("item_id");
                  if (!itemId.isBlank()) {
                     boolean unlocked = itemTag.method_10577("unlocked");
                     int quality = itemTag.method_10550("quality");
                     bagProgress.items().add(new PlayerTreasureProgress.ItemProgress(itemId, unlocked, quality));
                  }
               }
            }

            loaded.put(playerId, progress);
         }
      }

      FabricDifficultyRuntime.TREASURE_REPOSITORY.replaceAll(loaded);
   }

   private static void loadFishingCounter(class_2487 rootTag) {
      class_2499 counters = rootTag.method_10554("fishing_counter", 10);

      for (int i = 0; i < counters.size(); i++) {
         class_2487 entry = counters.method_10602(i);
         if (entry.method_25928("player")) {
            UUID playerId = entry.method_25926("player");
            FabricDifficultyRuntime.FISHING_COUNTER.put(playerId, Math.max(0, entry.method_10550("counter")));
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
