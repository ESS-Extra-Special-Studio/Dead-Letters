package uk.co.extraspecialstudio.story;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

/**
 * Context about where a loot chest is being opened when rolling Dead Letters notes.
 */
public record LootDropContext(
        @Nullable ServerLevel level,
        @Nullable BlockPos pos,
        @Nullable ResourceLocation lootTable
) {
    public static LootDropContext fromPlayer(ServerPlayer player) {
        return new LootDropContext(player.serverLevel(), player.blockPosition(), null);
    }
}
