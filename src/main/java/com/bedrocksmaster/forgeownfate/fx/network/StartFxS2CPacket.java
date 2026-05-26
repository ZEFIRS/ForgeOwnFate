package com.bedrocksmaster.forgeownfate.fx.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * S2C-пакет: запустить Photon-FX на сущности с указанным id.
 *
 * <p>Сервер шлёт ResourceLocation FX и ordinal {@link AutoRotateMode} —
 * клиент сам поднимает {@code FX} через {@code FXHelper.getFX(...)} и
 * создаёт {@code EntityEffect}, потому что вся работа с Photon должна
 * происходить на клиентском треде.</p>
 */
public final class StartFxS2CPacket {

    private final int entityId;
    private final ResourceLocation fxLocation;
    private final int autoRotateOrdinal;

    public StartFxS2CPacket(int entityId, ResourceLocation fxLocation, AutoRotateMode autoRotate) {
        this(entityId, fxLocation, autoRotate.ordinal());
    }

    private StartFxS2CPacket(int entityId, ResourceLocation fxLocation, int autoRotateOrdinal) {
        this.entityId = entityId;
        this.fxLocation = fxLocation;
        this.autoRotateOrdinal = autoRotateOrdinal;
    }

    public int getEntityId() {
        return entityId;
    }

    public ResourceLocation getFxLocation() {
        return fxLocation;
    }

    public int getAutoRotateOrdinal() {
        return autoRotateOrdinal;
    }

    public static void encode(StartFxS2CPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.entityId);
        buf.writeResourceLocation(msg.fxLocation);
        buf.writeByte(msg.autoRotateOrdinal);
    }

    public static StartFxS2CPacket decode(FriendlyByteBuf buf) {
        int entityId = buf.readVarInt();
        ResourceLocation fxLocation = buf.readResourceLocation();
        int autoRotate = buf.readByte();
        return new StartFxS2CPacket(entityId, fxLocation, autoRotate);
    }

    public static void handle(StartFxS2CPacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                        com.bedrocksmaster.forgeownfate.fx.client.ClientPhotonFxHandler.handleStart(msg)
                )
        );
        context.setPacketHandled(true);
    }
}
