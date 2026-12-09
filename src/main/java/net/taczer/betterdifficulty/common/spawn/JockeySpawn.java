package net.taczer.betterdifficulty.common.spawn;

import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.taczer.betterdifficulty.common.api.GameStage;

public final class JockeySpawn {
   static final float CHANCE = 0.125F;

   private JockeySpawn() {
   }

   public static void tryApply(ServerLevel level, Monster monster, GameStage stage) {
      if (monster.getType() == EntityTypes.SPIDER
         && !monster.isVehicle()
         && stage.atLeast(GameStage.EXPERT)
         && !(level.getRandom().nextFloat() >= 0.125F)) {
         Skeleton skeleton = (Skeleton)EntityTypes.SKELETON.create(level, EntitySpawnReason.EVENT);
         if (skeleton != null) {
            skeleton.snapTo(monster.getX(), monster.getY(), monster.getZ(), monster.getYRot(), 0.0F);
            skeleton.finalizeSpawn(level, level.getCurrentDifficultyAt(monster.blockPosition()), EntitySpawnReason.JOCKEY, null);
            skeleton.startRiding(monster, true, true);
            level.addFreshEntity(skeleton);
         }
      }
   }

   public static void fixLegacyChickenJockey(Entity entity) {
      if (entity instanceof Chicken chicken && chicken.getFirstPassenger() instanceof Monster) {
         chicken.setChickenJockey(true);
      }

      if (entity instanceof Monster && entity.getVehicle() instanceof Chicken chicken) {
         chicken.setChickenJockey(true);
      }
   }
}
