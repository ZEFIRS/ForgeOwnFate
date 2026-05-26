package com.bedrocksmaster.forgeownfate.fx.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * S2C-пакет: остановить Photon-FX, ранее запущенный
 * {@link StartFxS2CPacket}, по той же паре (entityId, fxLocation).
 */
public final class StopFxS2CPacket {

    private final int entityId;
    private final ResourceLocation fxLocation;
    private final boolean force;

    public StopFxS2CPacket(int entityId, ResourceLocation fxLocation, boolean force) {
        this.entityId = entityId;
        this.fxLocation = fxLocation;
        this.force = force;
    }

    public int getEntityId() {
        return entityId;
    }

    public ResourceLocation getFxLocation() {
        return fxLocation;
    }

    public boolean isForce() {
        return force;
    }

    public static void encode(StopFxS2CPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.entityId);
        buf.writeResourceLocation(msg.fxLocation);
        buf.writeBoolean(msg.force);
    }

    public static StopFxS2CPacket decode(FriendlyByteBuf buf) {
        int entityId = buf.readVarInt();
        ResourceLocation fxLocation = buf.readResourceLocation();
        boolean force = buf.readBoolean();
        return new StopFxS2CPacket(entityId, fxLocation, force);
    }

    public static void handle(StopFxS2CPacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                        com.bedrocksmaster.forgeownfate.fx.client.ClientPhotonFxHandler.handleStop(msg)
                )
        );
        context.setPacketHandled(true);
    }
}
