package net.taczer.betterdifficulty.common.api;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class PlayerTreasureProgress {
   private final Map<TreasureBagType, PlayerTreasureProgress.BagProgress> bags = new EnumMap<>(TreasureBagType.class);

   public PlayerTreasureProgress.BagProgress getOrCreate(TreasureBagType bagType) {
      return this.bags.computeIfAbsent(bagType, key -> new PlayerTreasureProgress.BagProgress());
   }

   public Map<TreasureBagType, PlayerTreasureProgress.BagProgress> bags() {
      return this.bags;
   }

   public static final class BagProgress {
      private final List<PlayerTreasureProgress.ItemProgress> items = new ArrayList<>();

      public List<PlayerTreasureProgress.ItemProgress> items() {
         return this.items;
      }
   }

   public static final class ItemProgress {
      private String itemId;
      private boolean unlocked;
      private int quality;

      public ItemProgress() {
      }

      public ItemProgress(String itemId, boolean unlocked, int quality) {
         this.itemId = itemId;
         this.unlocked = unlocked;
         this.quality = quality;
      }

      public String itemId() {
         return this.itemId;
      }

      public void setItemId(String itemId) {
         this.itemId = itemId;
      }

      public boolean unlocked() {
         return this.unlocked;
      }

      public void setUnlocked(boolean unlocked) {
         this.unlocked = unlocked;
      }

      public int quality() {
         return this.quality;
      }

      public void setQuality(int quality) {
         this.quality = quality;
      }
   }
}
