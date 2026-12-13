package com.crispytwig.naturalist.test;

import com.crispytwig.naturalist.common.inventory.ElephantInventoryMenu;
import com.crispytwig.naturalist.common.registry.NaturalistRegistry;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;

public final class SmokeTest implements FabricClientGameTest {
   @Override
   public void runTest(ClientGameTestContext context) {
      try (TestSingleplayerContext world = context.worldBuilder().create()) {
         world.getConnection().waitForChunksRender();
         var server = world.getServer();
         server.runCommand("gamemode creative @a");
         server.runCommand("time set 6000");
         server.runCommand("tp @a ~ 120 ~ -90 -25");
         context.waitTicks(40);

         List<String> ids = new ArrayList<>();
         for (var key : BuiltInRegistries.ENTITY_TYPE.keySet()) {
            if (key.getNamespace().equals("naturalist")) {
               ids.add(key.getPath());
            }
         }
         check(ids.size() > 40, "expected many naturalist entities, found " + ids.size());
         int i = 0;
         for (String id : ids) {
            server.runCommand("execute at @p positioned ~" + (3 + (i % 8) * 2) + " ~ ~" + ((i / 8) * 3 - 6) + " positioned over world_surface run summon naturalist:" + id);
            i++;
         }
         context.waitTicks(10);

         List<String> missing = new ArrayList<>();
         server.runOnServer(minecraft -> {
            ServerLevel level = minecraft.overworld();
            for (String id : ids) {
               EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(com.crispytwig.naturalist.Naturalist.location(id));
               boolean found = false;
               for (Entity e : level.getAllEntities()) {
                  if (e.getType() == type) {
                     found = true;
                     break;
                  }
               }
               if (!found) {
                  missing.add(id);
               }
            }
         });
         System.out.println("NATURALIST: spawned " + (ids.size() - missing.size()) + "/" + ids.size() + " entity types; missing=" + missing);
         check(missing.size() <= 6, "too many naturalist entities missing after spawn: " + missing);

         context.waitTicks(80); // let the AI run a while
         server.runCommand("tp @a ~ -20 ~ -90 20");
         context.waitTicks(20);
         context.takeScreenshot("1-wildlife");

         // Dispenser behaviours resolved from data packs
         server.runOnServer(minecraft -> {
            for (var item : List.of(NaturalistRegistry.SNAIL.get(), NaturalistRegistry.CRAB.get(), NaturalistRegistry.BUTTERFLY.get(),
                  NaturalistRegistry.DUCK_EGG.get(), NaturalistRegistry.BASS_BUCKET.get(), NaturalistRegistry.ALLIGATOR_SPAWN_EGG.get())) {
               check(new ItemStack(item).get(DataComponents.DISPENSE_BEHAVIOR) != null, "no dispense behaviour on " + item);
            }
         });

         // Custom GUI: open the elephant inventory
         server.runOnServer(minecraft -> {
            ServerPlayer player = minecraft.getPlayerList().getPlayers().get(0);
            player.openMenu(new SimpleMenuProvider((id, inv, p) -> new ElephantInventoryMenu(id, inv, new SimpleContainer(30), null), Component.literal("Elephant")));
         });
         context.waitTicks(20);
         context.takeScreenshot("2-elephant-gui");
      }
   }

   private static void check(boolean condition, String message) {
      if (!condition) {
         throw new AssertionError(message);
      }
   }
}
