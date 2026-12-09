package net.taczer.betterdifficulty.common.mixin;

import net.minecraft.util.Mth;
import net.minecraft.client.renderer.LightTexture;
import net.taczer.betterdifficulty.common.bloodmoon.BloodMoonClientState;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({LightTexture.class})
public abstract class MixinLightTexture {
   @ModifyVariable(
      method = {"updateLightTexture(F)V"},
      at = @At("STORE"),
      ordinal = 0
   )
   private Vector3f betterdifficulty$bloodMoonLight(Vector3f light) {
      float pulse = BloodMoonClientState.getColorRatio();
      if (pulse <= 0.0F) {
         return light;
      } else {
         float legacyLightSub = pulse * 150.0F;
         float greenMultiplier = Mth.clamp(1.0F - legacyLightSub * (pulse * 0.5F + 1.0F) / 255.0F, 0.0F, 1.0F);
         float blueMultiplier = Mth.clamp(1.0F - legacyLightSub * 2.3F / 255.0F, 0.0F, 1.0F);
         return new Vector3f(light.x, light.y * greenMultiplier, light.z * blueMultiplier);
      }
   }
}
