package net.taczer.betterdifficulty.common.mixin;

import net.minecraft.class_3532;
import net.minecraft.class_765;
import net.taczer.betterdifficulty.common.bloodmoon.BloodMoonClientState;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({class_765.class})
public abstract class MixinLightTexture {
   @ModifyVariable(
      method = {"method_3313(F)V"},
      at = @At("STORE"),
      ordinal = 0
   )
   private Vector3f betterdifficulty$bloodMoonLight(Vector3f light) {
      float pulse = BloodMoonClientState.getColorRatio();
      if (pulse <= 0.0F) {
         return light;
      } else {
         float legacyLightSub = pulse * 150.0F;
         float greenMultiplier = class_3532.method_15363(1.0F - legacyLightSub * (pulse * 0.5F + 1.0F) / 255.0F, 0.0F, 1.0F);
         float blueMultiplier = class_3532.method_15363(1.0F - legacyLightSub * 2.3F / 255.0F, 0.0F, 1.0F);
         return new Vector3f(light.x, light.y * greenMultiplier, light.z * blueMultiplier);
      }
   }
}
