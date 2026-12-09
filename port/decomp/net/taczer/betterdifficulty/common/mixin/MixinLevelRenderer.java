package net.taczer.betterdifficulty.common.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.class_761;
import net.taczer.betterdifficulty.common.bloodmoon.BloodMoonClientState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_761.class})
public abstract class MixinLevelRenderer {
   @Inject(
      method = {"method_3257(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;FLnet/minecraft/class_4184;ZLjava/lang/Runnable;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/systems/RenderSystem;setShaderTexture(ILnet/minecraft/class_2960;)V",
         ordinal = 1
      )},
      require = 0
   )
   private void betterdifficulty$moonTint(CallbackInfo ci) {
      if (BloodMoonClientState.isVisualActive()) {
         float alpha = RenderSystem.getShaderColor()[3];
         RenderSystem.setShaderColor(0.8F, 0.0F, 0.0F, alpha);
      }
   }
}
