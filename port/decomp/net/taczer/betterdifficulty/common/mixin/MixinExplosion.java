package net.taczer.betterdifficulty.common.mixin;

import net.minecraft.class_1927;
import net.minecraft.class_1937;
import net.minecraft.class_1927.class_4179;
import net.taczer.betterdifficulty.common.feature.DeadlierExplosions;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_1927.class})
public abstract class MixinExplosion {
   @Shadow
   @Final
   @Mutable
   private float field_9190;
   @Shadow
   @Final
   @Mutable
   private boolean field_9186;
   @Shadow
   @Final
   private class_4179 field_9184;
   @Shadow
   @Final
   private class_1937 field_9187;
   @Shadow
   @Final
   private double field_9195;
   @Shadow
   @Final
   private double field_9192;
   @Shadow
   @Final
   private double field_9189;

   @Inject(
      method = {"method_8348()V"},
      at = {@At("HEAD")}
   )
   private void betterdifficulty$deadlierExplosions(CallbackInfo callback) {
      if (this.field_9184 != class_4179.field_47331) {
         DeadlierExplosions.Result result = DeadlierExplosions.apply(
            this.field_9187, this.field_9195, this.field_9192, this.field_9189, this.field_9190, this.field_9186
         );
         if (result != null) {
            this.field_9190 = result.radius();
            this.field_9186 = result.fire();
         }
      }
   }
}
