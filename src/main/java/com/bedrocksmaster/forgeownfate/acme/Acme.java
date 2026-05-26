package com.bedrocksmaster.forgeownfate.acme;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.UUID;

public interface Acme {
    String id(); // имя в команде
    default int duration() {
        return 20 * 180;
    }; // тики
    UUID HEALTH_UUID =
            UUID.fromString("c3a6f6e1-3c4e-4b7b-9b5f-135456779001");
    UUID DAMAGE_UUID =
            UUID.fromString("d06e0001-0001-4000-a000-000000000702");

    ResourceLocation DMG_ATTR = ResourceLocation.fromNamespaceAndPath("arrogantskills", "global_damage");

    /**
     * Ключ группы для музыкальных тем способностей Acme. Все Acme-темы
     * используют его при вызове {@code PlaySound.playForNearby(... groupKey)},
     * чтобы независимо от конкретного {@code soundId} играл только последний
     * активированный трек у общих слушателей (правило «последний победил»).
     */
    String MUSIC_GROUP = "acme_music";

    default void mainStart(ServerPlayer player){
        var hpattr = player.getAttribute(Attributes.MAX_HEALTH);
        var dmgattr = ForgeRegistries.ATTRIBUTES.getValue(DMG_ATTR);

        if (hpattr != null) {
            hpattr.addTransientModifier(new AttributeModifier(
                    HEALTH_UUID, "human_health", 5, AttributeModifier.Operation.MULTIPLY_TOTAL));
        }

        if (dmgattr != null) {
            AttributeInstance inst = player.getAttribute(dmgattr);
            if (inst != null) {
                inst.addTransientModifier(new AttributeModifier(
                        DAMAGE_UUID, "human_damage", 2, AttributeModifier.Operation.ADDITION));
            }
        }

        player.setHealth(player.getMaxHealth());

        MinecraftServer server = player.getServer();
        if (server != null) {
            server.getCommands().performPrefixedCommand(
                    server.createCommandSourceStack()
                            .withEntity(player)
                            .withPosition(player.position())
                            .withLevel(player.serverLevel())
                            .withSuppressedOutput(),
                    "be add 1000 " + player.getGameProfile().getName()
            );
        }

//------------Start---------------
        onStart(player);
    }

    default void mainEnd(ServerPlayer player){
        var hpattr = player.getAttribute(Attributes.MAX_HEALTH);
        var dmgattr = ForgeRegistries.ATTRIBUTES.getValue(DMG_ATTR);

        if (hpattr != null) {
            hpattr.removeModifier(HEALTH_UUID);
        }

        if (dmgattr != null) {
            AttributeInstance inst = player.getAttribute(dmgattr);
            if (inst != null && inst.getModifier(DAMAGE_UUID) != null) inst.removeModifier(DAMAGE_UUID);
        }

//------------End---------------
        onEnd(player);
    }

    void onStart(ServerPlayer player);
    void onTick(ServerPlayer player);
    void onEnd(ServerPlayer player);
}
