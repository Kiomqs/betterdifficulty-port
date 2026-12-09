package net.taczer.betterdifficulty.common.api;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public final class TreasureBagTypes {
   private static final List<TreasureBagType> BUILTIN = List.copyOf(Arrays.asList(TreasureBagType.values()));

   private TreasureBagTypes() {
   }

   public static List<TreasureBagType> builtinsOrdered() {
      return BUILTIN;
   }

   public static TreasureBagType byPath(String path) {
      if (path != null && !path.isBlank()) {
         String normalized = path.trim().toLowerCase(Locale.ROOT);

         for (TreasureBagType type : TreasureBagType.values()) {
            if (type.idPath().equals(normalized)) {
               return type;
            }
         }

         return null;
      } else {
         return null;
      }
   }
}
