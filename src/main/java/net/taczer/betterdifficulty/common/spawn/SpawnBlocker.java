package net.taczer.betterdifficulty.common.spawn;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.taczer.betterdifficulty.common.BetterDifficultyCommonBootstrap;

public final class SpawnBlocker {
   static final int RADIUS = 32;

   private SpawnBlocker() {
   }

   public static boolean blocksNaturalSpawn(ServerLevel level, Mob mob) {
      if (!(mob instanceof Monster) || level.dimension() != Level.OVERWORLD || BetterDifficultyCommonBootstrap.bloodMoonActive()) {
         return false;
      } else {
         return !BetterDifficultyCommonBootstrap.config().difficultyFeatures.isEnabled("spawn_blocker")
            ? false
            : mob.blockPosition().distSqr(level.getRespawnData().pos()) <= 1024.0;
      }
   }
}
