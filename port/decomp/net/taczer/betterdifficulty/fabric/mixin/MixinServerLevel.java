package net.taczer.betterdifficulty.fabric.mixin;

import net.minecraft.class_1297;
import net.minecraft.class_3218;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_3218.class})
public abstract class MixinServerLevel {
   @Inject(
      method = {"method_8649(Lnet/minecraft/class_1297;)Z"},
      at = {@At("HEAD")}
   )
   private void betterdifficulty$markFresh(class_1297 entity, CallbackInfoReturnable<Boolean> callback) {
      entity.method_5780("bd_fresh");
   }
}
