package net.taczer.betterdifficulty.common.spawn;

import net.minecraft.class_1299;
import net.minecraft.class_1304;
import net.minecraft.class_1642;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_3218;
import net.minecraft.class_3222;

public final class PlayerZombie {
   private PlayerZombie() {
   }

   public static void spawn(class_3222 deadPlayer) {
      class_3218 level = deadPlayer.method_51469();
      class_1642 zombie = (class_1642)class_1299.field_6051.method_5883(level);
      if (zombie != null) {
         zombie.method_5808(deadPlayer.method_23317(), deadPlayer.method_23318(), deadPlayer.method_23321(), deadPlayer.method_36454(), 0.0F);
         zombie.method_5665(class_2561.method_43470(deadPlayer.method_5477().getString() + "'s Revenge"));
         zombie.method_5880(true);
         zombie.method_5952(true);
         zombie.method_5971();

         for (class_1304 slot : class_1304.values()) {
            class_1799 stack = deadPlayer.method_6118(slot);
            if (!stack.method_7960()) {
               zombie.method_5673(slot, stack.method_7972());
               zombie.method_5946(slot, 0.0F);
            }
         }

         level.method_8649(zombie);
      }
   }
}
