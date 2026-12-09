package net.taczer.betterdifficulty.common.api;

import java.util.Locale;

public enum TreasureBagType {
   ANGLER,
   ELDER_GUARDIAN,
   ENDER_DRAGON,
   PILLAGER,
   WARDEN,
   WITHER,
   ELDER;

   private static final TreasureBagType[] VALUES = values();

   public String idPath() {
      return this.name().toLowerCase(Locale.ROOT);
   }

   public static TreasureBagType fromOrdinal(int ordinal) {
      return ordinal >= 0 && ordinal < VALUES.length ? VALUES[ordinal] : ANGLER;
   }
}
