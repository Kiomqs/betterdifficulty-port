package net.taczer.betterdifficulty.test;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.taczer.betterdifficulty.common.api.TreasureBagType;
import net.taczer.betterdifficulty.common.bloodmoon.BloodMoonClientState;
import net.taczer.betterdifficulty.common.bloodmoon.BloodMoonSpecialSpawns;
import net.taczer.betterdifficulty.common.config.DifficultyConfig;
import net.taczer.betterdifficulty.fabric.FabricDifficultyRuntime;
import net.taczer.betterdifficulty.fabric.FabricTreasureBagLoots;

public final class SmokeTest implements FabricClientGameTest {
   @Override
   public void runTest(ClientGameTestContext context) {
      try (TestSingleplayerContext world = context.worldBuilder().create()) {
         world.getConnection().waitForChunksRender();
         var server = world.getServer();
         server.runCommand("difficulty hard");
         server.runCommand("gamemode creative @a");
         server.runCommand("time set 6000");
         server.runCommand("tp @a ~ 120 ~ -90 -25");
         context.waitTicks(40);
         context.takeScreenshot("1-day-before");

         server.runCommand("betterdifficulty stage set master");
         server.runCommand("betterdifficulty stage get");

         // Mobs spawned at master stage go through every spawn hook (elites, jockeys, fireworks...)
         for (String mob : new String[]{"zombie", "spider", "creeper", "evoker", "pillager", "rabbit", "drowned"}) {
            for (int i = 0; i < 6; i++) {
               server.runCommand("execute at @p run summon minecraft:" + mob + " ~" + (i + 3) + " ~-50 ~");
            }
         }
         server.runCommand("execute at @p run summon minecraft:tnt ~20 ~-40 ~20");
         context.waitTicks(120);
         server.runCommand("kill @e[type=!player]");
         context.waitTicks(40);

         server.runOnServer(minecraft -> {
            ServerPlayer player = minecraft.getPlayerList().getPlayers().get(0);
            ServerLevel level = player.level();
            for (TreasureBagType type : TreasureBagType.values()) {
               // Default entries have drop chances, so a single opening may legitimately be empty
               boolean gotLoot = false;
               for (int i = 0; i < 40; i++) {
                  gotLoot |= !FabricTreasureBagLoots.generate(player, type).isEmpty();
               }
               check(gotLoot, "treasure bag never gives loot: " + type);
            }

            // Default Blood Moon special spawns must really equip the mobs
            DifficultyConfig.BloodMoon config = FabricDifficultyRuntime.CONFIG.bloodMoon;
            boolean surfaceOnly = config.surfaceSpawnOnly;
            config.surfaceSpawnOnly = false;
            config.specialSpawns.forEach(rule -> rule.chance = 1.0F);
            Zombie zombie = EntityTypes.ZOMBIE.create(level, EntitySpawnReason.EVENT);
            zombie.snapTo(player.position());
            BloodMoonSpecialSpawns.tryApply(level, zombie, config, true, message -> { throw new AssertionError(message); });
            ItemStack helmet = zombie.getItemBySlot(EquipmentSlot.HEAD);
            check(helmet.is(Items.DIAMOND_HELMET), "zombie helmet: " + helmet);
            check(!helmet.getEnchantments().isEmpty(), "zombie helmet has no enchantment");
            Skeleton skeleton = EntityTypes.SKELETON.create(level, EntitySpawnReason.EVENT);
            skeleton.snapTo(player.position());
            BloodMoonSpecialSpawns.tryApply(level, skeleton, config, true, message -> { throw new AssertionError(message); });
            ItemStack bow = skeleton.getMainHandItem();
            check(bow.is(Items.BOW) && !bow.getOrDefault(DataComponents.ENCHANTMENTS, null).isEmpty(), "skeleton bow: " + bow);
            config.surfaceSpawnOnly = surfaceOnly;

            // Using a bag consumes it
            ItemStack bag = new ItemStack(net.taczer.betterdifficulty.fabric.BetterDifficultyFabricEntrypoint.TREASURE_BAGS.get(TreasureBagType.WITHER), 2);
            player.getInventory().setSelectedSlot(0);
            player.getInventory().setItem(0, bag);
            bag.use(level, player, net.minecraft.world.InteractionHand.MAIN_HAND);
            check(player.getInventory().getItem(0).getCount() == 1, "bag was not consumed");
         });
         int slot = 1;
         for (String bag : new String[]{"angler", "elder_guardian", "ender_dragon", "pillager", "warden", "wither", "elder"}) {
            server.runCommand("item replace entity @a hotbar." + slot++ + " with betterdifficulty:" + bag + "_treasure_bag");
         }

         server.runCommand("betterdifficulty bloodmoon force");
         server.runCommand("gamerule advance_time true"); // the test world freezes time
         server.runCommand("time set 11990");
         context.waitTicks(60);
         server.runCommand("time set 18000");
         context.waitTicks(100);
         check(FabricDifficultyRuntime.WORLD_STATE.bloodMoonActive(), "blood moon did not start");
         context.runOnClient(client -> check(BloodMoonClientState.getColorRatio() > 0.0F, "client got no blood moon tint"));
         server.runCommand("kill @e[type=!player]");
         server.runCommand("tp @a ~ ~ ~ -90 -60");
         context.waitTicks(20);
         context.takeScreenshot("2-blood-moon");

         server.runCommand("betterdifficulty config reload");
         server.runCommand("betterdifficulty treasurebag reload");
         server.runCommand("betterdifficulty bloodmoon stop");
         context.waitTicks(40);
         context.takeScreenshot("3-night-after");
      }
   }

   private static void check(boolean condition, String message) {
      if (!condition) {
         throw new AssertionError(message);
      }
   }
}
