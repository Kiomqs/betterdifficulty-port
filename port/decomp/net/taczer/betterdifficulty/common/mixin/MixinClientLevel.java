package net.taczer.betterdifficulty.common.mixin;

import net.minecraft.class_243;
import net.minecraft.class_638;
import net.taczer.betterdifficulty.common.bloodmoon.BloodMoonClientState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_638.class})
public abstract class MixinClientLevel {
   @Inject(
      method = {"method_23777(Lnet/minecraft/class_243;F)Lnet/minecraft/class_243;"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void betterdifficulty$bloodMoonSky(class_243 cameraPos, float partialTick, CallbackInfoReturnable<class_243> cir) {
      float addRed = BloodMoonClientState.getSkyRedAdd();
      if (!(addRed <= 0.0F)) {
         class_243 base = (class_243)cir.getReturnValue();
         cir.setReturnValue(new class_243(Math.min(1.0, base.field_1352 + addRed), base.field_1351, base.field_1350));
      }
   }
}
