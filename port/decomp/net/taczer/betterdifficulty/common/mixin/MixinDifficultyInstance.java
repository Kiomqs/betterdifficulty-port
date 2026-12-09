package net.taczer.betterdifficulty.common.mixin;

import net.minecraft.class_1266;
import net.minecraft.class_3532;
import net.taczer.betterdifficulty.common.BetterDifficultyCommonBootstrap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_1266.class})
public abstract class MixinDifficultyInstance {
   @Inject(
      method = {"method_5458()F"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void betterdifficulty$addStagePenalty(CallbackInfoReturnable<Float> callback) {
      float penalty = BetterDifficultyCommonBootstrap.config()
         .crdPenalty(BetterDifficultyCommonBootstrap.globalStage(), BetterDifficultyCommonBootstrap.bloodMoonActive());
      if (penalty != 0.0F) {
         callback.setReturnValue(class_3532.method_15363(callback.getReturnValueF() + penalty, 0.0F, 1.0F));
      }
   }
}
