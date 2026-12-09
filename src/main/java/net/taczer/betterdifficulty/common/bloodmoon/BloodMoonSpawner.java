package net.taczer.betterdifficulty.common.bloodmoon;

import net.minecraft.util.random.Weighted;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedList;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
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

   public static void tick(ServerLevel level, DifficultyConfig.BloodMoon config, Consumer<String> warningSink) {
      if (level != null && config != null) {
         if (level.getDifficulty() != Difficulty.PEACEFUL && level.dimension() == Level.OVERWORLD) {
            Consumer<String> sink = warningSink == null ? message -> {} : warningSink;
            Set<Identifier> whitelist = toResourceLocationSet(config.spawnWhitelist);
            Set<Identifier> blacklist = whitelist.isEmpty() ? toResourceLocationSet(config.spawnBlacklist) : Set.of();
            RandomSource random = level.getRandom();
            int cap = config.extraMonsterCap(MobCategory.MONSTER.getMaxInstancesPerChunk());
            if (cap > 0) {
               for (ServerPlayer player : level.players()) {
                  if (player.isAlive() && !player.isSpectator()) {
                     int nearby = level.getEntitiesOfClass(
                           Entity.class,
                           player.getBoundingBox().inflate(Math.sqrt(4096.0)),
                           entity -> entity.entityTags().contains("bd_bloodmoon_spawned")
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
      ServerLevel level,
      ServerPlayer player,
      DifficultyConfig.BloodMoon config,
      Set<Identifier> whitelist,
      Set<Identifier> blacklist,
      RandomSource random,
      Consumer<String> warningSink
   ) {
      int chunkX = player.chunkPosition().x + random.nextInt(9) - 4;
      int chunkZ = player.chunkPosition().z + random.nextInt(9) - 4;
      int x = (chunkX << 4) + random.nextInt(16);
      int z = (chunkZ << 4) + random.nextInt(16);
      int y = level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
      BlockPos spawnPos = new BlockPos(x, y, z);
      boolean canSeeSky = level.canSeeSkyFromBelowWater(spawnPos);
      double distanceSq = player.blockPosition().distSqr(spawnPos);
      if (!isEligiblePosition(distanceSq, config.surfaceSpawnOnly, canSeeSky)) {
         return false;
      } else {
         Holder<Biome> biome = level.getBiome(spawnPos);
         WeightedList<SpawnerData> candidates = ((Biome)biome.value()).getMobSettings().getMobsToSpawn(MobCategory.MONSTER);
         Optional<SpawnerData> selected = selectSpawner(candidates, whitelist, blacklist, random);
         if (selected.isEmpty()) {
            return false;
         } else {
            EntityType<?> entityType = selected.get().type();
            if (!SpawnPlacements.checkSpawnRules(entityType, level, EntitySpawnReason.NATURAL, spawnPos, random)) {
               return false;
            } else {
               Entity entity = entityType.create(level, EntitySpawnReason.NATURAL);
               if (entity == null) {
                  return false;
               } else {
                  entity.snapTo(
                     spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F
                  );
                  if (entity instanceof Mob mob) {
                     mob.finalizeSpawn(level, level.getCurrentDifficultyAt(spawnPos), EntitySpawnReason.NATURAL, null);
                  }

                  entity.addTag("bd_bloodmoon_spawned");
                  if (entity instanceof LivingEntity livingEntity) {
                     BloodMoonSpecialSpawns.tryApply(level, livingEntity, config, true, warningSink);
                  }

                  return level.addFreshEntity(entity);
               }
            }
         }
      }
   }

   static boolean isEligiblePosition(double distanceSq, boolean surfaceSpawnOnly, boolean canSeeSky) {
      return !(distanceSq < 576.0) && !(distanceSq > 4096.0) ? !surfaceSpawnOnly || canSeeSky : false;
   }

   private static Optional<SpawnerData> selectSpawner(WeightedList<SpawnerData> candidates, Set<Identifier> whitelist, Set<Identifier> blacklist, RandomSource random) {
      List<Weighted<SpawnerData>> filtered = candidates.unwrap()
         .stream()
         .filter(candidate -> isAllowedEntityType(BuiltInRegistries.ENTITY_TYPE.getKey(candidate.value().type()), whitelist, blacklist))
         .toList();
      return filtered.isEmpty() ? Optional.empty() : WeightedList.of(filtered).getRandom(random);
   }

   static boolean isAllowedEntityType(Identifier entityType, List<String> whitelist, List<String> blacklist) {
      return isAllowedEntityType(entityType, toResourceLocationSet(whitelist), toResourceLocationSet(blacklist));
   }

   static boolean isAllowedEntityType(Identifier entityType, Set<Identifier> whitelist, Set<Identifier> blacklist) {
      if (entityType == null) {
         return false;
      } else {
         return !whitelist.isEmpty() ? whitelist.contains(entityType) : !blacklist.contains(entityType);
      }
   }

   static Set<Identifier> toResourceLocationSet(List<String> values) {
      Set<Identifier> parsed = new HashSet<>();
      if (values == null) {
         return parsed;
      } else {
         for (String value : values) {
            if (value != null && !value.isBlank()) {
               Identifier id = Identifier.tryParse(value.trim());
               if (id != null) {
                  parsed.add(id);
               }
            }
         }

         return parsed;
      }
   }
}
