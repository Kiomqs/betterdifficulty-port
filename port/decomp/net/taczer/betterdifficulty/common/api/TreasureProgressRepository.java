package net.taczer.betterdifficulty.common.api;

import java.util.Map;
import java.util.UUID;

public interface TreasureProgressRepository {
   PlayerTreasureProgress getOrCreate(UUID var1);

   Map<UUID, PlayerTreasureProgress> snapshot();

   void replaceAll(Map<UUID, PlayerTreasureProgress> var1);

   void clear();
}
