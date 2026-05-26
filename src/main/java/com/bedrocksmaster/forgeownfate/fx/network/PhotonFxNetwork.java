package com.bedrocksmaster.forgeownfate.fx.network;

import com.bedrocksmaster.forgeownfate.common.FateConstants;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * Сетевой канал и серверный фасад для управления Photon-FX.
 *
 * <p>Серверу запрещено напрямую трогать Photon (его API client-only,
 * {@code FXHelper.getFX} зовёт {@code Minecraft.getInstance()}).
 * Поэтому сервер шлёт {@link StartFxS2CPacket}/{@link StopFxS2CPacket}
 * наблюдателям сущности, а вся работа с {@code EntityEffect} выполняется
 * на клиентском треде в {@code ClientPhotonFxHandler}.</p>
 */
public final class PhotonFxNetwork {

    private static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(FateConstants.MOD_ID, "photon_fx"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static boolean registered = false;

    private PhotonFxNetwork() {}

    public static void register() {
        if (registered) return;
        registered = true;

        int id = 0;
        CHANNEL.registerMessage(
                id++,
                StartFxS2CPacket.class,
                StartFxS2CPacket::encode,
                StartFxS2CPacket::decode,
                StartFxS2CPacket::handle
        );
        CHANNEL.registerMessage(
                id++,
                StopFxS2CPacket.class,
                StopFxS2CPacket::encode,
                StopFxS2CPacket::decode,
                StopFxS2CPacket::handle
        );
    }

    /**
     * Запустить FX на игроке. Пакет уйдёт самому игроку и всем,
     * кто его сейчас отслеживает (видит) — чтобы окружающие тоже видели эффект.
     */
    public static void startFor(ServerPlayer player, ResourceLocation fxLocation, AutoRotateMode autoRotate) {
        StartFxS2CPacket packet = new StartFxS2CPacket(player.getId(), fxLocation, autoRotate);
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), packet);
    }

    /**
     * Остановить FX на сущности (мягко).
     */
    public static void stopFor(ServerPlayer player, ResourceLocation fxLocation) {
        stopFor(player, fxLocation, false);
    }

    /**
     * Остановить FX на сущности.
     *
     * @param force {@code true} — мгновенный обрыв; {@code false} — эмиттер
     *              перестаёт выпускать новые частицы, уже живые догорают.
     */
    public static void stopFor(ServerPlayer player, ResourceLocation fxLocation, boolean force) {
        StopFxS2CPacket packet = new StopFxS2CPacket(player.getId(), fxLocation, force);
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), packet);
    }

    /**
     * Универсальный вариант, если нужно отправить FX на произвольную сущность,
     * а не только на игрока.
     */
    public static void startForEntity(Entity entity, ResourceLocation fxLocation, AutoRotateMode autoRotate) {
        StartFxS2CPacket packet = new StartFxS2CPacket(entity.getId(), fxLocation, autoRotate);
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> entity), packet);
    }

    public static void stopForEntity(Entity entity, ResourceLocation fxLocation, boolean force) {
        StopFxS2CPacket packet = new StopFxS2CPacket(entity.getId(), fxLocation, force);
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> entity), packet);
    }
}
