package net.taczer.betterdifficulty.fabric;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Locale;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.class_2168;
import net.minecraft.class_2170;
import net.minecraft.class_2172;
import net.minecraft.class_2561;
import net.minecraft.server.MinecraftServer;
import net.taczer.betterdifficulty.common.api.GameStage;
import net.taczer.betterdifficulty.common.bloodmoon.BloodMoonAnnounce;

public final class FabricDifficultyCommands {
   private static final SimpleCommandExceptionType INVALID_STAGE = new SimpleCommandExceptionType(
      class_2561.method_43470("Invalid stage. Use: normal, expert, master.")
   );

   public static void register() {
      CommandRegistrationCallback.EVENT
         .register(
            (CommandRegistrationCallback)(dispatcher, registryAccess, environment) -> dispatcher.register(
               (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247(
                                 "betterdifficulty"
                              )
                              .requires(source -> source.method_9259(2)))
                           .then(
                              ((LiteralArgumentBuilder)class_2170.method_9247("stage")
                                    .then(class_2170.method_9247("get").executes(context -> getStage((class_2168)context.getSource()))))
                                 .then(
                                    class_2170.method_9247("set")
                                       .then(
                                          class_2170.method_9244("value", StringArgumentType.word())
                                             .suggests((context, builder) -> class_2172.method_9253(new String[]{"normal", "expert", "master"}, builder))
                                             .executes(context -> setStage((class_2168)context.getSource(), StringArgumentType.getString(context, "value")))
                                       )
                                 )
                           ))
                        .then(
                           ((LiteralArgumentBuilder)class_2170.method_9247("bloodmoon")
                                 .then(class_2170.method_9247("force").executes(context -> forceBloodMoon((class_2168)context.getSource()))))
                              .then(class_2170.method_9247("stop").executes(context -> stopBloodMoon((class_2168)context.getSource())))
                        ))
                     .then(
                        class_2170.method_9247("config")
                           .then(class_2170.method_9247("reload").executes(context -> reloadDifficultyConfig((class_2168)context.getSource())))
                     ))
                  .then(
                     class_2170.method_9247("treasurebag")
                        .then(class_2170.method_9247("reload").executes(context -> reloadTreasureBags((class_2168)context.getSource())))
                  )
            )
         );
   }

   private static int getStage(class_2168 source) {
      GameStage stage = FabricDifficultyRuntime.STAGE_SERVICE.getGlobalStage();
      source.method_9226(() -> class_2561.method_43470("Current global stage: " + stage.name().toLowerCase(Locale.ROOT)), false);
      return 1;
   }

   private static int setStage(class_2168 source, String rawStage) throws CommandSyntaxException {
      GameStage stage = parseStage(rawStage);
      FabricDifficultyRuntime.STAGE_SERVICE.setGlobalStage(stage);
      source.method_9226(() -> class_2561.method_43470("Global stage updated to: " + stage.name().toLowerCase(Locale.ROOT)), true);
      return 1;
   }

   private static int forceBloodMoon(class_2168 source) {
      if (!FabricDifficultyRuntime.CONFIG.bloodMoon.enabled) {
         source.method_9213(class_2561.method_43470("Blood Moon is disabled in config (blood_moon.enabled = false). Enable it first."));
         return 0;
      } else {
         FabricDifficultyRuntime.WORLD_STATE.bloodMoonScheduledForNextNight(true);
         FabricDifficultyRuntime.PLATFORM_HOOKS.markWorldStateDirty();
         source.method_9226(BloodMoonAnnounce::forced, true);
         return 1;
      }
   }

   private static int stopBloodMoon(class_2168 source) {
      FabricDifficultyRuntime.WORLD_STATE.bloodMoonActive(false);
      FabricDifficultyRuntime.PLATFORM_HOOKS.markWorldStateDirty();
      MinecraftServer server = source.method_9211();
      FabricNetworking.broadcastBloodMoonState(server);
      source.method_9226(BloodMoonAnnounce::stopped, true);
      return 1;
   }

   private static int reloadTreasureBags(class_2168 source) {
      FabricDifficultyRuntime.ReloadResult result = FabricDifficultyRuntime.reloadTreasureBagConfigs();
      source.method_9226(
         () -> class_2561.method_43470(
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

   private static int reloadDifficultyConfig(class_2168 source) {
      FabricDifficultyRuntime.ConfigReloadResult result = FabricDifficultyRuntime.reloadDifficultyConfig();
      source.method_9226(
         () -> class_2561.method_43470(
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

   private static GameStage parseStage(String rawStage) throws CommandSyntaxException {
      String var1 = rawStage.toLowerCase(Locale.ROOT);

      return switch (var1) {
         case "normal" -> GameStage.NORMAL;
         case "expert" -> GameStage.EXPERT;
         case "master" -> GameStage.MASTER;
         default -> throw INVALID_STAGE.create();
      };
   }

   private FabricDifficultyCommands() {
   }
}
