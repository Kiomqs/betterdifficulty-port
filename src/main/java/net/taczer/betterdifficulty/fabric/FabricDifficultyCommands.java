package net.taczer.betterdifficulty.fabric;

import net.minecraft.server.permissions.Permissions;
import net.minecraft.server.permissions.PermissionCheck;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.Locale;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.taczer.betterdifficulty.common.api.GameStage;
import net.taczer.betterdifficulty.common.bloodmoon.BloodMoonAnnounce;

public final class FabricDifficultyCommands {
   public static void register() {
      CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
         LiteralArgumentBuilder<CommandSourceStack> set = Commands.literal("set");
         for (String value : new String[]{"normal", "expert", "master"}) {
            set.then(Commands.literal(value).executes(context -> setStage(context.getSource(), value)));
         }

         dispatcher.register(
            Commands.literal("betterdifficulty")
               .requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER)))
               .then(Commands.literal("stage")
                  .then(Commands.literal("get").executes(context -> getStage(context.getSource())))
                  .then(set))
               .then(Commands.literal("bloodmoon")
                  .then(Commands.literal("force").executes(context -> forceBloodMoon(context.getSource())))
                  .then(Commands.literal("stop").executes(context -> stopBloodMoon(context.getSource()))))
               .then(Commands.literal("config")
                  .then(Commands.literal("reload").executes(context -> reloadDifficultyConfig(context.getSource()))))
               .then(Commands.literal("treasurebag")
                  .then(Commands.literal("reload").executes(context -> reloadTreasureBags(context.getSource()))))
         );
      });
   }

   private static int getStage(CommandSourceStack source) {
      GameStage stage = FabricDifficultyRuntime.STAGE_SERVICE.getGlobalStage();
      source.sendSuccess(() -> Component.literal("Current global stage: " + stage.name().toLowerCase(Locale.ROOT)), false);
      return 1;
   }

   private static int setStage(CommandSourceStack source, String rawStage) {
      GameStage stage = GameStage.valueOf(rawStage.toUpperCase(Locale.ROOT));
      FabricDifficultyRuntime.STAGE_SERVICE.setGlobalStage(stage);
      source.sendSuccess(() -> Component.literal("Global stage updated to: " + stage.name().toLowerCase(Locale.ROOT)), true);
      return 1;
   }

   private static int forceBloodMoon(CommandSourceStack source) {
      if (!FabricDifficultyRuntime.CONFIG.bloodMoon.enabled) {
         source.sendFailure(Component.literal("Blood Moon is disabled in config (blood_moon.enabled = false). Enable it first."));
         return 0;
      } else {
         FabricDifficultyRuntime.WORLD_STATE.bloodMoonScheduledForNextNight(true);
         FabricDifficultyRuntime.PLATFORM_HOOKS.markWorldStateDirty();
         source.sendSuccess(BloodMoonAnnounce::forced, true);
         return 1;
      }
   }

   private static int stopBloodMoon(CommandSourceStack source) {
      FabricDifficultyRuntime.WORLD_STATE.bloodMoonActive(false);
      FabricDifficultyRuntime.PLATFORM_HOOKS.markWorldStateDirty();
      MinecraftServer server = source.getServer();
      FabricNetworking.broadcastBloodMoonState(server);
      source.sendSuccess(BloodMoonAnnounce::stopped, true);
      return 1;
   }

   private static int reloadTreasureBags(CommandSourceStack source) {
      FabricDifficultyRuntime.ReloadResult result = FabricDifficultyRuntime.reloadTreasureBagConfigs();
      source.sendSuccess(
         () -> Component.literal(
            "Treasure bag config reloaded. active="
               + result.activeBagFiles()
               + ", loaded="
               + result.loadedFiles()
               + ", created="
               + result.createdFiles()
               + ", warnings="
               + result.warningCount()
               + ", dir="
               + result.rootDirectory()
         ),
         true
      );
      return 1;
   }

   private static int reloadDifficultyConfig(CommandSourceStack source) {
      FabricDifficultyRuntime.ConfigReloadResult result = FabricDifficultyRuntime.reloadDifficultyConfig();
      source.sendSuccess(
         () -> Component.literal(
            "Difficulty config reloaded. created="
               + result.created()
               + ", warnings="
               + result.warningCount()
               + ", bloodmoon_stopped="
               + result.bloodMoonStopped()
               + ", file="
               + result.filePath()
         ),
         true
      );
      return 1;
   }

   private FabricDifficultyCommands() {
   }
}
