package uk.co.extraspecialstudio.story;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Optional placement / unlock filters for stories and notes.
 * Stories: missing keys → empty lists (unrestricted).
 * Notes: missing keys inherit from the parent story; present keys (even {@code []}) override.
 */
public final class PlacementFilters {
    public static final PlacementFilters EMPTY = new PlacementFilters(
            List.of(), List.of(), List.of(), List.of(), List.of(),
            false, false, false, false, false);

    private final List<String> dimensions;
    private final List<String> biomes;
    private final List<String> lootTables;
    private final List<String> requiredStories;
    private final List<String> requiredStages;
    private final boolean hasDimensions;
    private final boolean hasBiomes;
    private final boolean hasLootTables;
    private final boolean hasRequiredStories;
    private final boolean hasRequiredStages;

    private PlacementFilters(
            List<String> dimensions,
            List<String> biomes,
            List<String> lootTables,
            List<String> requiredStories,
            List<String> requiredStages,
            boolean hasDimensions,
            boolean hasBiomes,
            boolean hasLootTables,
            boolean hasRequiredStories,
            boolean hasRequiredStages) {
        this.dimensions = dimensions;
        this.biomes = biomes;
        this.lootTables = lootTables;
        this.requiredStories = requiredStories;
        this.requiredStages = requiredStages;
        this.hasDimensions = hasDimensions;
        this.hasBiomes = hasBiomes;
        this.hasLootTables = hasLootTables;
        this.hasRequiredStories = hasRequiredStories;
        this.hasRequiredStages = hasRequiredStages;
    }

    public List<String> dimensions() {
        return dimensions;
    }

    public List<String> biomes() {
        return biomes;
    }

    public List<String> lootTables() {
        return lootTables;
    }

    public List<String> requiredStories() {
        return requiredStories;
    }

    public List<String> requiredStages() {
        return requiredStages;
    }

    public boolean hasDimensions() {
        return hasDimensions;
    }

    public boolean hasBiomes() {
        return hasBiomes;
    }

    public boolean hasLootTables() {
        return hasLootTables;
    }

    public boolean hasRequiredStories() {
        return hasRequiredStories;
    }

    public boolean hasRequiredStages() {
        return hasRequiredStages;
    }

    /** Rebuild from network sync (integrated SP client replace must keep filter data). */
    public static PlacementFilters fromNetwork(
            List<String> dimensions,
            List<String> biomes,
            List<String> lootTables,
            List<String> requiredStories,
            List<String> requiredStages,
            boolean hasDimensions,
            boolean hasBiomes,
            boolean hasLootTables,
            boolean hasRequiredStories,
            boolean hasRequiredStages) {
        return new PlacementFilters(
                dimensions == null ? List.of() : List.copyOf(dimensions),
                biomes == null ? List.of() : List.copyOf(biomes),
                lootTables == null ? List.of() : List.copyOf(lootTables),
                requiredStories == null ? List.of() : List.copyOf(requiredStories),
                requiredStages == null ? List.of() : List.copyOf(requiredStages),
                hasDimensions, hasBiomes, hasLootTables, hasRequiredStories, hasRequiredStages);
    }

    /** True when this filter set requires a known loot table id to match. */
    public boolean restrictsLootTables() {
        return !lootTables.isEmpty();
    }

    public boolean restrictsStages() {
        return !requiredStages.isEmpty();
    }

    public static PlacementFilters parseStory(JsonObject json) {
        return parse(json, false);
    }

    public static PlacementFilters parseNoteOverrides(JsonObject json) {
        return parse(json, true);
    }

    private static PlacementFilters parse(JsonObject json, boolean inheritWhenAbsent) {
        ParsedList dims = readList(json, "dimensions", inheritWhenAbsent);
        ParsedList biomes = readList(json, "biomes", inheritWhenAbsent);
        ParsedList loot = readList(json, "loot_tables", inheritWhenAbsent);
        ParsedList stories = readList(json, "required_stories", inheritWhenAbsent);
        ParsedList stages = readList(json, "required_stages", inheritWhenAbsent);
        return new PlacementFilters(
                dims.values, biomes.values, loot.values, stories.values, stages.values,
                dims.present, biomes.present, loot.present, stories.present, stages.present);
    }

    public static PlacementFilters effective(@Nullable PlacementFilters story, @Nullable PlacementFilters note) {
        PlacementFilters base = story == null ? EMPTY : story;
        if (note == null) {
            return base;
        }
        return new PlacementFilters(
                note.hasDimensions ? note.dimensions : base.dimensions,
                note.hasBiomes ? note.biomes : base.biomes,
                note.hasLootTables ? note.lootTables : base.lootTables,
                note.hasRequiredStories ? note.requiredStories : base.requiredStories,
                note.hasRequiredStages ? note.requiredStages : base.requiredStages,
                note.hasDimensions || base.hasDimensions,
                note.hasBiomes || base.hasBiomes,
                note.hasLootTables || base.hasLootTables,
                note.hasRequiredStories || base.hasRequiredStories,
                note.hasRequiredStages || base.hasRequiredStages);
    }

    private static ParsedList readList(JsonObject json, String key, boolean inheritWhenAbsent) {
        if (!json.has(key)) {
            return inheritWhenAbsent
                    ? new ParsedList(false, List.of())
                    : new ParsedList(true, List.of());
        }
        JsonElement el = json.get(key);
        if (!el.isJsonArray()) {
            return new ParsedList(true, List.of());
        }
        JsonArray array = el.getAsJsonArray();
        List<String> out = new ArrayList<>(array.size());
        for (JsonElement item : array) {
            if (item.isJsonPrimitive()) {
                String s = item.getAsString().trim();
                if (!s.isEmpty()) {
                    out.add(s);
                }
            }
        }
        return new ParsedList(true, Collections.unmodifiableList(out));
    }

    private record ParsedList(boolean present, List<String> values) {
    }
}
