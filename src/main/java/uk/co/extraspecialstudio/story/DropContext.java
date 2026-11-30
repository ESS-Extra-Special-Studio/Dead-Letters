package uk.co.extraspecialstudio.story;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import org.jetbrains.annotations.Nullable;
import uk.co.extraspecialstudio.loot.LootrInventorySupport;

/**
 * Server-side chest-open context for placement filters.
 */
public record DropContext(
        String dimensionId,
        @Nullable BlockPos chestPos,
        @Nullable Holder<Biome> biome,
        @Nullable ResourceLocation lootTableId
) {
    public static DropContext fromChestOpen(ServerPlayer player, Container chestInventory) {
        ServerLevel level = (ServerLevel) player.level();
        String dim = level.dimension().location().toString();
        BlockPos pos = resolvePos(player, chestInventory);
        Holder<Biome> biome = pos != null ? level.getBiome(pos) : null;
        ResourceLocation lootTable = resolveLootTable(level, pos, chestInventory);
        return new DropContext(dim, pos, biome, lootTable);
    }

    @Nullable
    private static BlockPos resolvePos(ServerPlayer player, Container chestInventory) {
        BlockPos lootrPos = LootrInventorySupport.resolveLootrBlockPos(chestInventory);
        if (lootrPos != null) {
            return lootrPos;
        }
        BlockPos pending = PlayerStoryData.peekChestOpenInteraction(
                player, player.level().dimension(), player.level().getGameTime());
        if (pending != null) {
            return pending;
        }
        if (chestInventory instanceof BlockEntity be) {
            return be.getBlockPos();
        }
        return null;
    }

    @Nullable
    private static ResourceLocation resolveLootTable(
            ServerLevel level, @Nullable BlockPos pos, Container chestInventory) {
        if (pos != null) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be != null) {
                ResourceLocation stamped = LootrInventorySupport.readLiaisonLootTableStamp(be);
                if (stamped != null) {
                    return stamped;
                }
                if (be instanceof RandomizableContainerBlockEntity rcb) {
                    ResourceLocation table = LootrInventorySupport.reflectLootTable(rcb);
                    if (table != null) {
                        return table;
                    }
                }
            }
        }
        ResourceLocation fromLootrInfo = LootrInventorySupport.resolveLootrLootTable(chestInventory);
        if (fromLootrInfo != null) {
            return fromLootrInfo;
        }
        return LootrInventorySupport.reflectLootTable(chestInventory);
    }
}
