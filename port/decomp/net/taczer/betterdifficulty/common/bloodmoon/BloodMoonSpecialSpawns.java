package net.taczer.betterdifficulty.common.bloodmoon;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.minecraft.class_1309;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2487;
import net.minecraft.class_2520;
import net.minecraft.class_2522;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_7923;
import net.taczer.betterdifficulty.common.config.DifficultyConfig;

public final class BloodMoonSpecialSpawns {
   private static final String TAG_APPLIED = "bd_bloodmoon_special";
   private static final Map<String, BloodMoonSpecialSpawns.ParsedTag> PARSED_TAG_CACHE = new ConcurrentHashMap<>();
   private static final Set<String> WARNED_INVALID_TAGS = ConcurrentHashMap.newKeySet();

   private BloodMoonSpecialSpawns() {
   }

   public static void tryApply(class_3218 level, class_1309 entity, DifficultyConfig.BloodMoon bloodMoon, boolean bloodMoonActive, Consumer<String> warningSink) {
      if (bloodMoon.enabled && bloodMoonActive) {
         if (level.method_27983() == class_1937.field_25179) {
            if (!bloodMoon.surfaceSpawnOnly || isSurfaceSpawn(level, entity.method_24515())) {
               List<DifficultyConfig.SpecialSpawn> rules = bloodMoon.specialSpawns;
               if (rules != null && !rules.isEmpty() && !entity.method_5752().contains("bd_bloodmoon_special")) {
                  class_2960 typeId = class_7923.field_41177.method_10221(entity.method_5864());
                  boolean applied = false;

                  for (DifficultyConfig.SpecialSpawn rule : rules) {
                     if (rule.entityType != null && !rule.entityType.isBlank()) {
                        class_2960 ruleId = class_2960.method_12829(rule.entityType.trim());
                        if (ruleId != null && ruleId.equals(typeId) && !(rule.chance <= 0.0F) && !(level.field_9229.method_43057() > rule.chance)) {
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
                     entity.method_5780("bd_bloodmoon_special");
                  }
               }
            }
         }
      }
   }

   private static boolean isSurfaceSpawn(class_3218 level, class_2338 position) {
      return level.method_27983() == class_1937.field_25179 && level.method_22348(position);
   }

   private static boolean mergeEntityNbt(class_1309 entity, class_2487 additions, Consumer<String> warningSink) {
      if (additions == null) {
         return false;
      } else {
         try {
            class_2487 merged = new class_2487();
            entity.method_5647(merged);

            for (String key : additions.method_10541()) {
               merged.method_10566(key, additions.method_10580(key).method_10707());
            }

            entity.method_5651(merged);
            return true;
         } catch (RuntimeException var6) {
            warningSink.accept(
               "Blood Moon specialSpawns: failed to merge nbtTag for " + class_7923.field_41177.method_10221(entity.method_5864()) + ": " + var6.getMessage()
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
         class_2520 parsed = class_2522.method_10718(snbt);
         return parsed instanceof class_2487 compoundTag
            ? BloodMoonSpecialSpawns.ParsedTag.valid(compoundTag)
            : BloodMoonSpecialSpawns.ParsedTag.invalid("nbtTag must be a compound tag");
      } catch (CommandSyntaxException var3) {
         return BloodMoonSpecialSpawns.ParsedTag.invalid(var3.getMessage());
      }
   }

   private static String normalizeSnbt(String snbt) {
      return snbt == null ? "" : snbt.trim();
   }

   private static void warnInvalidTagOnce(class_2960 entityType, BloodMoonSpecialSpawns.ParsedTag parsedTag, Consumer<String> warningSink) {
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
      private final class_2487 compoundTag;
      private final String errorMessage;

      private ParsedTag(class_2487 compoundTag, String errorMessage) {
         this.compoundTag = compoundTag;
         this.errorMessage = errorMessage;
      }

      static BloodMoonSpecialSpawns.ParsedTag valid(class_2487 compoundTag) {
         return new BloodMoonSpecialSpawns.ParsedTag(compoundTag, "");
      }

      static BloodMoonSpecialSpawns.ParsedTag invalid(String errorMessage) {
         return new BloodMoonSpecialSpawns.ParsedTag(null, errorMessage == null ? "unknown parse error" : errorMessage);
      }

      boolean valid() {
         return this.compoundTag != null;
      }

      class_2487 compoundTag() {
         return this.compoundTag;
      }

      String errorMessage() {
         return this.errorMessage;
      }
   }
}
