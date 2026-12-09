package net.taczer.betterdifficulty.fabric;

import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents.AfterPlayerChange;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SyncDataPackContents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.Join;
import net.minecraft.class_1269;
import net.minecraft.class_1282;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1304;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1322;
import net.minecraft.class_1324;
import net.minecraft.class_1463;
import net.minecraft.class_1538;
import net.minecraft.class_1548;
import net.minecraft.class_1551;
import net.minecraft.class_1564;
import net.minecraft.class_1588;
import net.minecraft.class_1604;
import net.minecraft.class_1657;
import net.minecraft.class_1671;
import net.minecraft.class_173;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_181;
import net.minecraft.class_1935;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3468;
import net.minecraft.class_3763;
import net.minecraft.class_3765;
import net.minecraft.class_5134;
import net.minecraft.class_52;
import net.minecraft.class_8103;
import net.minecraft.class_8567;
import net.minecraft.class_9283;
import net.minecraft.class_9284;
import net.minecraft.class_9334;
import net.minecraft.class_1322.class_1323;
import net.minecraft.class_1463.class_7990;
import net.minecraft.class_1657.class_1658;
import net.minecraft.class_8567.class_8568;
import net.minecraft.server.MinecraftServer;
import net.taczer.betterdifficulty.common.api.GameStage;
import net.taczer.betterdifficulty.common.api.TreasureBagType;
import net.taczer.betterdifficulty.common.bloodmoon.BloodMoonAnnounce;
import net.taczer.betterdifficulty.common.bloodmoon.BloodMoonSchedule;
import net.taczer.betterdifficulty.common.bloodmoon.BloodMoonSleep;
import net.taczer.betterdifficulty.common.bloodmoon.BloodMoonSpawner;
import net.taczer.betterdifficulty.common.bloodmoon.BloodMoonSpecialSpawns;
import net.taczer.betterdifficulty.common.feature.EndermanTeleport;
import net.taczer.betterdifficulty.common.spawn.CursedArmor;
import net.taczer.betterdifficulty.common.spawn.EliteMobs;
import net.taczer.betterdifficulty.common.spawn.JockeySpawn;
import net.taczer.betterdifficulty.common.spawn.PlayerZombie;
import net.taczer.betterdifficulty.common.spawn.SpawnHelpers;

public final class FabricGameplayEvents {
   private static final long HEAVY_SCAN_INTERVAL_TICKS = 5L;
   private static final long RAID_REWARD_RETENTION_TICKS = 6000L;
   private static final long LIGHTNING_SOUND_COOLDOWN_TICKS = 200L;
   private static final float MOD_LIGHTNING_MAX_SOUND_DISTANCE_BLOCKS = 200.0F;
   private static final float MOD_LIGHTNING_SOUND_VOLUME = 12.5F;
   private static final class_2960 SPAWN_HEALTH_BOOST = BetterDifficultyFabricEntrypoint.id("spawn_health_boost");
   private static final class_2960 SPAWN_DAMAGE_BOOST = BetterDifficultyFabricEntrypoint.id("spawn_damage_boost");
   private static final class_2960 SPAWN_SPEED_BOOST = BetterDifficultyFabricEntrypoint.id("spawn_speed_boost");
   private static final String TAG_GROUP_SPAWNED = "bd_group_spawned";
   private static final String TAG_RATE_SPAWNED = "bd_rate_spawned";
   private static final String TAG_SPAWN_PROCESSED = "bd_spawn_processed";
   public static final String TAG_FRESH = "bd_fresh";
   private static final Map<class_1299<?>, TreasureBagType> BOSS_REWARDS = Map.of(
      class_1299.field_6086,
      TreasureBagType.ELDER_GUARDIAN,
      class_1299.field_6116,
      TreasureBagType.ENDER_DRAGON,
      class_1299.field_38095,
      TreasureBagType.WARDEN,
      class_1299.field_6119,
      TreasureBagType.WITHER
   );
   private static long lastAudibleLightningTick = Long.MIN_VALUE;

