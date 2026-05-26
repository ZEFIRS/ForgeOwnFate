package com.bedrocksmaster.forgeownfate.integration.ironspells;

import io.redspace.ironsspellbooks.api.magic.MagicData;
import net.minecraft.server.level.ServerPlayer;

import java.lang.reflect.Method;
import java.util.Map;

/**
 * Thin helper around Iron's Spells'n Spellbooks internals.
 *
 * Iron's Spells ships two flavours of its jar via Maven: a small
 * {@code -api} jar exposing only the {@code io.redspace.ironsspellbooks.api.*}
 * surface, and the full mod jar. Gradle's dependency resolution picks the
 * {@code -api} flavour for compile, so types under
 * {@code io.redspace.ironsspellbooks.capabilities.*} — including
 * {@link #PLAYER_COOLDOWNS_CLASS PlayerCooldowns} — can't be referenced
 * directly from Java source here.
 *
 * At runtime the full mod jar is always loaded (because the mod is actually
 * installed), so we reach {@code PlayerCooldowns} reflectively and mirror
 * exactly what iron spells' own {@code ClearCooldownCommand} does:
 * {@code clearCooldowns()} followed by {@code syncToPlayer(ServerPlayer)}.
 *
 * Callers must guard invocations with {@code ModList.isLoaded("irons_spellbooks")}
 * so the JVM never tries to link {@link MagicData} when the mod is missing.
 */
public final class IronSpellsIntegration {

    public static final String MOD_ID = "irons_spellbooks";

    private static final String PLAYER_COOLDOWNS_CLASS =
            "io.redspace.ironsspellbooks.capabilities.magic.PlayerCooldowns";

    // Lazy-resolved reflective handles into capabilities.magic.PlayerCooldowns.
    private static volatile Method GET_PLAYER_COOLDOWNS;
    private static volatile Method GET_SPELL_COOLDOWNS;
    private static volatile Method CLEAR_COOLDOWNS;
    private static volatile Method SYNC_TO_PLAYER;

    private IronSpellsIntegration() {}

    /**
     * Clears every active spell cooldown for the given player and pushes the
     * update to their client. Mirrors iron spells' own
     * {@code ClearCooldownCommand} so the behaviour is identical to
     * {@code /spellbooks cooldowns clear}.
     *
     * @return number of cooldowns that were cleared
     * @throws ReflectiveOperationException if the iron spells runtime layout
     *         has changed in an incompatible way
     */
    public static int clearAllCooldowns(ServerPlayer player) throws ReflectiveOperationException {
        MagicData magicData = MagicData.getPlayerMagicData(player);
        if (magicData == null) return 0;

        ensureReflectiveHandles();

        Object cooldowns = GET_PLAYER_COOLDOWNS.invoke(magicData);
        if (cooldowns == null) return 0;

        Object rawMap = GET_SPELL_COOLDOWNS.invoke(cooldowns);
        int cleared = (rawMap instanceof Map<?, ?> map) ? map.size() : 0;

        CLEAR_COOLDOWNS.invoke(cooldowns);
        SYNC_TO_PLAYER.invoke(cooldowns, player);

        return cleared;
    }

    private static void ensureReflectiveHandles() throws ReflectiveOperationException {
        if (GET_PLAYER_COOLDOWNS != null) return;
        synchronized (IronSpellsIntegration.class) {
            if (GET_PLAYER_COOLDOWNS != null) return;

            Method getCooldowns = MagicData.class.getDeclaredMethod("getPlayerCooldowns");
            getCooldowns.setAccessible(true);
            Class<?> playerCooldownsClass = getCooldowns.getReturnType();

            if (!PLAYER_COOLDOWNS_CLASS.equals(playerCooldownsClass.getName())) {
                throw new ReflectiveOperationException(
                        "Unexpected MagicData#getPlayerCooldowns() return type: "
                                + playerCooldownsClass.getName()
                                + " (expected " + PLAYER_COOLDOWNS_CLASS + ")");
            }

            Method getSpellCooldowns = playerCooldownsClass.getDeclaredMethod("getSpellCooldowns");
            Method clearCooldowns = playerCooldownsClass.getDeclaredMethod("clearCooldowns");
            Method syncToPlayer = playerCooldownsClass.getDeclaredMethod("syncToPlayer", ServerPlayer.class);

            getSpellCooldowns.setAccessible(true);
            clearCooldowns.setAccessible(true);
            syncToPlayer.setAccessible(true);

            GET_SPELL_COOLDOWNS = getSpellCooldowns;
            CLEAR_COOLDOWNS = clearCooldowns;
            SYNC_TO_PLAYER = syncToPlayer;
            // Publish GET_PLAYER_COOLDOWNS last so other threads observe a
            // fully initialised set of handles under the double-checked lock.
            GET_PLAYER_COOLDOWNS = getCooldowns;
        }
    }
}
