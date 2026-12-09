package net.taczer.betterdifficulty.common.treasure;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.class_5819;

public final class TreasureBagRoller {
   public static <T> Map<T, Integer> roll(int rolls, List<TreasureBagRoller.RollEntry<T>> entries, class_5819 random) {
      if (rolls > 0 && !entries.isEmpty()) {
         int totalWeight = entries.stream().mapToInt(TreasureBagRoller.RollEntry::weight).sum();
         if (totalWeight <= 0) {
            return Map.of();
         } else {
            Map<T, Integer> amounts = new LinkedHashMap<>();

            for (int roll = 0; roll < rolls; roll++) {
               TreasureBagRoller.RollEntry<T> selected = pickWeighted(entries, totalWeight, random);
               if (selected != null && !(random.method_43058() * 100.0 > selected.chance())) {
                  int count = selected.minCount() + random.method_43048(selected.maxCount() - selected.minCount() + 1);
                  if (count > 0) {
                     amounts.merge(selected.value(), count, Integer::sum);
                  }
               }
            }

            return amounts;
         }
      } else {
         return Map.of();
      }
   }

   private static <T> TreasureBagRoller.RollEntry<T> pickWeighted(List<TreasureBagRoller.RollEntry<T>> entries, int totalWeight, class_5819 random) {
      int ticket = random.method_43048(totalWeight);
      int current = 0;

      for (TreasureBagRoller.RollEntry<T> entry : entries) {
         current += entry.weight();
         if (ticket < current) {
            return entry;
         }
      }

      return null;
   }

   private TreasureBagRoller() {
   }

   public record RollEntry<T>(T value, int weight, double chance, int minCount, int maxCount) {
   }
}