   public static void register() {
      ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS
         .register(
            (SyncDataPackContents)(player, joined) -> {
               if (joined) {
                  FabricDifficultyRuntime.TREASURE_SERVICE.getProgress(player.method_5667());
                  FabricDifficultyRuntime.LAST_FISH_CAUGHT
                     .put(player.method_5667(), player.method_14248().method_15024(class_3468.field_15419, class_3468.field_15391));
                  FabricNetworking.syncAllTreasureProgress(player);
                  FabricNetworking.syncBloodMoonState(player);
               }
            }
         );
      ServerPlayConnectionEvents.JOIN.register((Join)(handler, sender, server) -> FabricNetworking.syncBloodMoonState(handler.field_14140));
      EntitySleepEvents.ALLOW_SLEEPING.register(FabricGameplayEvents::onAllowSleeping);
      ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((AfterPlayerChange)(player, origin, destination) -> {
         if (destination.method_27983() == class_1937.field_25180 || destination.method_27983() == class_1937.field_25181) {
            FabricDifficultyRuntime.STAGE_SERVICE.increaseGlobalStage(GameStage.EXPERT);
         }
      });
      ServerLivingEntityEvents.AFTER_DEATH.register(FabricGameplayEvents::onAfterDeath);
      ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register(FabricGameplayEvents::onAfterKilledOtherEntity);
      ServerLivingEntityEvents.ALLOW_DAMAGE.register(FabricGameplayEvents::onAllowDamage);
      ServerLivingEntityEvents.AFTER_DAMAGE.register(FabricGameplayEvents::onAfterDamage);
      ServerEntityEvents.ENTITY_LOAD.register(FabricGameplayEvents::onEntityLoad);
      UseBlockCallback.EVENT.register((UseBlockCallback)(player, world, hand, hitResult) -> {
         if (isFeatureEnabled("cursed_armor") && world instanceof class_3218 level) {
            CursedArmor.onChestUse(level, hitResult.method_17777(), player, FabricDifficultyRuntime.STAGE_SERVICE.getGlobalStage());
         }

         return class_1269.field_5811;
      });
      ServerTickEvents.END_SERVER_TICK.register(FabricGameplayEvents::onServerTick);
   }

   private static void onAfterDeath(class_1309 entity, class_1282 source) {
      boolean bloodMoonNoLoot = !FabricDifficultyRuntime.CONFIG.bloodMoon.mobsDropLoot && entity.method_5752().contains("bd_bloodmoon_spawned");
      if (isFeatureEnabled("creeper_chain_reaction") && entity instanceof class_1548 creeper && source.method_48789(class_8103.field_42249)) {
         igniteNearbyCreepers(creeper, 6.0);
      }

      if (isFeatureEnabled("drowned_lightning_bolt") && entity instanceof class_1551 drowned && drowned.method_37908() instanceof class_3218 level) {
         spawnLightning(level, class_2338.method_49638(drowned.method_19538()));
      }

      if (isFeatureEnabled("spawn_player_zombie") && entity instanceof class_3222 deadPlayer) {
         PlayerZombie.spawn(deadPlayer);
      }

      EliteMobs.onDeath(entity);
      if (source.method_5529() instanceof class_3222 attacker) {
         if (!bloodMoonNoLoot) {
            EliteMobs.rewardKill(attacker.method_51469(), entity, attacker);
            class_1299<?> entityType = entity.method_5864();
            TreasureBagType rewardBag = BOSS_REWARDS.get(entityType);
            if (rewardBag != null) {
               FabricDifficultyRuntime.TREASURE_SERVICE.awardBag(attacker.method_5667(), rewardBag, 1);
               class_1799 rewardStack = new class_1799((class_1935)BetterDifficultyFabricEntrypoint.TREASURE_BAGS.get(rewardBag));
               if (!attacker.method_7270(rewardStack)) {
                  attacker.method_7328(rewardStack, false);
               }
            }

            if (entityType == class_1299.field_6116) {
               FabricDifficultyRuntime.STAGE_SERVICE.increaseGlobalStage(GameStage.MASTER);
            }
         }
      }
   }

