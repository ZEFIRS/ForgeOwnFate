package com.bedrocksmaster.forgeownfate.fx.client;

import com.bedrocksmaster.forgeownfate.fx.AcmeEntityEffect;
import com.bedrocksmaster.forgeownfate.fx.network.AutoRotateMode;
import com.bedrocksmaster.forgeownfate.fx.network.StartFxS2CPacket;
import com.bedrocksmaster.forgeownfate.fx.network.StopFxS2CPacket;
import com.lowdragmc.photon.client.fx.EntityEffect;
import com.lowdragmc.photon.client.fx.FX;
import com.lowdragmc.photon.client.fx.FXHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Клиентская сторона маршалинга {@link com.bedrocksmaster.forgeownfate.fx.network.PhotonFxNetwork}.
 *
 * <p>Этот класс — единственное место в моде, где после рефактора
 * грузится Photon-API ({@link FX}, {@link FXHelper}, {@link EntityEffect}).
 * Поэтому он жёстко помечен {@link OnlyIn}({@link Dist#CLIENT}) и не должен
 * никогда вызываться из общего кода — только через {@code DistExecutor} в
 * хендлерах пакетов.</p>
 */
@OnlyIn(Dist.CLIENT)
public final class ClientPhotonFxHandler {

    private ClientPhotonFxHandler() {}

    public static void handleStart(StartFxS2CPacket msg) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) return;

        Entity entity = level.getEntity(msg.getEntityId());
        if (entity == null) return;

        FX fx = FXHelper.getFX(msg.getFxLocation());
        if (fx == null) return;

        EntityEffect.AutoRotate autoRotate = mapAutoRotate(AutoRotateMode.byOrdinal(msg.getAutoRotateOrdinal()));
        AcmeEntityEffect.start(entity, fx, autoRotate);
    }

    public static void handleStop(StopFxS2CPacket msg) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) return;

        Entity entity = level.getEntity(msg.getEntityId());
        if (entity == null) return;

        FX fx = FXHelper.getFX(msg.getFxLocation());
        if (fx == null) {
            // FX уже не загрузить (например, после clearCache). Ключ нам всё равно
            // нужен только для lookup'a в TRACKED, поэтому используем ResourceLocation.
            AcmeEntityEffect.stop(entity, msg.getFxLocation(), msg.isForce());
            return;
        }

        AcmeEntityEffect.stop(entity, fx, msg.isForce());
    }

    private static EntityEffect.AutoRotate mapAutoRotate(AutoRotateMode mode) {
        return switch (mode) {
            case FORWARD -> EntityEffect.AutoRotate.FORWARD;
            case LOOK -> EntityEffect.AutoRotate.LOOK;
            case XROT -> EntityEffect.AutoRotate.XROT;
            case NONE -> EntityEffect.AutoRotate.NONE;
        };
    }
}
