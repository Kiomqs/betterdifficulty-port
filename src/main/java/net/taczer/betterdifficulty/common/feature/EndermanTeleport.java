package net.taczer.betterdifficulty.common.feature;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.taczer.betterdifficulty.common.BetterDifficultyCommonBootstrap;
import net.taczer.betterdifficulty.common.api.GameStage;

public final class EndermanTeleport {
   static final float CHANCE = 0.5F;
   static final double OFFSET = 6.0;
   private static final int ATTEMPTS = 8;

   private EndermanTeleport() {
   }

   public static void afterDamage(LivingEntity victim, DamageSource source) {
      if (victim.level() instanceof ServerLevel level && victim.isAlive()) {
         if (source.getEntity() instanceof Enderman && source.isDirect()) {
            if (BetterDifficultyCommonBootstrap.config().difficultyFeatures.isEnabled("enderman_teleport_attack")
               && BetterDifficultyCommonBootstrap.globalStage().atLeast(GameStage.MASTER)) {
               float crd = level.getCurrentDifficultyAt(victim.blockPosition()).getSpecialMultiplier();
               if (!(level.getRandom().nextFloat() >= 0.5F * crd)) {
                  teleportNearby(level, victim);
               }
            }
         }
      }
   }

   static boolean teleportNearby(ServerLevel level, LivingEntity victim) {
      double fromX = victim.getX();
      double fromY = victim.getY();
      double fromZ = victim.getZ();

      for (int attempt = 0; attempt < 8; attempt++) {
         double x = fromX + (level.getRandom().nextDouble() * 2.0 - 1.0) * 6.0;
         double z = fromZ + (level.getRandom().nextDouble() * 2.0 - 1.0) * 6.0;
         double y = fromY + level.getRandom().nextInt(4);
         if (victim.randomTeleport(x, y, z, true, BlockTags.ENDERMAN_DOES_NOT_TELEPORT_TO)) {
            level.playSound(null, fromX, fromY, fromZ, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.0F, 1.0F);
            victim.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F);
            return true;
         }
      }

      return false;
   }
}