   private static void onAfterKilledOtherEntity(class_3218 world, class_1297 attacker, class_1309 killedEntity) {
      if (attacker instanceof class_3222 killer) {
         if (isFeatureEnabled("experience_bonus")) {
            GameStage stage = FabricDifficultyRuntime.STAGE_SERVICE.getGlobalStage();

            float multiplier = switch (stage) {
               case NORMAL -> 0.0F;
               case EXPERT -> 0.25F;
               case MASTER -> 0.5F;
            };
            if (multiplier > 0.0F) {
               int baseXp = killedEntity.method_59923(world, killer);
               int bonus = Math.max(1, (int)(baseXp * multiplier));
               killer.method_7255(bonus);
            }
         }

         if (isFeatureEnabled("double_loot")) {
            GameStage stage = FabricDifficultyRuntime.STAGE_SERVICE.getGlobalStage();
            if (stage != GameStage.NORMAL && world.field_9229.method_43057() <= (stage == GameStage.MASTER ? 0.55F : 0.3F)) {
               class_52 lootTable = world.method_8503().method_58576().method_58295(killedEntity.method_5989());
               class_8567 params = new class_8568(world)
                  .method_51874(class_181.field_1226, killedEntity)
                  .method_51874(class_181.field_24424, killedEntity.method_19538())
                  .method_51874(class_181.field_1231, world.method_48963().method_48802(killer))
                  .method_51877(class_181.field_1230, killer)
                  .method_51877(class_181.field_1227, killer)
                  .method_51877(class_181.field_1233, killer)
                  .method_51875(class_173.field_1173);
               ObjectListIterator var12 = lootTable.method_51879(params, killedEntity.method_51851()).iterator();

               while (var12.hasNext()) {
                  class_1799 extra = (class_1799)var12.next();
                  killedEntity.method_5775(extra);
               }
            }
         }
      }
   }

   private static boolean onAllowDamage(class_1309 entity, class_1282 source, float amount) {
      return !isFeatureEnabled("creeper_explosion_immunity") || !(entity instanceof class_1548) || !source.method_48789(class_8103.field_42249);
   }

   private static void onAfterDamage(class_1309 entity, class_1282 source, float baseDamageTaken, float damageTaken, boolean blocked) {
      EliteMobs.afterDamage(entity, source, damageTaken);
      EndermanTeleport.afterDamage(entity, source);
      if (isFeatureEnabled("mobs_apply_effects")
         && entity instanceof class_1657 player
         && source.method_5529() instanceof class_1588
         && player.method_37908() instanceof class_3218 level) {
         if (player.method_7337() || player.method_7325()) {
            return;
         }

         if (level.field_9229.method_43057() <= 0.2F) {
            player.method_6092(new class_1293(class_1294.field_5911, 80, 0));
         }

         if (level.field_9229.method_43057() <= 0.15F) {
            player.method_6092(new class_1293(class_1294.field_5909, 80, 0));
         }
      }
   }

