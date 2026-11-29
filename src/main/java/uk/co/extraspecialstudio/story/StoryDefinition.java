package uk.co.extraspecialstudio.story;

import org.jetbrains.annotations.Nullable;

public record StoryDefinition(
        String id,
        String name,
        int maxOrder,
        int weight,
        @Nullable Integer textureSlot,
        @Nullable String pageTexture,
        @Nullable Boolean pageTextureLined,
        String source,
        StoryFilters filters
) {
    public StoryDefinition {
        filters = filters == null ? StoryFilters.EMPTY : filters;
    }

    public StoryDefinition(
            String id,
            String name,
            int maxOrder,
            int weight,
            @Nullable Integer textureSlot,
            @Nullable String pageTexture,
            @Nullable Boolean pageTextureLined,
            String source
    ) {
        this(id, name, maxOrder, weight, textureSlot, pageTexture, pageTextureLined, source, StoryFilters.EMPTY);
    }
}
