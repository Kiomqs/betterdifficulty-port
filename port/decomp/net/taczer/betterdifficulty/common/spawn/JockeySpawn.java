package net.taczer.betterdifficulty.common.spawn;

import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1428;
import net.minecraft.class_1588;
import net.minecraft.class_1613;
import net.minecraft.class_3218;
import net.minecraft.class_3730;
import net.taczer.betterdifficulty.common.api.GameStage;

public final class JockeySpawn {
   static final float CHANCE = 0.125F;

   private JockeySpawn() {
   }

   public static void tryApply(class_3218 level, class_1588 monster, GameStage stage) {
      if (monster.method_5864() == class_1299.field_6079
         && !monster.method_5782()
         && stage.atLeast(GameStage.EXPERT)
         && !(level.field_9229.method_43057() >= 0.125F)) {
         class_1613 skeleton = (class_1613)class_1299.field_6137.method_5883(level);
         if (skeleton != null) {
            skeleton.method_5808(monster.method_23317(), monster.method_23318(), monster.method_23321(), monster.method_36454(), 0.0F);
            skeleton.method_5943(level, level.method_8404(monster.method_24515()), class_3730.field_16460, null);
            skeleton.method_5873(monster, true);
            level.method_8649(skeleton);
         }
      }
   }

   public static void fixLegacyChickenJockey(class_1297 entity) {
      if (entity instanceof class_1428 chicken && chicken.method_31483() instanceof class_1588) {
         chicken.method_6473(true);
      }

      if (entity instanceof class_1588 && entity.method_5854() instanceof class_1428 chicken) {
         chicken.method_6473(true);
      }
   }
}
