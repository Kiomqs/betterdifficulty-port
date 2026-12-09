package net.taczer.betterdifficulty.common.mixin;

import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.Mth;
import net.taczer.betterdifficulty.common.BetterDifficultyCommonBootstrap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({DifficultyInstance.class})
public abstract class MixinDifficultyInstance {
   @Inject(
      method = {"getSpecialMultiplier()F"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void betterdifficulty$addStagePenalty(CallbackInfoReturnable<Float> callback) {
      float penalty = BetterDifficultyCommonBootstrap.config()
         .crdPenalty(BetterDifficultyCommonBootstrap.globalStage(), BetterDifficultyCommonBootstrap.bloodMoonActive());
      if (penalty != 0.0F) {
         callback.setReturnValue(Mth.clamp(callback.getReturnValueF() + penalty, 0.0F, 1.0F));
      }
   }
}
