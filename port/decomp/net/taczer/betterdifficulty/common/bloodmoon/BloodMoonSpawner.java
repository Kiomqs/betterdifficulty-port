package net.taczer.betterdifficulty.common.bloodmoon;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.class_1267;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1311;
import net.minecraft.class_1317;
import net.minecraft.class_1937;
import net.minecraft.class_1959;
import net.minecraft.class_2338;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3730;
import net.minecraft.class_5819;
import net.minecraft.class_6012;
import net.minecraft.class_6880;
import net.minecraft.class_7923;
import net.minecraft.class_2902.class_2903;
import net.minecraft.class_5483.class_1964;
import net.taczer.betterdifficulty.common.config.DifficultyConfig;

public final class BloodMoonSpawner {
   public static final int SPAWN_INTERVAL_TICKS = 20;
   public static final int ATTEMPTS_PER_PLAYER = 5;
   public static final int SPAWN_RADIUS_CHUNKS = 4;
   public static final int MIN_DISTANCE_SQ = 576;
   public static final int MAX_DISTANCE_SQ = 4096;
   public static final String BLOOD_MOON_SPAWN_TAG = "bd_bloodmoon_spawned";

   private BloodMoonSpawner() {
   }

   public static void tick(class_3218 level, DifficultyConfig.BloodMoon config, Consumer<String> warningSink) {
      if (level != null && config != null) {
         if (level.method_8407() != class_1267.field_5801 && level.method_27983() == class_1937.field_25179) {
            Consumer<String> sink = warningSink == null ? message -> {} : warningSink;
            Set<class_2960> whitelist = toResourceLocationSet(config.spawnWhitelist);
            Set<class_2960> blacklist = whitelist.isEmpty() ? toResourceLocationSet(config.spawnBlacklist) : Set.of();
            class_5819 random = level.field_9229;
            int cap = config.extraMonsterCap(class_1311.field_6302.method_6134());
            if (cap > 0) {
               for (class_3222 player : level.method_18456()) {
                  if (player.method_5805() && !player.method_7325()) {
                     int nearby = level.method_8390(
                           class_1297.class,
                           player.method_5829().method_1014(Math.sqrt(4096.0)),
                           entity -> entity.method_5752().contains("bd_bloodmoon_spawned")
                        )
                        .size();

                     for (int attempt = 0; attempt < 5 && nearby < cap; attempt++) {
                        try {
                           if (trySpawnNearPlayer(level, player, config, whitelist, blacklist, random, sink)) {
                              nearby++;
                           }
                        } catch (RuntimeException var13) {
                           sink.accept("Blood Moon spawner failed for one spawn attempt: " + var13.getMessage());
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean trySpawnNearPlayer(
      class_3218 level,
      class_3222 player,
      DifficultyConfig.BloodMoon config,
      Set<class_2960> whitelist,
      Set<class_2960> blacklist,
      class_5819 random,
      Consumer<String> warningSink
   ) {
      int chunkX = player.method_31476().field_9181 + random.method_43048(9) - 4;
      int chunkZ = player.method_31476().field_9180 + random.method_43048(9) - 4;
      int x = (chunkX << 4) + random.method_43048(16);
      int z = (chunkZ << 4) + random.method_43048(16);
      int y = level.method_8624(class_2903.field_13203, x, z);
      class_2338 spawnPos = new class_2338(x, y, z);
      boolean canSeeSky = level.method_22348(spawnPos);
      double distanceSq = player.method_24515().method_10262(spawnPos);
      if (!isEligiblePosition(distanceSq, config.surfaceSpawnOnly, canSeeSky)) {
         return false;
      } else {
         class_6880<class_1959> biome = level.method_23753(spawnPos);
         class_6012<class_1964> candidates = ((class_1959)biome.comp_349()).method_30966().method_31004(class_1311.field_6302);
         Optional<class_1964> selected = selectSpawner(candidates, whitelist, blacklist, random);
         if (selected.isEmpty()) {
            return false;
         } else {
            class_1299<?> entityType = selected.get().field_9389;
            if (!class_1317.method_20638(entityType, level, class_3730.field_16459, spawnPos, random)) {
               return false;
            } else {
               class_1297 entity = entityType.method_5883(level);
               if (entity == null) {
                  return false;
               } else {
                  entity.method_5808(
                     spawnPos.method_10263() + 0.5, spawnPos.method_10264(), spawnPos.method_10260() + 0.5, random.method_43057() * 360.0F, 0.0F
                  );
                  if (entity instanceof class_1308 mob) {
                     mob.method_5943(level, level.method_8404(spawnPos), class_3730.field_16459, null);
                  }

                  entity.method_5780("bd_bloodmoon_spawned");
                  if (entity instanceof class_1309 livingEntity) {
                     BloodMoonSpecialSpawns.tryApply(level, livingEntity, config, true, warningSink);
                  }

                  return level.method_8649(entity);
               }
            }
         }
      }
   }

   static boolean isEligiblePosition(double distanceSq, boolean surfaceSpawnOnly, boolean canSeeSky) {
      return !(distanceSq < 576.0) && !(distanceSq > 4096.0) ? !surfaceSpawnOnly || canSeeSky : false;
   }

   private static Optional<class_1964> selectSpawner(class_6012<class_1964> candidates, Set<class_2960> whitelist, Set<class_2960> blacklist, class_5819 random) {
      List<class_1964> filtered = candidates.method_34994()
         .stream()
         .filter(candidate -> isAllowedEntityType(class_7923.field_41177.method_10221(candidate.field_9389), whitelist, blacklist))
         .toList();
      return filtered.isEmpty() ? Optional.empty() : class_6012.method_34988(filtered).method_34992(random);
   }

   static boolean isAllowedEntityType(class_2960 entityType, List<String> whitelist, List<String> blacklist) {
      return isAllowedEntityType(entityType, toResourceLocationSet(whitelist), toResourceLocationSet(blacklist));
   }

   static boolean isAllowedEntityType(class_2960 entityType, Set<class_2960> whitelist, Set<class_2960> blacklist) {
      if (entityType == null) {
         return false;
      } else {
         return !whitelist.isEmpty() ? whitelist.contains(entityType) : !blacklist.contains(entityType);
      }
   }

   static Set<class_2960> toResourceLocationSet(List<String> values) {
      Set<class_2960> parsed = new HashSet<>();
      if (values == null) {
         return parsed;
      } else {
         for (String value : values) {
            if (value != null && !value.isBlank()) {
               class_2960 id = class_2960.method_12829(value.trim());
               if (id != null) {
                  parsed.add(id);
               }
            }
         }

         return parsed;
      }
   }
}
