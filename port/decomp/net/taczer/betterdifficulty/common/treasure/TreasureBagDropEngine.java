package net.taczer.betterdifficulty.common.treasure;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2960;
import net.minecraft.class_5819;
import net.minecraft.class_7923;
import net.taczer.betterdifficulty.common.api.TreasureBagType;

public final class TreasureBagDropEngine {
   public static Map<TreasureBagType, TreasureBagDropEngine.ResolvedBagFile> resolveAll(
      Map<TreasureBagType, TreasureBagDropConfigFiles.BagFile> bagFiles, Consumer<String> warningSink
   ) {
      Map<TreasureBagType, TreasureBagDropEngine.ResolvedBagFile> resolved = new EnumMap<>(TreasureBagType.class);

      for (Entry<TreasureBagType, TreasureBagDropConfigFiles.BagFile> bagEntry : bagFiles.entrySet()) {
         TreasureBagType bagType = bagEntry.getKey();
         TreasureBagDropConfigFiles.BagFile bagFile = bagEntry.getValue();
         List<TreasureBagDropEngine.ResolvedEntry> entries = new ArrayList<>();

         for (TreasureBagDropConfigFiles.Entry entry : bagFile.entries()) {
            class_2960 itemId = class_2960.method_12829(entry.item());
            if (itemId == null) {
               warningSink.accept("Invalid item id '" + entry.item() + "' in bag " + bagType.idPath() + ". Entry skipped.");
            } else {
               class_1792 item = (class_1792)class_7923.field_41178.method_10223(itemId);
               if (item == class_1802.field_8162) {
                  warningSink.accept("Unknown item '" + entry.item() + "' in bag " + bagType.idPath() + ". Entry skipped.");
               } else {
                  entries.add(new TreasureBagDropEngine.ResolvedEntry(item, itemId, entry.weight(), entry.chance(), entry.minCount(), entry.maxCount()));
               }
            }
         }

         if (entries.isEmpty()) {
            warningSink.accept("Bag " + bagType.idPath() + " has no valid runtime entries. Built-in fallback will be used.");
         } else {
            resolved.put(bagType, new TreasureBagDropEngine.ResolvedBagFile(bagFile.version(), bagFile.rolls(), List.copyOf(entries)));
         }
      }

      return resolved;
   }

   public static List<class_1799> generate(TreasureBagDropEngine.ResolvedBagFile bagFile, class_5819 random) {
      if (bagFile.rolls() > 0 && !bagFile.entries().isEmpty()) {
         List<TreasureBagRoller.RollEntry<class_1792>> rollEntries = bagFile.entries()
            .stream()
            .map(entry -> new TreasureBagRoller.RollEntry<>(entry.item(), entry.weight(), entry.chance(), entry.minCount(), entry.maxCount()))
            .toList();
         Map<class_1792, Integer> amounts = new LinkedHashMap<>(TreasureBagRoller.roll(bagFile.rolls(), rollEntries, random));
         List<class_1799> generated = new ArrayList<>();

         for (Entry<class_1792, Integer> stackEntry : amounts.entrySet()) {
            class_1792 item = stackEntry.getKey();
            int remaining = stackEntry.getValue();
            int maxSize = Math.max(1, item.method_7882());

            while (remaining > 0) {
               int split = Math.min(remaining, maxSize);
               generated.add(new class_1799(item, split));
               remaining -= split;
            }
         }

         return generated;
      } else {
         return List.of();
      }
   }

   private TreasureBagDropEngine() {
   }

   public record ResolvedBagFile(int version, int rolls, List<TreasureBagDropEngine.ResolvedEntry> entries) {
   }

   public record ResolvedEntry(class_1792 item, class_2960 itemId, int weight, double chance, int minCount, int maxCount) {
   }
}
