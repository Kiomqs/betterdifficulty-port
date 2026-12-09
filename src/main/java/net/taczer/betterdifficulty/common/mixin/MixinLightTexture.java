package net.taczer.betterdifficulty.common.mixin;

import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import net.minecraft.util.Mth;
import net.taczer.betterdifficulty.common.bloodmoon.BloodMoonClientState;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightmapRenderStateExtractor.class)
public abstract class MixinLightTexture {
   @Inject(method = "extract", at = @At("TAIL"))
   private void betterdifficulty$bloodMoonLight(LightmapRenderState state, float partialTick, CallbackInfo ci) {
      float pulse = BloodMoonClientState.getColorRatio();
      if (pulse > 0.0F && state.needsUpdate && state.skyLightColor != null) {
         float lightSub = pulse * 150.0F;
         float green = Mth.clamp(1.0F - lightSub * (pulse * 0.5F + 1.0F) / 255.0F, 0.0F, 1.0F);
         float blue = Mth.clamp(1.0F - lightSub * 2.3F / 255.0F, 0.0F, 1.0F);
         state.skyLightColor = new Vector3f(state.skyLightColor.x(), state.skyLightColor.y() * green, state.skyLightColor.z() * blue);
      }
   }
}
