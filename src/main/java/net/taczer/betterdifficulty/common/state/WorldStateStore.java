package net.taczer.betterdifficulty.common.state;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.taczer.betterdifficulty.common.api.GameStage;

public final class WorldStateStore {
   private GameStage globalStage = GameStage.NORMAL;
   private final Map<UUID, GameStage> playerStages = new HashMap<>();
   private boolean bloodMoonActive;
   private boolean bloodMoonScheduledForNextNight;
   private long bloodMoonLastRollDay = -1L;

   public GameStage globalStage() {
      return this.globalStage;
   }

   public void globalStage(GameStage globalStage) {
      this.globalStage = globalStage;
   }

   public Map<UUID, GameStage> playerStages() {
      return this.playerStages;
   }

   public boolean bloodMoonActive() {
      return this.bloodMoonActive;
   }

   public void bloodMoonActive(boolean bloodMoonActive) {
      this.bloodMoonActive = bloodMoonActive;
   }

   public boolean bloodMoonScheduledForNextNight() {
      return this.bloodMoonScheduledForNextNight;
   }

   public void bloodMoonScheduledForNextNight(boolean bloodMoonScheduledForNextNight) {
      this.bloodMoonScheduledForNextNight = bloodMoonScheduledForNextNight;
   }

   public long bloodMoonLastRollDay() {
      return this.bloodMoonLastRollDay;
   }

   public void bloodMoonLastRollDay(long bloodMoonLastRollDay) {
      this.bloodMoonLastRollDay = bloodMoonLastRollDay;
   }
}