   private static void onEntityLoad(class_1297 entity, class_3218 level) {
      if (!entity.method_5738("bd_fresh")) {
         JockeySpawn.fixLegacyChickenJockey(entity);
      } else {
         retargetPillagerFireworkRocket(entity);
         if (entity instanceof class_1308 mob && mob.method_5780("bd_spawn_processed")) {
            if (isFeatureEnabled("spawn_killer_bunny") && entity instanceof class_1463 rabbit && level.field_9229.method_43057() <= 0.03F) {
               rabbit.method_47853(class_7990.field_41567);
            }

            if (isFeatureEnabled("block_illusioner_from_joining_raids")
               && entity.method_5864() == class_1299.field_6065
               && entity instanceof class_3763 raider
               && raider.method_16482()) {
               entity.method_31472();
            } else if (entity instanceof class_1588 monster) {
               GameStage stage = FabricDifficultyRuntime.STAGE_SERVICE.getGlobalStage();
               if (isFeatureEnabled("mobs_spawn_stronger")) {
                  applyStageAttributes(monster, stage);
               }

               if (monster instanceof class_1548 creeper) {
                  if (isFeatureEnabled("creeper_spawn_charged") && level.field_9229.method_43057() <= (stage == GameStage.MASTER ? 0.25F : 0.1F)) {
                     spawnLightning(level, creeper.method_24515());
                  }

                  if (isFeatureEnabled("creeper_spawn_debuffed") && level.field_9229.method_43057() <= 0.15F) {
                     creeper.method_6092(new class_1293(class_1294.field_5909, 900, 0));
                     creeper.method_6092(new class_1293(class_1294.field_5911, 900, 0));
                  }
               }

               if (isFeatureEnabled("evoker_with_totem") && monster instanceof class_1564 evoker) {
                  evoker.method_5673(class_1304.field_6171, new class_1799(class_1802.field_8288));
               }

               if (isFeatureEnabled("pillager_with_fireworks") && monster instanceof class_1604 pillager) {
                  pillager.method_5673(class_1304.field_6171, createCombatFireworks(16));
               }

               if (isFeatureEnabled("jockey_spawn")) {
                  JockeySpawn.tryApply(level, monster, stage);
               }

               if (isFeatureEnabled("elite_mobs")) {
                  EliteMobs.tryApply(level, monster, stage);
               }

               if (isFeatureEnabled("spawn_rate_increaser")
                  && !monster.method_5752().contains("bd_rate_spawned")
                  && level.field_9229.method_43057() < FabricDifficultyRuntime.CONFIG.difficultyFeatures.companionChance(stage)) {
                  SpawnHelpers.spawnCompanion(monster, "bd_rate_spawned");
               }

               if (isFeatureEnabled("mob_groups") && !monster.method_5752().contains("bd_group_spawned") && level.field_9229.method_43057() <= 0.15F) {
                  SpawnHelpers.spawnCompanion(monster, "bd_group_spawned");
                  if (stage == GameStage.MASTER) {
                     SpawnHelpers.spawnCompanion(monster, "bd_group_spawned");
                  }
               }

               BloodMoonSpecialSpawns.tryApply(
                  level,
                  monster,
                  FabricDifficultyRuntime.CONFIG.bloodMoon,
                  FabricDifficultyRuntime.WORLD_STATE.bloodMoonActive(),
                  message -> BetterDifficultyFabricEntrypoint.LOGGER.warn("[BloodMoon] {}", message)
               );
            }
         }
      }
   }

   private static void onServerTick(MinecraftServer server) {
      class_3218 overworld = server.method_30002();
      long gameTime = overworld.method_8510();
      handleBloodMoon(server);
      if (FabricDifficultyRuntime.WORLD_STATE.bloodMoonActive() && gameTime % 20L == 0L) {
         BloodMoonSpawner.tick(
            overworld, FabricDifficultyRuntime.CONFIG.bloodMoon, message -> BetterDifficultyFabricEntrypoint.LOGGER.debug("[BloodMoon] {}", message)
         );
      }

      handleFishingProgress(server);
      handleRaidRewards(server);
      EliteMobs.tick(server);
      if (gameTime % 5L == 0L) {
         handleCreepersBehindWalls(overworld);
      }
   }

   private static void handleBloodMoon(MinecraftServer server) {
      BloodMoonSchedule.tick(server, FabricDifficultyRuntime.CONFIG, FabricDifficultyRuntime.WORLD_STATE).ifPresent(transition -> {
         FabricDifficultyRuntime.PLATFORM_HOOKS.markWorldStateDirty();
         class_2561 message = transition == BloodMoonSchedule.Transition.STARTED ? BloodMoonAnnounce.started() : BloodMoonAnnounce.ended();
         server.method_3760().method_43514(message, false);
         FabricNetworking.broadcastBloodMoonState(server);
      });
   }

