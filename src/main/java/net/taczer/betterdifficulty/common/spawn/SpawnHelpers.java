package net.taczer.betterdifficulty.common.spawn;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;

public final class SpawnHelpers {
   private static final int FREE_SPOT_ATTEMPTS = 8;
   private static final double COMPANION_SPREAD = 1.5;

   private SpawnHelpers() {
   }

   public static Vec3 findFreeSpot(ServerLevel level, EntityType<?> type, Vec3 origin, double spread) {
      for (int attempt = 0; attempt < 8; attempt++) {
         double x = origin.x + (level.getRandom().nextDouble() * 2.0 - 1.0) * spread;
         double z = origin.z + (level.getRandom().nextDouble() * 2.0 - 1.0) * spread;
         if (level.noCollision(type.getSpawnAABB(x, origin.y, z))) {
            return new Vec3(x, origin.y, z);
         }
      }

      return null;
   }

   public static void spawnCompanion(Monster original, String tag) {
      if (original.level() instanceof ServerLevel level) {
         if (original.getType().create(level, EntitySpawnReason.EVENT) instanceof Monster companion) {
            Vec3 spot = findFreeSpot(level, companion.getType(), original.position(), 1.5);
            if (spot != null) {
               companion.snapTo(spot.x, spot.y, spot.z, level.getRandom().nextFloat() * 360.0F, 0.0F);
               companion.addTag(tag);
               companion.finalizeSpawn(level, level.getCurrentDifficultyAt(BlockPos.containing(spot)), EntitySpawnReason.EVENT, null);
               level.addFreshEntityWithPassengers(companion);
            }
         }
      }
   }
}
