package com.bedrocksmaster.forgeownfate.acme.acmes;

import com.bedrocksmaster.forgeownfate.ModSounds;
import com.bedrocksmaster.forgeownfate.acme.Acme;
import com.bedrocksmaster.forgeownfate.acme.AcmeParticles;
import com.bedrocksmaster.forgeownfate.functions.PlaySound;
import com.bedrocksmaster.forgeownfate.fx.network.AutoRotateMode;
import com.bedrocksmaster.forgeownfate.fx.network.PhotonFxNetwork;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.UUID;

import static com.bedrocksmaster.forgeownfate.fx.PhotonFXRegistrator.ACMEFX_HUMAN;

public class Human implements Acme {

    private static final ResourceLocation ATTR_BODYENERGY_REGEN =
            ResourceLocation.fromNamespaceAndPath("bodyenergy", "regen_rate");
    private static final ResourceLocation ATTR_PARCOOL_STAMINA_RECOVERY =
            ResourceLocation.fromNamespaceAndPath("parcool", "stamina_recovery");
    private static final ResourceLocation ATTR_EPICFIGHT_STAMINA_REGEN =
            ResourceLocation.fromNamespaceAndPath("epicfight", "stamina_regen");

    private static final UUID MOD_BODYENERGY_REGEN =
            UUID.fromString("3c1e9a0b-1f2a-4b7c-8d0e-1a2b3c4d5e6f");
    private static final UUID MOD_PARCOOL_STAMINA =
            UUID.fromString("3c1e9a0b-1f2a-4b7c-8d0e-1a2b3c4d5e70");
    private static final UUID MOD_EPICFIGHT_STAMINA =
            UUID.fromString("3c1e9a0b-1f2a-4b7c-8d0e-1a2b3c4d5e71");

    @Override
    public String id() {
        return "human";
    }

    @Override
    public void onStart(ServerPlayer player) {
        addHumanModifier(player, ATTR_BODYENERGY_REGEN, MOD_BODYENERGY_REGEN, "acme_human_bodyenergy_regen", 5.0);
        addHumanModifier(player, ATTR_PARCOOL_STAMINA_RECOVERY, MOD_PARCOOL_STAMINA, "acme_human_parcool_stamina", 20.0);
        addHumanModifier(player, ATTR_EPICFIGHT_STAMINA_REGEN, MOD_EPICFIGHT_STAMINA, "acme_human_epicfight_stamina", 1.0);

        MinecraftServer server = player.getServer();
        if (server != null) {
            server.getCommands().performPrefixedCommand(
                    server.createCommandSourceStack()
                            .withEntity(player)
                            .withPosition(player.position())
                            .withLevel(player.serverLevel())
                            .withSuppressedOutput(),
                    "execute run resource change @s forgeownfate:race/human/resolve 15"
            );
        }

        PlaySound.playForNearby(player,
                ModSounds.ACME_HUMAN.get(),
                SoundSource.PLAYERS,
                128, 0.8f, 1.0f,
                Acme.MUSIC_GROUP);

        PhotonFxNetwork.startFor(player, ACMEFX_HUMAN, AutoRotateMode.NONE);
    }

    @Override
    public void onTick(ServerPlayer player) {
        AcmeParticles.spawn(player);

    }

    @Override
    public void onEnd(ServerPlayer player) {
        removeHumanModifier(player, ATTR_BODYENERGY_REGEN, MOD_BODYENERGY_REGEN);
        removeHumanModifier(player, ATTR_PARCOOL_STAMINA_RECOVERY, MOD_PARCOOL_STAMINA);
        removeHumanModifier(player, ATTR_EPICFIGHT_STAMINA_REGEN, MOD_EPICFIGHT_STAMINA);

        PhotonFxNetwork.stopFor(player, ACMEFX_HUMAN);

        PlaySound.stopForNearby(player,
                ModSounds.ACME_HUMAN.get(),
                SoundSource.PLAYERS,
                128);

    }

    private static void addHumanModifier(ServerPlayer player,
                                        ResourceLocation attributeId,
                                        UUID modifierId,
                                        String name,
                                        double amount) {
        var attr = ForgeRegistries.ATTRIBUTES.getValue(attributeId);
        if (attr == null) return;
        AttributeInstance inst = player.getAttribute(attr);
        if (inst == null) return;
        inst.addTransientModifier(new AttributeModifier(
                modifierId, name, amount, AttributeModifier.Operation.ADDITION));
    }

    private static void removeHumanModifier(ServerPlayer player, ResourceLocation attributeId, UUID modifierId) {
        var attr = ForgeRegistries.ATTRIBUTES.getValue(attributeId);
        if (attr == null) return;
        AttributeInstance inst = player.getAttribute(attr);
        if (inst == null) return;
        if (inst.getModifier(modifierId) != null) {
            inst.removeModifier(modifierId);
        }
    }

}
