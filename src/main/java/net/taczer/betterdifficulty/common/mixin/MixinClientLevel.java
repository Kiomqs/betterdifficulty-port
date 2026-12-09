package net.taczer.betterdifficulty.common.mixin;

import net.minecraft.world.phys.Vec3;
import net.minecraft.client.multiplayer.ClientLevel;
import net.taczer.betterdifficulty.common.bloodmoon.BloodMoonClientState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ClientLevel.class})
public abstract class MixinClientLevel {
   @Inject(
      method = {"getSkyColor(Lnet/minecraft/world/phys/Vec3;F)Lnet/minecraft/world/phys/Vec3;"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void betterdifficulty$bloodMoonSky(Vec3 cameraPos, float partialTick, CallbackInfoReturnable<Vec3> cir) {
      float addRed = BloodMoonClientState.getSkyRedAdd();
      if (!(addRed <= 0.0F)) {
         Vec3 base = (Vec3)cir.getReturnValue();
         cir.setReturnValue(new Vec3(Math.min(1.0, base.x + addRed), base.y, base.z));
      }
   }
}
