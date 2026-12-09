package net.taczer.betterdifficulty.fabric.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ServerLevel.class})
public abstract class MixinServerLevel {
   @Inject(
      method = {"addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"},
      at = {@At("HEAD")}
   )
   private void betterdifficulty$markFresh(Entity entity, CallbackInfoReturnable<Boolean> callback) {
      entity.addTag("bd_fresh");
   }
}
