package net.taczer.betterdifficulty.common.spawn;

import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class PlayerZombie {
   private PlayerZombie() {
   }

   public static void spawn(ServerPlayer deadPlayer) {
      ServerLevel level = deadPlayer.level();
      Zombie zombie = (Zombie)EntityTypes.ZOMBIE.create(level, EntitySpawnReason.EVENT);
      if (zombie != null) {
         zombie.snapTo(deadPlayer.getX(), deadPlayer.getY(), deadPlayer.getZ(), deadPlayer.getYRot(), 0.0F);
         zombie.setCustomName(Component.literal(deadPlayer.getName().getString() + "'s Revenge"));
         zombie.setCustomNameVisible(true);
         zombie.setCanPickUpLoot(true);
         zombie.setPersistenceRequired();

         for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = deadPlayer.getItemBySlot(slot);
            if (!stack.isEmpty()) {
               zombie.setItemSlot(slot, stack.copy());
               zombie.setDropChance(slot, 0.0F);
            }
         }

         level.addFreshEntity(zombie);
      }
   }
}
