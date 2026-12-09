package net.taczer.betterdifficulty.common.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.taczer.betterdifficulty.common.bloodmoon.BloodMoonClientState;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
public abstract class MixinSkyRenderer {
   @Inject(method = "extractRenderState", at = @At("TAIL"))
   private void betterdifficulty$bloodMoonSky(ClientLevel level, float partialTick, Camera camera, SkyRenderState state, CallbackInfo ci) {
      float addRed = BloodMoonClientState.getSkyRedAdd();
      if (addRed > 0.0F && state.skyColor != null) {
         state.skyColor = new Vector3f(Math.min(1.0F, state.skyColor.x() + addRed), state.skyColor.y(), state.skyColor.z());
      }
   }

   @ModifyArg(
      method = "renderMoon",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/DynamicGpuData;writeTransform(Lorg/joml/Matrix4f;Lorg/joml/Vector4f;)Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;"
      ),
      index = 1
   )
   private Vector4f betterdifficulty$moonTint(Vector4f color) {
      return BloodMoonClientState.isVisualActive() ? new Vector4f(0.8F, 0.0F, 0.0F, color.w()) : color;
   }
}
