package net.taczer.betterdifficulty.common.bloodmoon;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

/**
 * Merges a config nbt_tag into entity data. Configs written for 1.21.1 use ArmorItems/HandItems and
 * *DropChances, which the game now stores as "equipment" and "drop_chances".
 */
final class LegacyEntityNbt {
   private static final String[] ARMOR_SLOTS = {"feet", "legs", "chest", "head"};
   private static final String[] HAND_SLOTS = {"mainhand", "offhand"};

   private LegacyEntityNbt() {
   }

   static void merge(CompoundTag target, CompoundTag additions) {
      for (String key : additions.keySet()) {
         switch (key) {
            case "ArmorItems" -> items(target, additions.getListOrEmpty(key), ARMOR_SLOTS);
            case "HandItems" -> items(target, additions.getListOrEmpty(key), HAND_SLOTS);
            case "ArmorDropChances" -> chances(target, additions.getListOrEmpty(key), ARMOR_SLOTS);
            case "HandDropChances" -> chances(target, additions.getListOrEmpty(key), HAND_SLOTS);
            case "equipment", "drop_chances" -> {
               CompoundTag combined = target.getCompoundOrEmpty(key).copy();
               combined.merge(additions.getCompoundOrEmpty(key));
               target.put(key, combined);
            }
            default -> target.put(key, additions.get(key).copy());
         }
      }
   }

   private static void items(CompoundTag target, ListTag list, String[] slots) {
      CompoundTag equipment = target.getCompoundOrEmpty("equipment").copy();
      for (int i = 0; i < Math.min(list.size(), slots.length); i++) {
         CompoundTag item = list.getCompoundOrEmpty(i).copy();
         if (!item.isEmpty()) {
            unwrapEnchantmentLevels(item);
            equipment.put(slots[i], item);
         }
      }

      target.put("equipment", equipment);
   }

   private static void unwrapEnchantmentLevels(CompoundTag item) {
      CompoundTag components = item.getCompoundOrEmpty("components");
      CompoundTag enchantments = components.getCompoundOrEmpty("minecraft:enchantments");
      if (enchantments.contains("levels")) {
         components.put("minecraft:enchantments", enchantments.getCompoundOrEmpty("levels"));
      }
   }

   private static void chances(CompoundTag target, ListTag list, String[] slots) {
      CompoundTag dropChances = target.getCompoundOrEmpty("drop_chances").copy();
      for (int i = 0; i < Math.min(list.size(), slots.length); i++) {
         dropChances.putFloat(slots[i], list.getFloatOr(i, 0.085F));
      }

      target.put("drop_chances", dropChances);
   }
}