   private static class_1658 onAllowSleeping(class_1657 player, class_2338 sleepingPos) {
      if (player instanceof class_3222 serverPlayer
         && FabricDifficultyRuntime.CONFIG.bloodMoon.enabled
         && BloodMoonSleep.shouldBlockSleep(serverPlayer, FabricDifficultyRuntime.CONFIG, FabricDifficultyRuntime.WORLD_STATE)) {
         player.method_43496(BloodMoonAnnounce.noSleep());
         return class_1658.field_7532;
      } else {
         return null;
      }
   }

   private static void handleFishingProgress(MinecraftServer server) {
      for (class_3222 player : server.method_3760().method_14571()) {
         UUID playerId = player.method_5667();
         int currentCaught = player.method_14248().method_15024(class_3468.field_15419, class_3468.field_15391);
         int previousCaught = FabricDifficultyRuntime.LAST_FISH_CAUGHT.getOrDefault(playerId, currentCaught);
         if (currentCaught <= previousCaught) {
            FabricDifficultyRuntime.LAST_FISH_CAUGHT.put(playerId, currentCaught);
         } else {
            int delta = currentCaught - previousCaught;
            int requirement = FabricDifficultyRuntime.CONFIG.treasureBags.fishingRequirement;
            int left = FabricDifficultyRuntime.FISHING_COUNTER.getOrDefault(playerId, requirement);
            left -= delta;

            while (left <= 0) {
               left += requirement;
               class_1799 rewardStack = new class_1799((class_1935)BetterDifficultyFabricEntrypoint.TREASURE_BAGS.get(TreasureBagType.ANGLER));
               if (!player.method_7270(rewardStack)) {
                  player.method_7328(rewardStack, false);
               }
            }

            FabricDifficultyRuntime.FISHING_COUNTER.put(playerId, left);
            FabricDifficultyRuntime.LAST_FISH_CAUGHT.put(playerId, currentCaught);
            FabricDifficultyRuntime.PLATFORM_HOOKS.markWorldStateDirty();
         }
      }
   }

   private static void handleRaidRewards(MinecraftServer server) {
      long now = server.method_30002().method_8510();
      Set<Integer> activeRaidIds = new HashSet<>();

      for (class_3222 player : server.method_3760().method_14571()) {
         class_3765 raid = player.method_51469().method_19502(player.method_24515());
         if (raid != null) {
            int raidId = raid.method_16494();
            activeRaidIds.add(raidId);
            if (FabricDifficultyRuntime.REWARDED_RAIDS.containsKey(raidId)) {
               FabricDifficultyRuntime.REWARDED_RAIDS.put(raidId, now);
            } else if (raid.method_20023()) {
               FabricDifficultyRuntime.REWARDED_RAIDS.put(raidId, now);

               for (class_3222 candidate : player.method_51469().method_18456()) {
                  class_3765 candidateRaid = candidate.method_51469().method_19502(candidate.method_24515());
                  if (candidateRaid != null && candidateRaid.method_16494() == raidId) {
                     class_1799 rewardStack = new class_1799((class_1935)BetterDifficultyFabricEntrypoint.TREASURE_BAGS.get(TreasureBagType.PILLAGER));
                     if (!candidate.method_7270(rewardStack)) {
                        candidate.method_7328(rewardStack, false);
                     }
                  }
               }
            }
         }
      }

      FabricDifficultyRuntime.REWARDED_RAIDS.entrySet().removeIf(entry -> !activeRaidIds.contains(entry.getKey()) && now - entry.getValue() > 6000L);
   }

   private static void handleCreepersBehindWalls(class_3218 level) {
      if (isFeatureEnabled("creeper_explode_behind_wall")) {
         for (class_3222 player : level.method_18456()) {
            class_238 box = player.method_5829().method_1014(8.0);

            for (class_1548 creeper : level.method_18467(class_1548.class, box)) {
               if (creeper.method_5968() == player && !creeper.method_6057(player) && creeper.method_5858(player) <= 8.0) {
                  creeper.method_7004();
                  creeper.method_7005(1);
               }
            }
         }
      }
   }

