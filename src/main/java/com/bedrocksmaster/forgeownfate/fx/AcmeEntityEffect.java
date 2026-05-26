package com.bedrocksmaster.forgeownfate.fx;

import com.bedrocksmaster.forgeownfate.common.FateConstants;
import com.lowdragmc.photon.client.fx.EntityEffect;
import com.lowdragmc.photon.client.fx.FX;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Менеджер жизненного цикла Photon-эффектов на клиенте.
 *
 * <p>Запускать/останавливать эффект напрямую из этого класса нужно только из
 * клиентского треда — этот класс никогда не должен дёргаться из общего/серверного
 * кода. Точка входа из общего кода — {@code PhotonFxNetwork}: сервер шлёт пакет,
 * клиентский {@code ClientPhotonFxHandler} в {@code DistExecutor.unsafeRunWhenOn}
 * уже на клиентском треде вызывает {@link #start} / {@link #stop}.</p>
 *
 * <p>Хранит запущенные {@link EntityEffect} по ключу
 * (UUID сущности, {@link ResourceLocation} FX-а), чтобы можно было остановить
 * именно тот эффект, который запустил Acme, не затрагивая прочие активные
 * системы частиц на этом игроке/мобе.</p>
 */
@Mod.EventBusSubscriber(modid = FateConstants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class AcmeEntityEffect {

    private static final Map<UUID, Map<ResourceLocation, EntityEffect>> TRACKED = new HashMap<>();

    private AcmeEntityEffect() {}

    /**
     * Запускает эффект на сущности и берёт его под управление.
     * Если для этой пары (entity, fx) уже был отслеживаемый эффект,
     * он будет принудительно снят перед запуском нового.
     *
     * @return созданный {@link EntityEffect}
     */
    public static EntityEffect start(Entity entity, FX fx, EntityEffect.AutoRotate autoRotate) {
        ResourceLocation key = fx.getFxLocation();

        Map<ResourceLocation, EntityEffect> map = TRACKED.get(entity.getUUID());
        if (map != null && map.containsKey(key)) {
            stop(entity, key, true);
        }

        EntityEffect effect = new EntityEffect(fx, entity.level(), entity, autoRotate);
        effect.start();

        TRACKED.computeIfAbsent(entity.getUUID(), k -> new HashMap<>()).put(key, effect);
        return effect;
    }

    /**
     * Останавливает эффект с указанным FX, давая частицам естественно догореть.
     */
    public static void stop(Entity entity, FX fx) {
        stop(entity, fx.getFxLocation(), false);
    }

    /**
     * Останавливает эффект с указанным FX.
     *
     * @param force {@code true} — мгновенное удаление частиц,
     *              {@code false} — эмиттер прекращает выпуск, уже живые
     *              частицы доигрывают свой жизненный цикл.
     */
    public static void stop(Entity entity, FX fx, boolean force) {
        stop(entity, fx.getFxLocation(), force);
    }

    /**
     * Перегрузка для случая, когда сам {@link FX}-объект уже недоступен
     * (например, после {@code FXHelper.clearCache()}). Ключ во внутренней
     * таблице — это всё равно {@link ResourceLocation}, так что снять с
     * учёта запись можно и без живой ссылки на FX.
     */
    public static void stop(Entity entity, ResourceLocation fxLocation, boolean force) {
        Map<ResourceLocation, EntityEffect> map = TRACKED.get(entity.getUUID());
        if (map == null) return;

        EntityEffect effect = map.remove(fxLocation);
        if (map.isEmpty()) TRACKED.remove(entity.getUUID());
        if (effect == null) return;

        destroy(entity, effect, force);
    }

    /**
     * Останавливает все эффекты, запущенные через менеджер для данной сущности.
     */
    public static void stopAll(Entity entity) {
        Map<ResourceLocation, EntityEffect> map = TRACKED.remove(entity.getUUID());
        if (map == null) return;

        for (EntityEffect effect : map.values()) {
            destroy(entity, effect, false);
        }
    }

    /**
     * Возвращает отслеживаемый эффект, если он есть.
     */
    @Nullable
    public static EntityEffect get(Entity entity, FX fx) {
        Map<ResourceLocation, EntityEffect> map = TRACKED.get(entity.getUUID());
        return map == null ? null : map.get(fx.getFxLocation());
    }

    private static void destroy(Entity entity, EntityEffect effect, boolean force) {
        var runtime = effect.getRuntime();
        if (runtime != null) {
            runtime.destroy(force);
        }

        var cacheList = EntityEffect.CACHE.get(entity);
        if (cacheList != null) {
            cacheList.remove(effect);
            if (cacheList.isEmpty()) {
                EntityEffect.CACHE.remove(entity);
            }
        }
    }

    /**
     * Сбрасывает всю таблицу при выходе клиента с сервера, чтобы не тащить
     * мёртвые ссылки на старый {@code Entity}/{@code Level} в следующую сессию.
     */
    @SubscribeEvent
    public static void onClientLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        TRACKED.clear();
    }

    /**
     * Снимает все трекаемые эффекты с сущности, когда она удаляется из
     * клиентского уровня (другой игрок вышел, мы вышли из чанка и т.п.).
     * Без этого хендлера на клиенте оставались бы висячие записи в TRACKED
     * для всех когда-либо отгоравших чужих эффектов.
     */
    @SubscribeEvent
    public static void onEntityLeaveLevel(EntityLeaveLevelEvent event) {
        Entity entity = event.getEntity();
        if (TRACKED.containsKey(entity.getUUID())) {
            stopAll(entity);
        }
    }
}
