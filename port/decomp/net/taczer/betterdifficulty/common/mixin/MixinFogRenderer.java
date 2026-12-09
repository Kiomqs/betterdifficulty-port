package net.taczer.betterdifficulty.common.mixin;

import net.minecraft.class_4184;
import net.minecraft.class_638;
import net.minecraft.class_758;
import net.taczer.betterdifficulty.common.bloodmoon.BloodMoonClientState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_758.class})
public abstract class MixinFogRenderer {
   @Shadow
   private static float field_4034;
   @Shadow
   private static float field_4033;
   @Shadow
   private static float field_4032;

   @Inject(
      method = {"method_3210(Lnet/minecraft/class_4184;FLnet/minecraft/class_638;IF)V"},
      at = {@At("TAIL")}
   )
   private static void betterdifficulty$bloodMoonFog(class_4184 camera, float partialTick, class_638 level, int i, float f, CallbackInfo ci) {
      float remove = BloodMoonClientState.getFogRemove();
      if (!(remove <= 0.0F)) {
         field_4034 = Math.max(0.0F, field_4034 - remove);
         field_4033 = Math.max(0.0F, field_4033 - remove);
         field_4032 = Math.max(0.0F, field_4032 - remove);
      }
   }
}
