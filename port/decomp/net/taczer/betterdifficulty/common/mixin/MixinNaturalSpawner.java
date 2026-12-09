package net.taczer.betterdifficulty.common.mixin;

import net.minecraft.class_1308;
import net.minecraft.class_1948;
import net.minecraft.class_3218;
import net.taczer.betterdifficulty.common.spawn.SpawnBlocker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_1948.class})
public abstract class MixinNaturalSpawner {
   @Inject(
      method = {"method_24932(Lnet/minecraft/class_3218;Lnet/minecraft/class_1308;D)Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void betterdifficulty$spawnBlocker(class_3218 level, class_1308 mob, double distanceToPlayer, CallbackInfoReturnable<Boolean> callback) {
      if (SpawnBlocker.blocksNaturalSpawn(level, mob)) {
         callback.setReturnValue(false);
      }
   }
}