   private static void applyStageAttributes(class_1588 monster, GameStage stage) {
      double healthBonus = stage == GameStage.MASTER ? 0.25 : (stage == GameStage.EXPERT ? 0.12 : 0.0);
      double damageBonus = stage == GameStage.MASTER ? 0.2 : (stage == GameStage.EXPERT ? 0.08 : 0.0);
      double speedBonus = stage == GameStage.MASTER ? 0.1 : (stage == GameStage.EXPERT ? 0.05 : 0.0);
      if (healthBonus > 0.0) {
         class_1324 maxHealth = monster.method_5996(class_5134.field_23716);
         if (maxHealth != null && !maxHealth.method_6196(SPAWN_HEALTH_BOOST)) {
            maxHealth.method_26837(new class_1322(SPAWN_HEALTH_BOOST, maxHealth.method_6201() * healthBonus, class_1323.field_6328));
            monster.method_6033(monster.method_6063());
         }
      }

      if (damageBonus > 0.0) {
         class_1324 attack = monster.method_5996(class_5134.field_23721);
         if (attack != null && !attack.method_6196(SPAWN_DAMAGE_BOOST)) {
            attack.method_26837(new class_1322(SPAWN_DAMAGE_BOOST, damageBonus, class_1323.field_6330));
         }
      }

      if (speedBonus > 0.0) {
         class_1324 speed = monster.method_5996(class_5134.field_23719);
         if (speed != null && !speed.method_6196(SPAWN_SPEED_BOOST)) {
            speed.method_26837(new class_1322(SPAWN_SPEED_BOOST, speedBonus, class_1323.field_6330));
         }
      }
   }

   private static void igniteNearbyCreepers(class_1548 origin, double radius) {
      if (origin.method_37908() instanceof class_3218 level) {
         for (class_1548 nearby : level.method_18467(class_1548.class, origin.method_5829().method_1014(radius))) {
            if (nearby != origin) {
               nearby.method_7004();
               nearby.method_7005(1);
            }
         }
      }
   }

   private static void spawnLightning(class_3218 level, class_2338 pos) {
      class_1538 bolt = (class_1538)class_1299.field_6112.method_5883(level);
      if (bolt != null) {
         bolt.method_5803(true);
         long now = level.method_8510();
         if (now - lastAudibleLightningTick >= 200L) {
            lastAudibleLightningTick = now;
            level.method_43128(
               null,
               pos.method_10263() + 0.5,
               pos.method_10264(),
               pos.method_10260() + 0.5,
               class_3417.field_14865,
               class_3419.field_15252,
               12.5F,
               0.9F + level.field_9229.method_43057() * 0.2F
            );
         }

         bolt.method_24203(pos.method_10263() + 0.5, pos.method_10264(), pos.method_10260() + 0.5);
         level.method_8649(bolt);
      }
   }

   private static boolean isFeatureEnabled(String featureId) {
      return FabricDifficultyRuntime.CONFIG.difficultyFeatures.isEnabled(featureId);
   }

   private static class_1799 createCombatFireworks(int count) {
      class_1799 stack = new class_1799(class_1802.field_8639, count);
      stack.method_57379(class_9334.field_49616, new class_9284(1, List.of(class_9283.field_49315)));
      return stack;
   }

   private static void retargetPillagerFireworkRocket(class_1297 entity) {
      if (isFeatureEnabled("pillager_with_fireworks") && entity instanceof class_1671 rocket) {
         if (rocket.method_24921() instanceof class_1604 pillager) {
            if (pillager.method_5968() instanceof class_1657 target && target.method_5805()) {
               class_243 direction = target.method_33571().method_1020(rocket.method_19538());
               if (!(direction.method_1027() < 1.0E-6)) {
                  double speed = Math.max(0.9, rocket.method_18798().method_1033());
                  rocket.method_18799(direction.method_1029().method_1021(speed));
                  rocket.field_6007 = true;
               }
            }
         }
      }
   }

   private FabricGameplayEvents() {
   }
}
