package net.taczer.betterdifficulty.common.treasure;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.taczer.betterdifficulty.common.api.TreasureBagType;

public final class TreasureBagDropConfigFiles {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final int FILE_VERSION = 1;

   public static TreasureBagDropConfigFiles.LoadResult loadAll(Path rootDirectory, Consumer<String> warningSink) {
      int createdFiles = 0;
      int loadedFiles = 0;
      int warningCount = 0;
      Map<TreasureBagType, TreasureBagDropConfigFiles.BagFile> loaded = new EnumMap<>(TreasureBagType.class);

      try {
         Files.createDirectories(rootDirectory);
      } catch (IOException var12) {
         warningSink.accept("Failed to create treasure bag config directory: " + rootDirectory + " (" + var12.getMessage() + ")");
         return new TreasureBagDropConfigFiles.LoadResult(rootDirectory, loaded, loadedFiles, createdFiles, 1);
      }

      for (TreasureBagType bagType : TreasureBagType.values()) {
         Path file = rootDirectory.resolve(bagType.idPath() + ".json");
         if (Files.notExists(file)) {
            try {
               writeDefaultFile(file, bagType);
               createdFiles++;
            } catch (IOException var13) {
               warningSink.accept("Failed to write default treasure bag config: " + file + " (" + var13.getMessage() + ")");
               warningCount++;
               continue;
            }
         }

         TreasureBagDropConfigFiles.ParseResult parsed = readBagFile(file, bagType, warningSink);
         warningCount += parsed.warningCount();
         if (parsed.bagFile() != null) {
            loaded.put(bagType, parsed.bagFile());
            loadedFiles++;
         }
      }

      return new TreasureBagDropConfigFiles.LoadResult(rootDirectory, loaded, loadedFiles, createdFiles, warningCount);
   }

   private static TreasureBagDropConfigFiles.ParseResult readBagFile(Path file, TreasureBagType bagType, Consumer<String> warningSink) {
      int warnings = 0;

      try {
         TreasureBagDropConfigFiles.ParseResult entries;
         try (Reader reader = Files.newBufferedReader(file)) {
            JsonElement element = JsonParser.parseReader(reader);
            if (!element.isJsonObject()) {
               warningSink.accept("Treasure bag config is not an object: " + file);
               return new TreasureBagDropConfigFiles.ParseResult(null, 1);
            }

            JsonObject json = element.getAsJsonObject();
            int version = getInt(json, "version", 1);
            int rolls = getInt(json, "rolls", 0);
            if (rolls < 0) {
               warningSink.accept("Invalid rolls in " + file + ": " + rolls + " (must be >= 0)");
               warnings++;
               rolls = 0;
            }

            JsonElement rawEntries = json.get("entries");
            if (rawEntries != null && rawEntries.isJsonArray()) {
               List<TreasureBagDropConfigFiles.Entry> entriesx = new ArrayList<>();
               JsonArray array = rawEntries.getAsJsonArray();

               for (int index = 0; index < array.size(); index++) {
                  JsonElement rawEntry = array.get(index);
                  if (!rawEntry.isJsonObject()) {
                     warningSink.accept("Entry #" + index + " in " + file + " is not an object.");
                     warnings++;
                  } else {
                     JsonObject entryJson = rawEntry.getAsJsonObject();
                     String item = getString(entryJson, "item", "");
                     int weight = getInt(entryJson, "weight", 0);
                     double chance = getDouble(entryJson, "chance", -1.0);
                     int minCount = getInt(entryJson, "min_count", 0);
                     int maxCount = getInt(entryJson, "max_count", 0);
                     boolean valid = true;
                     if (item.isBlank()) {
                        warningSink.accept("Entry #" + index + " in " + file + " has empty item.");
                        valid = false;
                     }

                     if (weight <= 0) {
                        warningSink.accept("Entry #" + index + " in " + file + " has invalid weight: " + weight);
                        valid = false;
                     }

                     if (chance < 0.0 || chance > 100.0) {
                        warningSink.accept("Entry #" + index + " in " + file + " has invalid chance: " + chance + " (expected 0..100)");
                        valid = false;
                     }

                     if (minCount < 1) {
                        warningSink.accept("Entry #" + index + " in " + file + " has invalid min_count: " + minCount + " (expected >= 1)");
                        valid = false;
                     }

                     if (maxCount < minCount) {
                        warningSink.accept("Entry #" + index + " in " + file + " has invalid max_count: " + maxCount + " (expected >= min_count)");
                        valid = false;
                     }

                     if (!valid) {
                        warnings++;
                     } else {
                        entriesx.add(new TreasureBagDropConfigFiles.Entry(item, weight, chance, minCount, maxCount));
                     }
                  }
               }

               if (entriesx.isEmpty()) {
                  warningSink.accept("No valid entries in " + file + " for bag " + bagType.idPath() + ". Falling back to built-in loot.");
                  return new TreasureBagDropConfigFiles.ParseResult(null, warnings + 1);
               }

               return new TreasureBagDropConfigFiles.ParseResult(new TreasureBagDropConfigFiles.BagFile(version, rolls, List.copyOf(entriesx)), warnings);
            }

            warningSink.accept("Missing or invalid entries array in " + file);
            entries = new TreasureBagDropConfigFiles.ParseResult(null, warnings + 1);
         }

         return entries;
      } catch (JsonParseException | IOException var24) {
         warningSink.accept("Failed to parse treasure bag config file " + file + ": " + var24.getMessage());
         return new TreasureBagDropConfigFiles.ParseResult(null, 1);
      }
   }

