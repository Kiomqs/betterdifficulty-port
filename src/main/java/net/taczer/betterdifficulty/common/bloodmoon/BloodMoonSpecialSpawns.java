package net.taczer.betterdifficulty.common.bloodmoon;

import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.taczer.betterdifficulty.common.config.DifficultyConfig;

public final class BloodMoonSpecialSpawns {
   private static final String TAG_APPLIED = "bd_bloodmoon_special";
   private static final Map<String, BloodMoonSpecialSpawns.ParsedTag> PARSED_TAG_CACHE = new ConcurrentHashMap<>();
   private static final Set<String> WARNED_INVALID_TAGS = ConcurrentHashMap.newKeySet();

   private BloodMoonSpecialSpawns() {
   }

   public static void tryApply(ServerLevel level, LivingEntity entity, DifficultyConfig.BloodMoon bloodMoon, boolean bloodMoonActive, Consumer<String> warningSink) {
      if (bloodMoon.enabled && bloodMoonActive) {
         if (level.dimension() == Level.OVERWORLD) {
            if (!bloodMoon.surfaceSpawnOnly || isSurfaceSpawn(level, entity.blockPosition())) {
               List<DifficultyConfig.SpecialSpawn> rules = bloodMoon.specialSpawns;
               if (rules != null && !rules.isEmpty() && !entity.entityTags().contains("bd_bloodmoon_special")) {
                  Identifier typeId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
                  boolean applied = false;

                  for (DifficultyConfig.SpecialSpawn rule : rules) {
                     if (rule.entityType != null && !rule.entityType.isBlank()) {
                        Identifier ruleId = Identifier.tryParse(rule.entityType.trim());
                        if (ruleId != null && ruleId.equals(typeId) && !(rule.chance <= 0.0F) && !(level.getRandom().nextFloat() > rule.chance)) {
                           BloodMoonSpecialSpawns.ParsedTag parsedTag = getParsedTag(rule.nbtTag);
                           if (!parsedTag.valid()) {
                              warnInvalidTagOnce(typeId, parsedTag, warningSink);
                           } else if (mergeEntityNbt(entity, parsedTag.compoundTag(), warningSink)) {
                              applied = true;
                           }
                        }
                     }
                  }

                  if (applied) {
                     entity.addTag("bd_bloodmoon_special");
                  }
               }
            }
         }
      }
   }

   private static boolean isSurfaceSpawn(ServerLevel level, BlockPos position) {
      return level.dimension() == Level.OVERWORLD && level.canSeeSkyFromBelowWater(position);
   }

   private static boolean mergeEntityNbt(LivingEntity entity, CompoundTag additions, Consumer<String> warningSink) {
      if (additions == null) {
         return false;
      } else {
         try {
            TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, entity.registryAccess());
            entity.saveWithoutId(output);
            CompoundTag merged = output.buildResult();
            LegacyEntityNbt.merge(merged, additions);
            entity.load(TagValueInput.create(ProblemReporter.DISCARDING, entity.registryAccess(), merged));
            return true;
         } catch (RuntimeException var6) {
            warningSink.accept(
               "Blood Moon specialSpawns: failed to merge nbtTag for " + BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()) + ": " + var6.getMessage()
            );
            return false;
         }
      }
   }

   private static BloodMoonSpecialSpawns.ParsedTag getParsedTag(String snbt) {
      String normalized = normalizeSnbt(snbt);
      return normalized.isEmpty()
         ? BloodMoonSpecialSpawns.ParsedTag.invalid("nbtTag cannot be blank")
         : PARSED_TAG_CACHE.computeIfAbsent(normalized, BloodMoonSpecialSpawns::parseTag);
   }

   private static BloodMoonSpecialSpawns.ParsedTag parseTag(String snbt) {
      try {
         Tag parsed = TagParser.parseCompoundFully(snbt);
         return parsed instanceof CompoundTag compoundTag
            ? BloodMoonSpecialSpawns.ParsedTag.valid(compoundTag)
            : BloodMoonSpecialSpawns.ParsedTag.invalid("nbtTag must be a compound tag");
      } catch (CommandSyntaxException var3) {
         return BloodMoonSpecialSpawns.ParsedTag.invalid(var3.getMessage());
      }
   }

   private static String normalizeSnbt(String snbt) {
      return snbt == null ? "" : snbt.trim();
   }

   private static void warnInvalidTagOnce(Identifier entityType, BloodMoonSpecialSpawns.ParsedTag parsedTag, Consumer<String> warningSink) {
      String key = entityType + "|" + parsedTag.errorMessage();
      if (WARNED_INVALID_TAGS.add(key)) {
         warningSink.accept("Blood Moon specialSpawns: invalid nbtTag for " + entityType + ": " + parsedTag.errorMessage());
      }
   }

   public static void clearParseCache() {
      PARSED_TAG_CACHE.clear();
      WARNED_INVALID_TAGS.clear();
   }

   static BloodMoonSpecialSpawns.ParsedTag parseTagForTests(String snbt) {
      return parseTag(normalizeSnbt(snbt));
   }

   static BloodMoonSpecialSpawns.ParsedTag resolveTagForTests(String snbt) {
      return getParsedTag(snbt);
   }

   static int cacheSizeForTests() {
      return PARSED_TAG_CACHE.size();
   }

   static final class ParsedTag {
      private final CompoundTag compoundTag;
      private final String errorMessage;

      private ParsedTag(CompoundTag compoundTag, String errorMessage) {
         this.compoundTag = compoundTag;
         this.errorMessage = errorMessage;
      }

      static BloodMoonSpecialSpawns.ParsedTag valid(CompoundTag compoundTag) {
         return new BloodMoonSpecialSpawns.ParsedTag(compoundTag, "");
      }

      static BloodMoonSpecialSpawns.ParsedTag invalid(String errorMessage) {
         return new BloodMoonSpecialSpawns.ParsedTag(null, errorMessage == null ? "unknown parse error" : errorMessage);
      }

      boolean valid() {
         return this.compoundTag != null;
      }

      CompoundTag compoundTag() {
         return this.compoundTag;
      }

      String errorMessage() {
         return this.errorMessage;
      }
   }
}
