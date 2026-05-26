package com.bedrocksmaster.forgeownfate.fx.network;

/**
 * Серверо-безопасное зеркало {@code EntityEffect.AutoRotate}.
 *
 * <p>Транспортируется по сети как {@code byte}-ordinal. Клиентский
 * хендлер маппит его в реальное значение Photon-енума.</p>
 *
 * <p>Порядок констант ДОЛЖЕН совпадать с
 * {@code com.lowdragmc.photon.client.fx.EntityEffect.AutoRotate}.</p>
 */
public enum AutoRotateMode {
    NONE,
    FORWARD,
    LOOK,
    XROT;

    private static final AutoRotateMode[] VALUES = values();

    public static AutoRotateMode byOrdinal(int ordinal) {
        if (ordinal < 0 || ordinal >= VALUES.length) return NONE;
        return VALUES[ordinal];
    }
}
