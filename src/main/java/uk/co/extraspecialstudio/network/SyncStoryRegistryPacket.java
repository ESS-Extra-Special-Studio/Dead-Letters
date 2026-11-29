package uk.co.extraspecialstudio.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import uk.co.extraspecialstudio.Dead_letters;
import uk.co.extraspecialstudio.story.NoteDefinition;
import uk.co.extraspecialstudio.story.StoryDefinition;
import uk.co.extraspecialstudio.story.StoryFilters;
import uk.co.extraspecialstudio.story.StoryRegistry;
import uk.co.extraspecialstudio.story.StoryRegistrySnapshot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Dedicated-server clients never run datapack reload listeners for Dead Letters stories.
 * Sync the full registry so item names, note screens, and scrapbook text resolve.
 */
public record SyncStoryRegistryPacket(
        Map<String, StoryDefinition> storiesById,
        Map<String, NoteDefinition> notesById
) implements CustomPacketPayload {
    public static final Type<SyncStoryRegistryPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Dead_letters.MODID, "sync_story_registry"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SyncStoryRegistryPacket> STREAM_CODEC =
            StreamCodec.of(SyncStoryRegistryPacket::encode, SyncStoryRegistryPacket::decode);

    public static SyncStoryRegistryPacket fromSnapshot(StoryRegistrySnapshot snapshot) {
        return new SyncStoryRegistryPacket(snapshot.storiesById(), snapshot.notesById());
    }

    private static void encode(RegistryFriendlyByteBuf buffer, SyncStoryRegistryPacket packet) {
        buffer.writeVarInt(packet.storiesById.size());
        for (StoryDefinition story : packet.storiesById.values()) {
            buffer.writeUtf(story.id());
            buffer.writeUtf(story.name());
            buffer.writeVarInt(story.maxOrder());
            buffer.writeVarInt(story.weight());
            buffer.writeBoolean(story.textureSlot() != null);
            if (story.textureSlot() != null) {
                buffer.writeVarInt(story.textureSlot());
            }
            buffer.writeBoolean(story.pageTexture() != null);
            if (story.pageTexture() != null) {
                buffer.writeUtf(story.pageTexture());
            }
            buffer.writeBoolean(story.pageTextureLined() != null);
            if (story.pageTextureLined() != null) {
                buffer.writeBoolean(story.pageTextureLined());
            }
            buffer.writeUtf(story.source() == null ? "" : story.source());
            writeFilters(buffer, story.filters());
        }

        buffer.writeVarInt(packet.notesById.size());
        for (NoteDefinition note : packet.notesById.values()) {
            buffer.writeUtf(note.id());
            buffer.writeUtf(note.storyId());
            buffer.writeVarInt(note.order());
            buffer.writeUtf(note.title());
            buffer.writeVarInt(note.weight());
            List<String> body = note.body() == null ? List.of() : note.body();
            buffer.writeVarInt(body.size());
            for (String line : body) {
                buffer.writeUtf(line == null ? "" : line);
            }
            buffer.writeUtf(note.source() == null ? "" : note.source());
            writeFilters(buffer, note.filters());
        }
    }

    private static SyncStoryRegistryPacket decode(RegistryFriendlyByteBuf buffer) {
        int storyCount = buffer.readVarInt();
        Map<String, StoryDefinition> stories = new LinkedHashMap<>(storyCount);
        for (int i = 0; i < storyCount; i++) {
            String id = buffer.readUtf();
            String name = buffer.readUtf();
            int maxOrder = buffer.readVarInt();
            int weight = buffer.readVarInt();
            Integer textureSlot = buffer.readBoolean() ? buffer.readVarInt() : null;
            String pageTexture = buffer.readBoolean() ? buffer.readUtf() : null;
            Boolean pageTextureLined = buffer.readBoolean() ? buffer.readBoolean() : null;
            String source = buffer.readUtf();
            StoryFilters filters = readFilters(buffer);
            stories.put(id, new StoryDefinition(id, name, maxOrder, weight, textureSlot, pageTexture, pageTextureLined, source, filters));
        }

        int noteCount = buffer.readVarInt();
        Map<String, NoteDefinition> notes = new LinkedHashMap<>(noteCount);
        for (int i = 0; i < noteCount; i++) {
            String id = buffer.readUtf();
            String storyId = buffer.readUtf();
            int order = buffer.readVarInt();
            String title = buffer.readUtf();
            int weight = buffer.readVarInt();
            int bodyLines = buffer.readVarInt();
            List<String> body = new ArrayList<>(bodyLines);
            for (int line = 0; line < bodyLines; line++) {
                body.add(buffer.readUtf());
            }
            String source = buffer.readUtf();
            StoryFilters filters = readFilters(buffer);
            notes.put(id, new NoteDefinition(id, storyId, order, title, body, weight, source, filters));
        }
        return new SyncStoryRegistryPacket(stories, notes);
    }

    private static void writeFilters(RegistryFriendlyByteBuf buffer, StoryFilters filters) {
        StoryFilters f = filters == null ? StoryFilters.EMPTY : filters;
        writeStringList(buffer, f.dimensions());
        writeStringList(buffer, f.biomes());
        writeStringList(buffer, f.lootTables());
        writeStringList(buffer, f.requiredStories());
    }

    private static StoryFilters readFilters(RegistryFriendlyByteBuf buffer) {
        List<String> dimensions = readStringList(buffer);
        List<String> biomes = readStringList(buffer);
        List<String> lootTables = readStringList(buffer);
        List<String> requiredStories = readStringList(buffer);
        if (dimensions.isEmpty() && biomes.isEmpty() && lootTables.isEmpty() && requiredStories.isEmpty()) {
            return StoryFilters.EMPTY;
        }
        return new StoryFilters(dimensions, biomes, lootTables, requiredStories);
    }

    private static void writeStringList(RegistryFriendlyByteBuf buffer, List<String> list) {
        buffer.writeVarInt(list.size());
        for (String item : list) {
            buffer.writeUtf(item == null ? "" : item);
        }
    }

    private static List<String> readStringList(RegistryFriendlyByteBuf buffer) {
        int count = buffer.readVarInt();
        if (count <= 0) {
            return List.of();
        }
        List<String> out = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            out.add(buffer.readUtf());
        }
        return out;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncStoryRegistryPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist == Dist.CLIENT) {
                StoryRegistry.replace(new StoryRegistrySnapshot(packet.storiesById(), packet.notesById()));
            }
        });
    }
}
