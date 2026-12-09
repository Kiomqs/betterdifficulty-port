package net.taczer.betterdifficulty.common.config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.taczer.betterdifficulty.common.api.GameStage;

public final class DifficultyConfig {
   public final DifficultyConfig.GameStages gameStages = new DifficultyConfig.GameStages();
   public final DifficultyConfig.DifficultyFeatures difficultyFeatures = new DifficultyConfig.DifficultyFeatures();
   public final DifficultyConfig.BloodMoon bloodMoon = new DifficultyConfig.BloodMoon();
   public final DifficultyConfig.TreasureBags treasureBags = new DifficultyConfig.TreasureBags();

   public void resetToDefaults() {
      this.copyFrom(new DifficultyConfig());
   }

   public void copyFrom(DifficultyConfig other) {
      if (other != null) {
         this.gameStages.crdPenaltyExpert = other.gameStages.crdPenaltyExpert;
         this.gameStages.crdPenaltyMaster = other.gameStages.crdPenaltyMaster;
         this.difficultyFeatures.spawnRateIncreaserEnabled = other.difficultyFeatures.spawnRateIncreaserEnabled;
         this.difficultyFeatures.spawnRateExpertMultiplier = other.difficultyFeatures.spawnRateExpertMultiplier;
         this.difficultyFeatures.spawnRateMasterMultiplier = other.difficultyFeatures.spawnRateMasterMultiplier;
         this.difficultyFeatures.featureToggles.clear();
         this.difficultyFeatures.featureToggles.putAll(other.difficultyFeatures.featureToggles);
         this.bloodMoon.enabled = other.bloodMoon.enabled;
         this.bloodMoon.startTime = other.bloodMoon.startTime;
         this.bloodMoon.endTime = other.bloodMoon.endTime;
         this.bloodMoon.nightTriggerChance = other.bloodMoon.nightTriggerChance;
         this.bloodMoon.scheduleMode = other.bloodMoon.scheduleMode;
         this.bloodMoon.nthNight = other.bloodMoon.nthNight;
         this.bloodMoon.spawnRateMultiplier = other.bloodMoon.spawnRateMultiplier;
         this.bloodMoon.surfaceSpawnOnly = other.bloodMoon.surfaceSpawnOnly;
         this.bloodMoon.spawnWhitelist.clear();
         this.bloodMoon.spawnWhitelist.addAll(other.bloodMoon.spawnWhitelist);
         this.bloodMoon.spawnBlacklist.clear();
         this.bloodMoon.spawnBlacklist.addAll(other.bloodMoon.spawnBlacklist);
         this.bloodMoon.mobsDropLoot = other.bloodMoon.mobsDropLoot;
         this.bloodMoon.preventSleep = other.bloodMoon.preventSleep;
         this.bloodMoon.clientVisualIntensity = other.bloodMoon.clientVisualIntensity;
         this.bloodMoon.crdPenalty = other.bloodMoon.crdPenalty;
         this.bloodMoon.specialSpawns.clear();

         for (DifficultyConfig.SpecialSpawn source : other.bloodMoon.specialSpawns) {
            DifficultyConfig.SpecialSpawn target = new DifficultyConfig.SpecialSpawn();
            target.entityType = source.entityType;
            target.chance = source.chance;
            target.nbtTag = source.nbtTag;
            this.bloodMoon.specialSpawns.add(target);
         }

         this.treasureBags.fishingRequirement = other.treasureBags.fishingRequirement;
         this.treasureBags.showProgressTooltip = other.treasureBags.showProgressTooltip;
      }
   }

   public float crdPenalty(GameStage stage, boolean bloodMoonActive) {
      float penalty = switch (stage) {
         case NORMAL -> 0.0F;
         case EXPERT -> this.gameStages.crdPenaltyExpert;
         case MASTER -> this.gameStages.crdPenaltyMaster;
      };
      return bloodMoonActive ? penalty + this.bloodMoon.crdPenalty : penalty;
   }

   public static final class BloodMoon {
      private static final String DEFAULT_ZOMBIE_SPECIAL_SPAWN_SNBT = "{ArmorItems:[{id:\"minecraft:diamond_boots\",count:1,components:{\"minecraft:enchantments\":{levels:{\"minecraft:protection\":3}}}},{id:\"minecraft:diamond_leggings\",count:1,components:{\"minecraft:enchantments\":{levels:{\"minecraft:protection\":3}}}},{id:\"minecraft:diamond_chestplate\",count:1,components:{\"minecraft:enchantments\":{levels:{\"minecraft:protection\":3}}}},{id:\"minecraft:diamond_helmet\",count:1,components:{\"minecraft:enchantments\":{levels:{\"minecraft:protection\":3}}}}],ArmorDropChances:[0.25f,0.25f,0.25f,0.25f]}";
      private static final String DEFAULT_SKELETON_SPECIAL_SPAWN_SNBT = "{HandItems:[{id:\"minecraft:bow\",count:1,components:{\"minecraft:enchantments\":{levels:{\"minecraft:power\":5}}}}],HandDropChances:[0.35f]}";
      public boolean enabled = true;
      public long startTime = 12000L;
      public long endTime = 23600L;
      public float nightTriggerChance = 0.0666F;
      public String scheduleMode = "chance";
      public int nthNight = 7;
      public float spawnRateMultiplier = 2.0F;
      public boolean surfaceSpawnOnly = false;
      public final List<String> spawnWhitelist = new ArrayList<>();
      public final List<String> spawnBlacklist = new ArrayList<>();
      public boolean mobsDropLoot = false;
      public boolean preventSleep = true;
      public float clientVisualIntensity = 1.0F;
      public float crdPenalty = 0.5F;
      public final List<DifficultyConfig.SpecialSpawn> specialSpawns = new ArrayList<>();

