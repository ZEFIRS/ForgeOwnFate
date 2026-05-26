package com.bedrocksmaster.forgeownfate.functions;

import com.bedrocksmaster.forgeownfate.common.FateConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Воспроизведение и адресная остановка звуков для всех игроков в заданном
 * радиусе от источника.
 *
 * <p>В отличие от ванильного {@code Level#playSound}, здесь радиус задаётся
 * явно и не привязан к громкости (volume у ванилы ещё и масштабирует дистанцию,
 * что нам тут не нужно — хотим тихий звук, слышный далеко).</p>
 *
 * <p>Под капотом — единственный {@link ClientboundSoundPacket}, который
 * рассылается выбранным слушателям. UUID-ы получивших запоминаются, чтобы
 * {@link #stopForNearby} мог адресно отправить {@link ClientboundStopSoundPacket}
 * именно им — даже если источник за это время сместился, и они уже выпали бы
 * из текущего радиуса.</p>
 */
@Mod.EventBusSubscriber(modid = FateConstants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PlaySound {

    /**
     * source UUID → soundId → данные активного воспроизведения.
     * Серверная структура; чистится в {@link #onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent)}
     * и при каждом {@link #stopForNearby}.
     */
    private static final Map<UUID, Map<ResourceLocation, ActiveSound>> ACTIVE = new HashMap<>();

    private PlaySound() {}

    /**
     * Информация об одном активном звуке от конкретного источника.
     * Хранит категорию (нужна для адресного {@link ClientboundStopSoundPacket}
     * со «своим» {@code soundId}) и опциональный ключ группы — внутри одной
     * группы действует правило «последний победил», даже если конкретные
     * {@code soundId} разные (например, разные музыкальные темы Acme).
     */
    private static final class ActiveSound {
        final SoundSource category;
        @Nullable final String groupKey;
        final Set<UUID> listeners = new HashSet<>();

        ActiveSound(SoundSource category, @Nullable String groupKey) {
            this.category = category;
            this.groupKey = groupKey;
        }
    }

    /**
     * @param source   игрок, от позиции которого исходит звук
     * @param sound    звуковое событие
     * @param category категория звука
     * @param radius   максимальная дистанция (в блоках), на которой будет слышен звук
     * @param volume   громкость
     * @param pitch    высота тона
     */
    public static void playForNearby(ServerPlayer source,
                                     SoundEvent sound,
                                     SoundSource category,
                                     double radius,
                                     float volume,
                                     float pitch) {
        playForNearby(source, sound, category, radius, volume, pitch, null);
    }

    /**
     * Вариант с ключом группы. Если {@code groupKey != null} — перед стартом
     * нового звука у его слушателей будет погашен любой активный звук в той же
     * группе, запущенный другими источниками через {@code playForNearby}.
     * Подавление работает поверх любых {@code soundId}: разные звуки одной
     * группы (например, разные музыкальные темы Acme) тоже не накладываются.
     * Для каждого старого источника шлётся стоп с его собственным
     * {@code soundId} и категорией — иначе ванильный
     * {@link ClientboundStopSoundPacket} (который глушит по id+category)
     * не попал бы в нужный трек.
     *
     * <p>Слушатели «отнимаются» из таблицы старого источника, поэтому когда тот
     * вызовет {@link #stopForNearby}, отнятым уже не будет отправлен лишний стоп —
     * к тому моменту они слушают новый трек, и стоп старого источника не
     * оборвал бы новый.</p>
     *
     * @param groupKey произвольный идентификатор группы; {@code null} —
     *                 подавление выключено, накладывать можно как угодно
     */
    public static void playForNearby(ServerPlayer source,
                                     SoundEvent sound,
                                     SoundSource category,
                                     double radius,
                                     float volume,
                                     float pitch,
                                     @Nullable String groupKey) {
        Level level = source.level();
        double sx = source.getX();
        double sy = source.getY();
        double sz = source.getZ();
        double r2 = radius * radius;
        UUID sourceUuid = source.getUUID();
        ResourceLocation soundId = sound.getLocation();
        PlayerList playerList = level.getServer().getPlayerList();

        ClientboundSoundPacket playPacket = new ClientboundSoundPacket(
                BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound),
                category,
                sx, sy, sz,
                volume, pitch,
                level.getRandom().nextLong()
        );

        Set<UUID> listeners = new HashSet<>();
        List<ServerPlayer> listenerPlayers = new ArrayList<>();
        for (ServerPlayer p : playerList.getPlayers()) {
            if (p.level() != level) continue;
            double dx = p.getX() - sx;
            double dy = p.getY() - sy;
            double dz = p.getZ() - sz;
            if (dx * dx + dy * dy + dz * dz <= r2) {
                listeners.add(p.getUUID());
                listenerPlayers.add(p);
            }
        }

        if (listeners.isEmpty()) return;

        if (groupKey != null) {
            suppressOverlappingGroup(sourceUuid, groupKey, listeners, playerList);
        }

        for (ServerPlayer p : listenerPlayers) {
            p.connection.send(playPacket);
        }

        ActiveSound active = new ActiveSound(category, groupKey);
        active.listeners.addAll(listeners);
        ACTIVE.computeIfAbsent(sourceUuid, k -> new HashMap<>())
                .put(soundId, active);
    }

    /**
     * Для каждого «нового» слушателя, который сейчас числится в {@link #ACTIVE}
     * у любого другого источника как слушатель звука с тем же {@code groupKey}:
     * убирает его оттуда и шлёт {@link ClientboundStopSoundPacket} с
     * {@code soundId} и {@code category} того старого звука. Сам новый источник
     * пропускается. Чистит опустевшие записи.
     */
    private static void suppressOverlappingGroup(UUID newSourceUuid,
                                                 String groupKey,
                                                 Set<UUID> newListeners,
                                                 PlayerList playerList) {
        Iterator<Map.Entry<UUID, Map<ResourceLocation, ActiveSound>>> srcIter = ACTIVE.entrySet().iterator();
        while (srcIter.hasNext()) {
            Map.Entry<UUID, Map<ResourceLocation, ActiveSound>> srcEntry = srcIter.next();
            if (srcEntry.getKey().equals(newSourceUuid)) continue;

            Map<ResourceLocation, ActiveSound> bySound = srcEntry.getValue();
            Iterator<Map.Entry<ResourceLocation, ActiveSound>> soundIter = bySound.entrySet().iterator();
            while (soundIter.hasNext()) {
                Map.Entry<ResourceLocation, ActiveSound> soundEntry = soundIter.next();
                ActiveSound active = soundEntry.getValue();
                if (!groupKey.equals(active.groupKey)) continue;

                ClientboundStopSoundPacket stopPacket =
                        new ClientboundStopSoundPacket(soundEntry.getKey(), active.category);

                Iterator<UUID> listenerIter = active.listeners.iterator();
                while (listenerIter.hasNext()) {
                    UUID uuid = listenerIter.next();
                    if (!newListeners.contains(uuid)) continue;
                    listenerIter.remove();
                    ServerPlayer p = playerList.getPlayer(uuid);
                    if (p != null) {
                        p.connection.send(stopPacket);
                    }
                }

                if (active.listeners.isEmpty()) {
                    soundIter.remove();
                }
            }

            if (bySound.isEmpty()) {
                srcIter.remove();
            }
        }
    }

    /**
     * Останавливает воспроизведение конкретного звука у тех игроков, которым
     * этот звук был ранее запущен через {@link #playForNearby}.
     *
     * <p>Если запись о слушателях по какой-то причине отсутствует
     * (например, перезагрузка сервера произошла между play и stop), —
     * fallback'ом отправляем стоп всем игрокам в радиусе от источника.
     * Для уже не играющего звука пакет ничего не делает, это безопасно.</p>
     *
     * @param source   игрок-источник
     * @param sound    звуковое событие, которое нужно остановить
     * @param category категория звука (та же, что использовалась в {@link #playForNearby})
     * @param radius   радиус для fallback-броадкаста, если трекинг утрачен
     */
    public static void stopForNearby(ServerPlayer source,
                                     SoundEvent sound,
                                     SoundSource category,
                                     double radius) {
        ResourceLocation soundId = sound.getLocation();
        ClientboundStopSoundPacket packet = new ClientboundStopSoundPacket(soundId, category);

        Map<ResourceLocation, ActiveSound> bySource = ACTIVE.get(source.getUUID());
        ActiveSound active = bySource == null ? null : bySource.remove(soundId);
        if (bySource != null && bySource.isEmpty()) {
            ACTIVE.remove(source.getUUID());
        }

        if (active != null && !active.listeners.isEmpty()) {
            PlayerList list = source.getServer().getPlayerList();
            for (UUID uuid : active.listeners) {
                ServerPlayer p = list.getPlayer(uuid);
                if (p != null) {
                    p.connection.send(packet);
                }
            }
            return;
        }

        Level level = source.level();
        level.getServer().getPlayerList().broadcast(
                null,
                source.getX(), source.getY(), source.getZ(),
                radius,
                level.dimension(),
                packet
        );
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        ACTIVE.remove(event.getEntity().getUUID());
    }
}
