package uk.co.extraspecialstudio.story;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import org.jetbrains.annotations.Nullable;
import uk.co.extraspecialstudio.Config;
import uk.co.extraspecialstudio.Dead_letters;
import uk.co.extraspecialstudio.compat.StageCompat;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Evaluates effective placement filters for a note against a chest-open {@link DropContext}.
 */
public final class StoryDropFilters {
    private StoryDropFilters() {
    }

    public static boolean allows(
            ServerPlayer player,
            StoryDefinition story,
            NoteDefinition note,
            DropContext context,
            Map<String, Integer> maxPartByStory) {
        PlacementFilters filters = PlacementFilters.effective(story.filters(), note.filters());
        String reject = rejectReason(player, filters, context, maxPartByStory);
        if (reject != null) {
            if (Config.debugLogLootDecisions) {
                Dead_letters.LOGGER.info(
                        "Dead Letters filter reject story={} note={} reason={}",
                        story.id(), note.id(), reject);
            }
            return false;
        }
        return true;
    }

    @Nullable
    private static String rejectReason(
            ServerPlayer player,
            PlacementFilters filters,
            DropContext context,
            Map<String, Integer> maxPartByStory) {
        if (!filters.dimensions().isEmpty()
                && !matchesAnyPattern(filters.dimensions(), context.dimensionId())) {
            return "dimension:" + context.dimensionId();
        }
        if (!filters.biomes().isEmpty() && !biomeMatches(filters.biomes(), context.biome())) {
            return "biome";
        }
        if (filters.restrictsLootTables()) {
            ResourceLocation loot = context.lootTableId();
            if (loot == null) {
                return "loot_table:unknown";
            }
            if (!matchesAnyPattern(filters.lootTables(), loot.toString())) {
                return "loot_table:" + loot;
            }
        }
        if (!filters.requiredStories().isEmpty()) {
            for (String required : filters.requiredStories()) {
                int max = Math.max(1, maxPartByStory.getOrDefault(required, 1));
                int progression = PlayerStoryData.getProgressionLevel(player, required);
                if (progression <= max) {
                    return "required_story:" + required;
                }
            }
        }
        if (filters.restrictsStages() && !StageCompat.playerHasAllStages(player, filters.requiredStages())) {
            return "required_stages";
        }
        return null;
    }

    private static boolean biomeMatches(List<String> patterns, @Nullable Holder<Biome> biome) {
        if (biome == null) {
            return false;
        }
        ResourceLocation biomeId = biome.unwrapKey().map(k -> k.location()).orElse(null);
        for (String pattern : patterns) {
            if (pattern.startsWith("#")) {
                ResourceLocation tagId = ResourceLocation.tryParse(pattern.substring(1));
                if (tagId != null && biome.is(TagKey.create(Registries.BIOME, tagId))) {
                    return true;
                }
            } else if (biomeId != null && matchesPattern(pattern, biomeId.toString())) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchesAnyPattern(List<String> patterns, String value) {
        for (String pattern : patterns) {
            if (matchesPattern(pattern, value)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Case-insensitive glob matcher. Supports {@code *} wildcards (e.g. {@code ad_astra:*},
     * {@code minecraft:chests/bastion_*}).
     */
    static boolean matchesPattern(String pattern, String value) {
        if (pattern == null || value == null) {
            return false;
        }
        String p = pattern.toLowerCase(Locale.ROOT);
        String v = value.toLowerCase(Locale.ROOT);
        if (p.indexOf('*') < 0) {
            return p.equals(v);
        }
        return wildcardMatch(p, v);
    }

    /** Multi-{@code *} wildcard match on already-lowercased strings. */
    static boolean wildcardMatch(String pattern, String text) {
        int pIdx = 0;
        int tIdx = 0;
        int starIdx = -1;
        int matchIdx = 0;
        while (tIdx < text.length()) {
            if (pIdx < pattern.length() && pattern.charAt(pIdx) == text.charAt(tIdx)) {
                pIdx++;
                tIdx++;
            } else if (pIdx < pattern.length() && pattern.charAt(pIdx) == '*') {
                starIdx = pIdx++;
                matchIdx = tIdx;
            } else if (starIdx >= 0) {
                pIdx = starIdx + 1;
                tIdx = ++matchIdx;
            } else {
                return false;
            }
        }
        while (pIdx < pattern.length() && pattern.charAt(pIdx) == '*') {
            pIdx++;
        }
        return pIdx == pattern.length();
    }
}
