package uk.co.extraspecialstudio.story;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Optional drop filters for a story ({@code story.json}) or individual note ({@code part_N.json}).
 * Empty lists mean unrestricted, preserving 100% backwards compatibility.
 */
public record StoryFilters(
        List<String> dimensions,
        List<String> biomes,
        List<String> lootTables,
        List<String> requiredStories
) {
    public static final StoryFilters EMPTY = new StoryFilters(List.of(), List.of(), List.of(), List.of());

    public StoryFilters {
        dimensions = sanitize(dimensions);
        biomes = sanitize(biomes);
        lootTables = sanitize(lootTables);
        requiredStories = sanitize(requiredStories);
    }

    public boolean isEmpty() {
        return dimensions.isEmpty()
                && biomes.isEmpty()
                && lootTables.isEmpty()
                && requiredStories.isEmpty();
    }

    public boolean matches(
            ServerPlayer player,
            @Nullable LootDropContext context,
            StoryRegistrySnapshot snapshot,
            Map<String, Integer> maxPartByStory,
            Set<String> discovered
    ) {
        if (isEmpty()) {
            return true;
        }

        ServerLevel level = context != null && context.level() != null ? context.level() : player.serverLevel();
        BlockPos pos = context != null && context.pos() != null ? context.pos() : player.blockPosition();
        ResourceLocation lootTable = context != null ? context.lootTable() : null;

        if (!dimensions.isEmpty()) {
            String dimId = level.dimension().location().toString();
            if (!matchesAnyPattern(dimensions, dimId)) {
                return false;
            }
        }

        if (!biomes.isEmpty()) {
            Holder<Biome> biomeHolder = level.getBiome(pos);
            if (!matchesAnyBiome(biomes, biomeHolder)) {
                return false;
            }
        }

        if (!lootTables.isEmpty()) {
            if (lootTable == null || !matchesAnyPattern(lootTables, lootTable.toString())) {
                return false;
            }
        }

        if (!requiredStories.isEmpty()) {
            for (String requiredId : requiredStories) {
                if (!isStoryCompleted(player, requiredId, snapshot, maxPartByStory, discovered)) {
                    return false;
                }
            }
        }

        return true;
    }

    public String summary() {
        List<String> parts = new ArrayList<>();
        if (!dimensions.isEmpty()) {
            parts.add("dims=" + dimensions);
        }
        if (!biomes.isEmpty()) {
            parts.add("biomes=" + biomes);
        }
        if (!lootTables.isEmpty()) {
            parts.add("loot=" + lootTables);
        }
        if (!requiredStories.isEmpty()) {
            parts.add("req=" + requiredStories);
        }
        return String.join(", ", parts);
    }

    static boolean isStoryCompleted(
            ServerPlayer player,
            String storyId,
            StoryRegistrySnapshot snapshot,
            Map<String, Integer> maxPartByStory,
            Set<String> discovered
    ) {
        if (!snapshot.storiesById().containsKey(storyId)) {
            return false;
        }
        int maxPart = maxPartByStory.getOrDefault(storyId, 0);
        if (maxPart <= 0) {
            return true;
        }
        if (PlayerStoryData.getProgressionLevel(player, storyId) > maxPart) {
            return true;
        }
        boolean foundAnyNote = false;
        for (NoteDefinition note : snapshot.notesById().values()) {
            if (storyId.equals(note.storyId())) {
                foundAnyNote = true;
                if (!discovered.contains(note.id())) {
                    return false;
                }
            }
        }
        return foundAnyNote;
    }

    private static boolean matchesAnyBiome(List<String> entries, Holder<Biome> biomeHolder) {
        String biomeId = biomeHolder.unwrapKey().map(key -> key.location().toString()).orElse(null);
        for (String entry : entries) {
            if (entry.startsWith("#")) {
                ResourceLocation tagId = ResourceLocation.tryParse(entry.substring(1));
                if (tagId != null && biomeHolder.is(TagKey.create(Registries.BIOME, tagId))) {
                    return true;
                }
            } else if (biomeId != null && matchesPattern(entry, biomeId)) {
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
     * Case-insensitive glob matcher supporting {@code *} wildcards.
     */
    static boolean matchesPattern(String pattern, String value) {
        String p = pattern.toLowerCase(Locale.ROOT);
        String v = value.toLowerCase(Locale.ROOT);
        if (p.indexOf('*') < 0) {
            return p.equals(v);
        }
        return wildcardMatch(p, v);
    }

    private static boolean wildcardMatch(String pattern, String text) {
        int pIdx = 0;
        int tIdx = 0;
        int starIdx = -1;
        int matchIdx = 0;
        while (tIdx < text.length()) {
            if (pIdx < pattern.length() && pattern.charAt(pIdx) == text.charAt(tIdx)) {
                pIdx++;
                tIdx++;
            } else if (pIdx < pattern.length() && pattern.charAt(pIdx) == '*') {
                starIdx = pIdx;
                matchIdx = tIdx;
                pIdx++;
            } else if (starIdx != -1) {
                pIdx = starIdx + 1;
                matchIdx++;
                tIdx = matchIdx;
            } else {
                return false;
            }
        }
        while (pIdx < pattern.length() && pattern.charAt(pIdx) == '*') {
            pIdx++;
        }
        return pIdx == pattern.length();
    }

    private static List<String> sanitize(@Nullable List<String> raw) {
        if (raw == null || raw.isEmpty()) {
            return List.of();
        }
        List<String> cleaned = new ArrayList<>(raw.size());
        for (String entry : raw) {
            if (entry != null) {
                String trimmed = entry.trim();
                if (!trimmed.isEmpty()) {
                    cleaned.add(trimmed);
                }
            }
        }
        return cleaned.isEmpty() ? List.of() : List.copyOf(cleaned);
    }
}
