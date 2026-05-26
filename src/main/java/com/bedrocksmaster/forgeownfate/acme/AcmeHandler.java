package com.bedrocksmaster.forgeownfate.acme;

import com.bedrocksmaster.forgeownfate.common.FateConstants;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = FateConstants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class AcmeHandler {

    public static void start(ServerPlayer player, Acme acme) {
        var data = player.getPersistentData();

        if (data.contains("acme_id")) return;

        data.putString("acme_id", acme.id());
        data.putInt("acme_ticks", acme.duration());

        acme.mainStart(player);
    }

    public static void tick(ServerPlayer player) {
        // Не тикаем Acme на мёртвом игроке. В норме clear(...) отрабатывает
        // через LivingDeathEvent, но если кто-то на более низком приоритете
        // отменил смерть после нашего хендлера — это последняя страховка от
        // вызова onTick на «трупе».
        if (!player.isAlive()) return;

        var data = player.getPersistentData();
        if (!data.contains("acme_id")) return;

        Acme acme = AcmeRegistry.get(data.getString("acme_id"));
        if (acme == null) {
            data.remove("acme_id");
            return;
        }

        acme.onTick(player);

        int ticks = data.getInt("acme_ticks") - 1;
        if (ticks <= 0) {
            acme.mainEnd(player);
            data.remove("acme_id");
            data.remove("acme_ticks");
        } else {
            data.putInt("acme_ticks", ticks);
        }
    }
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (event.player instanceof ServerPlayer sp) {
            AcmeHandler.tick(sp);
        }
    }

    /**
     * Снимает Acme при смерти игрока. Низкий приоритет — чтобы дать другим
     * модам шанс отменить событие первее (если кто-то воскрешает);
     * {@code receiveCanceled=false} (по умолчанию) гарантирует, что мы
     * не сработаем, если смерть всё-таки отменили.
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            clear(sp);
        }
    }

    /**
     * Снимает Acme при выходе игрока. Атрибутные модификаторы добавляются как
     * {@code addTransientModifier(...)} — они не сохраняются в NBT и теряются при
     * релогине, тогда как {@code acme_id}/{@code acme_ticks} в persistentData
     * сохраняются. Без этого хендлера игрок зашёл бы обратно с висящим
     * {@code acme_id}, но без баффов и без FX/звука, и {@code /acme add} был бы
     * заблокирован проверкой в {@link #start}.
     */
    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            clear(sp);
        }
    }

    public static void clear(ServerPlayer player) {
        var data = player.getPersistentData();

        if (!data.contains("acme_id")) return;

        Acme acme =
                AcmeRegistry.get(data.getString("acme_id"));

        if (acme != null) {
            acme.mainEnd(player);
        }

        data.remove("acme_id");
        data.remove("acme_ticks");
    }

}

