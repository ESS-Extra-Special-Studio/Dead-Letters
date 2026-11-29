package uk.co.extraspecialstudio.story;

import java.util.List;

public record NoteDefinition(
        String id,
        String storyId,
        int order,
        String title,
        List<String> body,
        int weight,
        String source,
        StoryFilters filters
) {
    public NoteDefinition {
        filters = filters == null ? StoryFilters.EMPTY : filters;
    }

    public NoteDefinition(String id, String storyId, int order, String title, List<String> body, int weight, String source) {
        this(id, storyId, order, title, body, weight, source, StoryFilters.EMPTY);
    }
}
