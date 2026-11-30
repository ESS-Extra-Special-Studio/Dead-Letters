package uk.co.extraspecialstudio.loot;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.UUID;

/**
 * Lootr stores opened loot in per-player inventories, not in the {@link ChestBlockEntity} item list.
 * Detect that case without a compile-time dependency on Lootr.
 */
public final class LootrInventorySupport {
    private static final String LEGACY_SPECIAL_CHEST = "noobanidus.mods.lootr.data.SpecialChestInventory";
    private static final String LOOTR_INVENTORY = "noobanidus.mods.lootr.common.data.LootrInventory";
    private static final String ILOOTR_INVENTORY = "noobanidus.mods.lootr.common.api.data.inventory.ILootrInventory";

    /** Written by Lootr Liaison on container finalize; preferred loot-table source for filters. */
    public static final String LIAISON_LOOT_TABLE_KEY = "lootr_liaison:loot_table";

    private LootrInventorySupport() {
    }

    @Nullable
    public static ResourceLocation readLiaisonLootTableStamp(BlockEntity be) {
        CompoundTag tag = be.getPersistentData();
        if (!tag.contains(LIAISON_LOOT_TABLE_KEY)) {
            return null;
        }
        return ResourceLocation.tryParse(tag.getString(LIAISON_LOOT_TABLE_KEY));
    }

    @Nullable
    public static ResourceLocation reflectLootTable(Container container) {
        if (container == null) {
            return null;
        }
        for (String methodName : new String[] {"getLootTable", "getTable", "getLootTableId"}) {
            try {
                Method m = container.getClass().getMethod(methodName);
                Object result = m.invoke(container);
                if (result instanceof ResourceLocation rl) {
                    return rl;
                }
                if (result instanceof ResourceKey<?> key) {
                    return key.location();
                }
                if (result != null) {
                    ResourceLocation parsed = ResourceLocation.tryParse(result.toString());
                    if (parsed != null) {
                        return parsed;
                    }
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return null;
    }

    public static boolean isLootrModLoaded() {
        return ModList.get().isLoaded("lootr");
    }

    public static boolean isLootrSpecialChestInventory(Container container) {
        if (!isLootrModLoaded() || container == null) {
            return false;
        }
        String name = container.getClass().getName();
        if (LEGACY_SPECIAL_CHEST.equals(name) || LOOTR_INVENTORY.equals(name)) {
            return true;
        }
        for (Class<?> iface : container.getClass().getInterfaces()) {
            if (ILOOTR_INVENTORY.equals(iface.getName())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Stable key for per-player "already injected into this Lootr inventory" tracking.
     */
    public static String lootrContainerKey(ServerPlayer player, Container container) {
        String dim = player.level().dimension().location().toString();
        try {
            Object info = container.getClass().getMethod("getInfo").invoke(container);
            if (info != null) {
                Object posObj = info.getClass().getMethod("getInfoPos").invoke(info);
                if (posObj instanceof BlockPos pos) {
                    return dim + "|lootr:b:" + pos.getX() + "," + pos.getY() + "," + pos.getZ();
                }
                Object idObj = info.getClass().getMethod("getInfoUUID").invoke(info);
                if (idObj instanceof UUID id) {
                    return dim + "|lootr:t:" + id;
                }
            }
        } catch (ReflectiveOperationException ignored) {
        }
        try {
            Object posObj = container.getClass().getMethod("getPos").invoke(container);
            if (posObj instanceof BlockPos pos) {
                return dim + "|lootr:b:" + pos.getX() + "," + pos.getY() + "," + pos.getZ();
            }
            Object idObj = container.getClass().getMethod("getTileId").invoke(container);
            if (idObj instanceof UUID id) {
                return dim + "|lootr:t:" + id;
            }
        } catch (ReflectiveOperationException ignored) {
        }
        return dim + "|lootr:i:" + System.identityHashCode(container);
    }

    public static String vanillaOrUnknownContainerKey(ServerPlayer player, Container container) {
        String dim = player.level().dimension().location().toString();
        if (container instanceof BlockEntity be) {
            BlockPos pos = be.getBlockPos();
            return dim + "|b:" + pos.getX() + "," + pos.getY() + "," + pos.getZ();
        }
        BlockPos fromCompound = firstBlockPosInCompoundContainer(container);
        if (fromCompound != null) {
            return dim + "|b:" + fromCompound.getX() + "," + fromCompound.getY() + "," + fromCompound.getZ();
        }
        return dim + "|c:" + System.identityHashCode(container);
    }

    @Nullable
    public static BlockPos resolveLootrBlockPos(Container container) {
        if (!isLootrSpecialChestInventory(container)) {
            return null;
        }
        try {
            Object info = container.getClass().getMethod("getInfo").invoke(container);
            if (info != null) {
                Object posObj = info.getClass().getMethod("getInfoPos").invoke(info);
                if (posObj instanceof BlockPos pos) {
                    return pos;
                }
            }
        } catch (ReflectiveOperationException ignored) {
        }
        try {
            Object posObj = container.getClass().getMethod("getPos").invoke(container);
            if (posObj instanceof BlockPos pos) {
                return pos;
            }
        } catch (ReflectiveOperationException ignored) {
        }
        return null;
    }

    /**
     * Lootr inventory loot table via {@code ILootrInfo#getInfoLootTable} (no compile dep).
     * Prefer {@link #readLiaisonLootTableStamp} when present.
     */
    @Nullable
    public static ResourceLocation resolveLootrLootTable(Container container) {
        if (!isLootrSpecialChestInventory(container)) {
            return null;
        }
        try {
            Object info = container.getClass().getMethod("getInfo").invoke(container);
            if (info != null) {
                Object lootTableObj = info.getClass().getMethod("getInfoLootTable").invoke(info);
                if (lootTableObj instanceof ResourceKey<?> key) {
                    return key.location();
                }
                if (lootTableObj instanceof ResourceLocation rl) {
                    return rl;
                }
            }
        } catch (ReflectiveOperationException ignored) {
        }
        return null;
    }

    private static BlockPos firstBlockPosInCompoundContainer(Container container) {
        String name = container.getClass().getName();
        if (!name.equals("net.minecraft.world.CompoundContainer")
                && !name.equals("net.minecraft.world.inventory.CompoundContainer")) {
            return null;
        }
        for (Field field : container.getClass().getDeclaredFields()) {
            if (!Container.class.isAssignableFrom(field.getType())) {
                continue;
            }
            try {
                field.setAccessible(true);
                Object sub = field.get(container);
                if (sub instanceof ChestBlockEntity be) {
                    return be.getBlockPos();
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return null;
    }
}
