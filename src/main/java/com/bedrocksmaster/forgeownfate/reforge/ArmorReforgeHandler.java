package com.bedrocksmaster.forgeownfate.reforge;

import com.bedrocksmaster.forgeownfate.common.FateConstants;
import com.mojang.logging.LogUtils;

import io.github.edwinmindcraft.apoli.api.component.IPowerContainer;
import io.github.edwinmindcraft.apoli.api.configuration.NoConfiguration;
import io.github.edwinmindcraft.apoli.api.power.configuration.ConfiguredPower;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

/**
 * Applies a random weighted reforge to any armor the player crafts while the
 * custom {@link ArmorReforgePower} is active on them.
 *
 * Activation is driven by the power's own {@code condition} field (set in the
 * JSON data), which apoli evaluates via {@link ArmorReforgePower#isActive}.
 * This replaces the earlier attempts to read the {@code armorer_resource}
 * directly — sub-power resources inside {@code origins:multiple} aren't
 * reliably reachable from plain Java, but apoli's own condition evaluator
 * handles them correctly.
 *
 * Works with any armor item (vanilla or modded) because the check uses
 * {@code instanceof ArmorItem}.
 */
@Mod.EventBusSubscriber(modid = FateConstants.MOD_ID)
public final class ArmorReforgeHandler {

    private static final String NBT_ROOT = FateConstants.MOD_ID;
    private static final String NBT_REFORGE = "reforge";

    private static final Logger LOGGER = LogUtils.getLogger();

    private ArmorReforgeHandler() {}

    @SubscribeEvent
    public static void onCraft(PlayerEvent.ItemCraftedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        ItemStack stack = event.getCrafting();
        if (stack.isEmpty()) return;
        if (!(stack.getItem() instanceof ArmorItem armor)) return;
        if (isReforged(stack)) return;

        if (!hasActiveReforgePower(player)) {
            LOGGER.debug("ArmorReforgeHandler: {} crafted {} — reforge power inactive",
                    player.getScoreboardName(), stack.getItem());
            return;
        }

        EquipmentSlot slot = armor.getEquipmentSlot();
        if (slot == null) return;

        Reforge chosen = pick(player.getRandom());
        if (chosen == null) {
            markReforged(stack, "dud");
            LOGGER.debug("ArmorReforgeHandler: {} -> dud reforge on {}",
                    player.getScoreboardName(), stack.getItem());
            return;
        }

        applyReforge(stack, chosen, slot);
        LOGGER.debug("ArmorReforgeHandler: {} -> applied '{}' to {} (slot={})",
                player.getScoreboardName(), chosen.id(), stack.getItem(), slot.getName());
    }

    /**
     * Returns true iff the player's apoli container has at least one instance
     * of our custom reforge power whose condition passes.
     */
    private static boolean hasActiveReforgePower(ServerPlayer player) {
        ArmorReforgePower factory = ForgeOwnFatePowers.ARMOR_REFORGE.get();
        return IPowerContainer.get(player).map(container -> {
            List<Holder<ConfiguredPower<NoConfiguration, ArmorReforgePower>>> powers =
                    container.getPowers(factory, h -> true);
            for (Holder<ConfiguredPower<NoConfiguration, ArmorReforgePower>> holder : powers) {
                ConfiguredPower<NoConfiguration, ArmorReforgePower> power = holder.value();
                if (power.getFactory().isActive(power, player)) return true;
            }
            return false;
        }).orElse(false);
    }

    private static Reforge pick(RandomSource rng) {
        int roll = rng.nextInt(ArmorReforges.totalWeight());
        for (Reforge r : ArmorReforges.POOL) {
            if (roll < r.weight()) return r;
            roll -= r.weight();
        }
        return null;
    }

    private static void applyReforge(ItemStack stack, Reforge r, EquipmentSlot slot) {
        UUID uuid = UUID.nameUUIDFromBytes(
                (FateConstants.MOD_ID + ":" + r.id() + ":" + slot.getName())
                        .getBytes(StandardCharsets.UTF_8));

        AttributeModifier modifier = new AttributeModifier(
                uuid,
                FateConstants.MOD_ID + ":reforge." + r.id(),
                r.amount(),
                r.operation());
        stack.addAttributeModifier(r.attribute(), modifier, slot);

        appendLore(stack,
                Component.translatable(r.nameKey())
                        .withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD));
        appendLore(stack,
                Component.translatable(r.descKey())
                        .withStyle(ChatFormatting.GREEN, ChatFormatting.ITALIC));

        markReforged(stack, r.id());
    }

    private static void appendLore(ItemStack stack, MutableComponent line) {
        CompoundTag display = stack.getOrCreateTagElement(ItemStack.TAG_DISPLAY);
        ListTag lore = display.getList(ItemStack.TAG_LORE, Tag.TAG_STRING);
        lore.add(StringTag.valueOf(Component.Serializer.toJson(line)));
        display.put(ItemStack.TAG_LORE, lore);
    }

    private static void markReforged(ItemStack stack, String reforgeId) {
        CompoundTag root = stack.getOrCreateTagElement(NBT_ROOT);
        root.putString(NBT_REFORGE, reforgeId);
    }

    private static boolean isReforged(ItemStack stack) {
        CompoundTag root = stack.getTagElement(NBT_ROOT);
        return root != null && root.contains(NBT_REFORGE);
    }
}
