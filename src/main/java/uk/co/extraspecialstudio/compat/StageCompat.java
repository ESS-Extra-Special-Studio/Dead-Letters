package uk.co.extraspecialstudio.compat;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.fml.ModList;
import uk.co.extraspecialstudio.Dead_letters;

import java.lang.reflect.Method;
import java.util.List;

/**
 * Soft optional GameStages / AStages checks. No compile dependency.
 * If {@code required_stages} is non-empty and neither mod is present (or the check fails),
 * the note is excluded (fail closed).
 */
public final class StageCompat {
    private static final String GAMESTAGES = "gamestages";
    private static final String ASTAGES = "astages";

    private static Boolean gamestagesPresent;
    private static Boolean astagesPresent;
    private static Method gameStageHasStage;
    private static Method aStagesHasStage;
    private static boolean loggedMissingApi;

    private StageCompat() {
    }

    public static boolean playerHasAllStages(ServerPlayer player, List<String> stages) {
        if (stages == null || stages.isEmpty()) {
            return true;
        }
        if (!isGameStagesPresent() && !isAStagesPresent()) {
            return false;
        }
        for (String stage : stages) {
            if (!hasStage(player, stage)) {
                return false;
            }
        }
        return true;
    }

    private static boolean hasStage(ServerPlayer player, String stage) {
        if (isGameStagesPresent() && invokeGameStages(player, stage)) {
            return true;
        }
        return isAStagesPresent() && invokeAStages(player, stage);
    }

    private static boolean isGameStagesPresent() {
        if (gamestagesPresent == null) {
            gamestagesPresent = ModList.get().isLoaded(GAMESTAGES);
        }
        return gamestagesPresent;
    }

    private static boolean isAStagesPresent() {
        if (astagesPresent == null) {
            astagesPresent = ModList.get().isLoaded(ASTAGES);
        }
        return astagesPresent;
    }

    private static boolean invokeGameStages(ServerPlayer player, String stage) {
        try {
            if (gameStageHasStage == null) {
                Class<?> helper = Class.forName("net.darkhax.gamestages.GameStageHelper");
                gameStageHasStage = helper.getMethod("hasStage", Player.class, String.class);
            }
            Object result = gameStageHasStage.invoke(null, player, stage);
            return result instanceof Boolean b && b;
        } catch (ReflectiveOperationException | LinkageError e) {
            logApiOnce("GameStages", e);
            return false;
        }
    }

    private static boolean invokeAStages(ServerPlayer player, String stage) {
        try {
            if (aStagesHasStage == null) {
                Class<?> helper = Class.forName("com.alessandro.astages.util.AStagesUtil");
                try {
                    aStagesHasStage = helper.getMethod("hasStage", Player.class, String.class);
                } catch (NoSuchMethodException missing) {
                    aStagesHasStage = helper.getMethod("playerHasStage", Player.class, String.class);
                }
            }
            Object result = aStagesHasStage.invoke(null, player, stage);
            return result instanceof Boolean b && b;
        } catch (ReflectiveOperationException | LinkageError e) {
            logApiOnce("AStages", e);
            return false;
        }
    }

    private static void logApiOnce(String mod, Throwable t) {
        if (!loggedMissingApi) {
            loggedMissingApi = true;
            Dead_letters.LOGGER.warn("Dead Letters: soft {} stage check unavailable ({})", mod, t.toString());
        }
    }
}
