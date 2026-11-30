package uk.co.extraspecialstudio.story;

import org.jetbrains.annotations.Nullable;

import java.util.List;

public record NoteDefinition(
        String id,
        String storyId,
        int order,
        String title,
        List<String> body,
        int weight,
        String source,
        @Nullable PlacementFilters filters
) {
    public NoteDefinition(String id, String storyId, int order, String title, List<String> body, int weight, String source) {
        this(id, storyId, order, title, body, weight, source, null);
    }
}