      public int extraMonsterCap(int vanillaMonsterCap) {
         return Math.max(0, Math.round(vanillaMonsterCap * (this.spawnRateMultiplier - 1.0F)));
      }

      public BloodMoon() {
         DifficultyConfig.SpecialSpawn z = new DifficultyConfig.SpecialSpawn();
         z.entityType = "minecraft:zombie";
         z.chance = 0.12F;
         z.nbtTag = "{ArmorItems:[{id:\"minecraft:diamond_boots\",count:1,components:{\"minecraft:enchantments\":{levels:{\"minecraft:protection\":3}}}},{id:\"minecraft:diamond_leggings\",count:1,components:{\"minecraft:enchantments\":{levels:{\"minecraft:protection\":3}}}},{id:\"minecraft:diamond_chestplate\",count:1,components:{\"minecraft:enchantments\":{levels:{\"minecraft:protection\":3}}}},{id:\"minecraft:diamond_helmet\",count:1,components:{\"minecraft:enchantments\":{levels:{\"minecraft:protection\":3}}}}],ArmorDropChances:[0.25f,0.25f,0.25f,0.25f]}";
         this.specialSpawns.add(z);
         DifficultyConfig.SpecialSpawn s = new DifficultyConfig.SpecialSpawn();
         s.entityType = "minecraft:skeleton";
         s.chance = 0.1F;
         s.nbtTag = "{HandItems:[{id:\"minecraft:bow\",count:1,components:{\"minecraft:enchantments\":{levels:{\"minecraft:power\":5}}}}],HandDropChances:[0.35f]}";
         this.specialSpawns.add(s);
      }
   }

   public static final class DifficultyFeatures {
      public boolean spawnRateIncreaserEnabled = true;
      public float spawnRateExpertMultiplier = 1.1F;
      public float spawnRateMasterMultiplier = 1.2F;
      public final Map<String, Boolean> featureToggles = new HashMap<>();

      public DifficultyFeatures() {
         this.featureToggles.put("block_illusioner_from_joining_raids", true);
         this.featureToggles.put("creeper_chain_reaction", true);
         this.featureToggles.put("creeper_explode_behind_wall", true);
         this.featureToggles.put("creeper_explosion_immunity", true);
         this.featureToggles.put("creeper_spawn_charged", true);
         this.featureToggles.put("creeper_spawn_debuffed", true);
         this.featureToggles.put("cursed_armor", true);
         this.featureToggles.put("deadlier_explosions", true);
         this.featureToggles.put("double_loot", true);
         this.featureToggles.put("drowned_lightning_bolt", true);
         this.featureToggles.put("elite_mobs", true);
         this.featureToggles.put("enderman_teleport_attack", true);
         this.featureToggles.put("evoker_with_totem", true);
         this.featureToggles.put("experience_bonus", true);
         this.featureToggles.put("jockey_spawn", true);
         this.featureToggles.put("mob_groups", true);
         this.featureToggles.put("mobs_apply_effects", true);
         this.featureToggles.put("mobs_spawn_stronger", true);
         this.featureToggles.put("pillager_with_fireworks", true);
         this.featureToggles.put("spawn_blocker", true);
         this.featureToggles.put("spawn_killer_bunny", true);
         this.featureToggles.put("spawn_player_zombie", true);
         this.featureToggles.put("spawn_rate_increaser", true);
      }

      public boolean isEnabled(String featureId) {
         return this.featureToggles.getOrDefault(featureId, true);
      }

      public float companionChance(GameStage stage) {
         if (!this.spawnRateIncreaserEnabled) {
            return 0.0F;
         } else {
            float multiplier = switch (stage) {
               case NORMAL -> 1.0F;
               case EXPERT -> this.spawnRateExpertMultiplier;
               case MASTER -> this.spawnRateMasterMultiplier;
            };
            return Math.max(0.0F, Math.min(1.0F, multiplier - 1.0F));
         }
      }
   }

   public static final class GameStages {
      public float crdPenaltyExpert = 0.15F;
      public float crdPenaltyMaster = 0.3F;
   }

   public static final class SpecialSpawn {
      public String entityType = "";
      public float chance;
      public String nbtTag = "";
   }

   public static final class TreasureBags {
      public int fishingRequirement = 16;
      public boolean showProgressTooltip = true;
   }
}
