package net.taczer.betterdifficulty.common.mixin;

import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.taczer.betterdifficulty.common.bloodmoon.BloodMoonClientState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public abstract class MixinFogRenderer {
   @Inject(method = "setupFog", at = @At("RETURN"))
   private void betterdifficulty$bloodMoonFog(CallbackInfoReturnable<FogData> cir) {
      float remove = BloodMoonClientState.getFogRemove();
      FogData fog = cir.getReturnValue();
      if (remove > 0.0F && fog.color != null) {
         fog.color.set(
            Math.max(0.0F, fog.color.x - remove),
            Math.max(0.0F, fog.color.y - remove),
            Math.max(0.0F, fog.color.z - remove),
            fog.color.w
         );
      }
   }
}
