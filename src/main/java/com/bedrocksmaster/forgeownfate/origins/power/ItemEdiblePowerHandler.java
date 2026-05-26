package com.bedrocksmaster.forgeownfate.origins.power;

import com.bedrocksmaster.forgeownfate.common.FateConstants;
import com.bedrocksmaster.forgeownfate.reforge.ForgeOwnFatePowers;
import io.github.edwinmindcraft.apoli.api.component.IPowerContainer;
import io.github.edwinmindcraft.apoli.api.power.configuration.ConfiguredPower;
import io.github.edwinmindcraft.apoli.api.power.configuration.ConfiguredEntityAction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

/**
 * Runtime handler for {@link ItemEdiblePower}.
 *
 * If player has this power and right-clicks with configured item in hand,
 * item is consumed and entity_action is executed.
 */
@Mod.EventBusSubscriber(modid = FateConstants.MOD_ID)
public final class ItemEdiblePowerHandler {

    private ItemEdiblePowerHandler() {}

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        InteractionHand hand = event.getHand();
        ItemStack stack = player.getItemInHand(hand);
        if (stack.isEmpty()) return;

        List<Holder<ConfiguredPower<ItemEdiblePower.Configuration, ItemEdiblePower>>> powers =
                IPowerContainer.get(player)
                        .map(container -> container.getPowers(ForgeOwnFatePowers.ITEM_EDIBLE.get(), h -> true))
                        .orElse(List.of());
        if (powers.isEmpty()) return;

        for (Holder<ConfiguredPower<ItemEdiblePower.Configuration, ItemEdiblePower>> holder : powers) {
            ConfiguredPower<ItemEdiblePower.Configuration, ItemEdiblePower> configured = holder.value();
            ItemEdiblePower.Configuration cfg = configured.getConfiguration();
            Item configuredItem = ForgeRegistries.ITEMS.getValue(cfg.item());
            if (configuredItem == null) continue;
            if (stack.getItem() != configuredItem) continue;
            if (!configured.getFactory().isActive(configured, player)) continue;

            event.setCanceled(true);

            // Consume exactly one item from used hand.
            stack.shrink(1);
            player.swing(hand, true);
            player.getCooldowns().addCooldown(configuredItem, 4);

            ConfiguredEntityAction.execute(cfg.entityAction(), player);
            return;
        }
    }
}