   private static void writeDefaultFile(Path file, TreasureBagType bagType) throws IOException {
      Files.createDirectories(file.getParent());
      JsonObject root = new JsonObject();
      root.addProperty("version", 1);
      root.addProperty("rolls", 2);
      JsonArray entries = new JsonArray();

      for (TreasureBagDropConfigFiles.Entry entry : defaultEntries(bagType)) {
         JsonObject object = new JsonObject();
         object.addProperty("item", entry.item());
         object.addProperty("weight", entry.weight());
         object.addProperty("chance", entry.chance());
         object.addProperty("min_count", entry.minCount());
         object.addProperty("max_count", entry.maxCount());
         entries.add(object);
      }

      root.add("entries", entries);

      try (Writer writer = Files.newBufferedWriter(file)) {
         GSON.toJson(root, writer);
      }
   }

   private static List<TreasureBagDropConfigFiles.Entry> defaultEntries(TreasureBagType bagType) {
      return switch (bagType) {
         case ANGLER -> List.of(
            new TreasureBagDropConfigFiles.Entry("minecraft:cod", 6, 100.0, 2, 6),
            new TreasureBagDropConfigFiles.Entry("minecraft:salmon", 4, 100.0, 1, 4),
            new TreasureBagDropConfigFiles.Entry("minecraft:prismarine_shard", 3, 65.0, 1, 3)
         );
         case ELDER_GUARDIAN -> List.of(
            new TreasureBagDropConfigFiles.Entry("minecraft:prismarine_crystals", 6, 100.0, 2, 5),
            new TreasureBagDropConfigFiles.Entry("minecraft:sponge", 2, 50.0, 1, 2),
            new TreasureBagDropConfigFiles.Entry("minecraft:nautilus_shell", 3, 70.0, 1, 2)
         );
         case ENDER_DRAGON -> List.of(
            new TreasureBagDropConfigFiles.Entry("minecraft:dragon_breath", 5, 100.0, 1, 3),
            new TreasureBagDropConfigFiles.Entry("minecraft:ender_pearl", 5, 100.0, 3, 8),
            new TreasureBagDropConfigFiles.Entry("minecraft:obsidian", 2, 55.0, 4, 12)
         );
         case PILLAGER -> List.of(
            new TreasureBagDropConfigFiles.Entry("minecraft:emerald", 6, 100.0, 2, 7),
            new TreasureBagDropConfigFiles.Entry("minecraft:crossbow", 2, 40.0, 1, 1),
            new TreasureBagDropConfigFiles.Entry("minecraft:arrow", 4, 90.0, 4, 16)
         );
         case WARDEN -> List.of(
            new TreasureBagDropConfigFiles.Entry("minecraft:echo_shard", 6, 100.0, 1, 3),
            new TreasureBagDropConfigFiles.Entry("minecraft:sculk_catalyst", 2, 55.0, 1, 1),
            new TreasureBagDropConfigFiles.Entry("minecraft:diamond", 2, 30.0, 1, 3)
         );
         case WITHER -> List.of(
            new TreasureBagDropConfigFiles.Entry("minecraft:nether_star", 1, 75.0, 1, 1),
            new TreasureBagDropConfigFiles.Entry("minecraft:blaze_rod", 5, 100.0, 2, 6),
            new TreasureBagDropConfigFiles.Entry("minecraft:coal", 4, 90.0, 4, 16)
         );
         case ELDER -> List.of(
            new TreasureBagDropConfigFiles.Entry("minecraft:netherite_scrap", 1, 35.0, 1, 2),
            new TreasureBagDropConfigFiles.Entry("minecraft:enchanted_golden_apple", 1, 15.0, 1, 1),
            new TreasureBagDropConfigFiles.Entry("minecraft:diamond", 4, 100.0, 2, 6),
            new TreasureBagDropConfigFiles.Entry("minecraft:experience_bottle", 5, 85.0, 2, 8)
         );
      };
   }

   private static int getInt(JsonObject object, String key, int fallback) {
      JsonElement element = object.get(key);
      return element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber() ? element.getAsInt() : fallback;
   }

   private static double getDouble(JsonObject object, String key, double fallback) {
      JsonElement element = object.get(key);
      return element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber() ? element.getAsDouble() : fallback;
   }

   private static String getString(JsonObject object, String key, String fallback) {
      JsonElement element = object.get(key);
      return element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isString() ? element.getAsString() : fallback;
   }

   private TreasureBagDropConfigFiles() {
   }

   public record BagFile(int version, int rolls, List<TreasureBagDropConfigFiles.Entry> entries) {
   }

   public record Entry(String item, int weight, double chance, int minCount, int maxCount) {
   }

   public record LoadResult(
      Path rootDirectory, Map<TreasureBagType, TreasureBagDropConfigFiles.BagFile> bagFiles, int loadedFiles, int createdFiles, int warningCount
   ) {
   }

   private record ParseResult(TreasureBagDropConfigFiles.BagFile bagFile, int warningCount) {
   }
}
