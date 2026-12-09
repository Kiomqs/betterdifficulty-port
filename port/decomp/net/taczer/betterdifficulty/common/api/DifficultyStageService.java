package net.taczer.betterdifficulty.common.api;

import java.util.UUID;

public interface DifficultyStageService {
   GameStage getGlobalStage();

   GameStage getPlayerStage(UUID var1);

   void setGlobalStage(GameStage var1);

   void setPlayerStage(UUID var1, GameStage var2);

   boolean increaseGlobalStage(GameStage var1);

   boolean increasePlayerStage(UUID var1, GameStage var2);
}
