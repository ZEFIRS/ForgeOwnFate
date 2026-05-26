package com.bedrocksmaster.forgeownfate.piglin;

import com.bedrocksmaster.forgeownfate.common.FateConstants;
import com.bedrocksmaster.forgeownfate.reforge.ForgeOwnFatePowers;
import io.github.edwinmindcraft.apoli.api.component.IPowerContainer;
import io.github.edwinmindcraft.apoli.api.configuration.NoConfiguration;
import io.github.edwinmindcraft.apoli.api.power.configuration.ConfiguredPower;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Runtime logic for piglin "powerful dash":
 * - forward acceleration for 5 seconds (up to +500% speed)
 * - mob collision damage during dash
 * - block breaking on collision for blocks with hardness <= 20
 */
@Mod.EventBusSubscriber(modid = FateConstants.MOD_ID)
public final class PiglinPowerfulDashHandler {

    private static final int DASH_TICKS_MAX = 100; // 5 sec
    private static final double MAX_BONUS_MULTIPLIER = 5.0D; // +500%
    private static final double BREAK_HARDNESS_MAX = 20.0D;
    private static final int HIT_COOLDOWN_TICKS = 10;
    private static final int MAX_BLOCKS_BROKEN_PER_TICK = 24;

    private static final Map<UUID, Integer> DASH_PROGRESS = new ConcurrentHashMap<>();
    private static final Map<UUID, Map<Integer, Long>> LAST_HIT_TICK = new ConcurrentHashMap<>();

    private PiglinPowerfulDashHandler() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer player)) return;

        UUID playerId = player.getUUID();
        boolean active = hasActivePowerfulDash(player);

        if (!active) {
            DASH_PROGRESS.remove(playerId);
            LAST_HIT_TICK.remove(playerId);
            return;
        }

        int progress = DASH_PROGRESS.getOrDefault(playerId, -1);
        if (progress < 0) {
            // The dash should start from ground to avoid weird mid-air activation.
            if (!player.onGround()) {
                cancelDashResource(player);
                DASH_PROGRESS.remove(playerId);
                LAST_HIT_TICK.remove(playerId);
                return;
            }
            progress = 0;
        }

        applyForwardAcceleration(player, progress);
        damageCollidedMobs(player);
        breakCollidedBlocks(player);

        DASH_PROGRESS.put(playerId, Math.min(progress + 1, DASH_TICKS_MAX));
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID playerId = event.getEntity().getUUID();
        DASH_PROGRESS.remove(playerId);
        LAST_HIT_TICK.remove(playerId);
    }

    private static boolean hasActivePowerfulDash(ServerPlayer player) {
        PiglinPowerfulDashPower factory = ForgeOwnFatePowers.PIGLIN_POWERFUL_DASH.get();
        return IPowerContainer.get(player).map(container -> {
            List<Holder<ConfiguredPower<NoConfiguration, PiglinPowerfulDashPower>>> powers =
                    container.getPowers(factory, h -> true);
            for (Holder<ConfiguredPower<NoConfiguration, PiglinPowerfulDashPower>> holder : powers) {
                ConfiguredPower<NoConfiguration, PiglinPowerfulDashPower> power = holder.value();
                if (power.getFactory().isActive(power, player)) return true;
            }
            return false;
        }).orElse(false);
    }

    private static void applyForwardAcceleration(ServerPlayer player, int progressTicks) {
        double progress = Math.min(1.0D, progressTicks / (double) DASH_TICKS_MAX);
        double multiplier = 1.0D + (MAX_BONUS_MULTIPLIER * progress);

        Vec3 look = player.getLookAngle();
        Vec3 forward = new Vec3(look.x, 0.0D, look.z);
        if (forward.lengthSqr() < 1.0e-6D) return;
        forward = forward.normalize();

        double baseSpeed = Math.max(0.1D, player.getAttributeValue(Attributes.MOVEMENT_SPEED));
        double targetSpeed = baseSpeed * multiplier;

        Vec3 motion = player.getDeltaMovement();
        Vec3 currentHorizontal = new Vec3(motion.x, 0.0D, motion.z);
        Vec3 targetHorizontal = forward.scale(targetSpeed);
        double lerpFactor = 0.15D + (0.45D * progress);
        Vec3 finalHorizontal = currentHorizontal.lerp(targetHorizontal, lerpFactor);

        player.setDeltaMovement(finalHorizontal.x, motion.y, finalHorizontal.z);
        player.hurtMarked = true;
    }

    private static void damageCollidedMobs(ServerPlayer player) {
        Vec3 dashDirection = horizontalDirection(player);
        AABB hitBox = player.getBoundingBox().inflate(0.35D).expandTowards(dashDirection.scale(0.9D));
        long now = player.level().getGameTime();
        float damage = player.level().dimensionTypeId().equals(BuiltinDimensionTypes.NETHER) ? 10.0F : 5.0F;

        Map<Integer, Long> hitMemory = LAST_HIT_TICK.computeIfAbsent(player.getUUID(), k -> new HashMap<>());
        hitMemory.entrySet().removeIf(e -> now - e.getValue() > HIT_COOLDOWN_TICKS * 2L);

        for (Mob mob : player.level().getEntitiesOfClass(Mob.class, hitBox, Mob::isAlive)) {
            int id = mob.getId();
            Long last = hitMemory.get(id);
            if (last != null && now - last < HIT_COOLDOWN_TICKS) continue;

            mob.hurt(player.damageSources().playerAttack(player), damage);
            hitMemory.put(id, now);
        }
    }

    private static void breakCollidedBlocks(ServerPlayer player) {
        Vec3 dashDirection = horizontalDirection(player);
        AABB box = player.getBoundingBox().inflate(0.15D).expandTowards(dashDirection.scale(0.9D));
        double minBreakY = player.getY();

        int minX = (int) Math.floor(box.minX);
        int minY = (int) Math.floor(box.minY);
        int minZ = (int) Math.floor(box.minZ);
        int maxX = (int) Math.floor(box.maxX);
        int maxY = (int) Math.floor(box.maxY);
        int maxZ = (int) Math.floor(box.maxZ);

        int broken = 0;
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (pos.getY() < minBreakY) continue;
                    BlockState state = player.level().getBlockState(pos);
                    if (state.isAir()) continue;
                    if (!state.getFluidState().isEmpty()) continue;

                    float hardness = state.getDestroySpeed(player.level(), pos);
                    if (hardness < 0.0F || hardness > BREAK_HARDNESS_MAX) continue;

                    if (player.level().destroyBlock(pos, true, player)) {
                        broken++;
                        if (broken >= MAX_BLOCKS_BROKEN_PER_TICK) return;
                    }
                }
            }
        }
    }

    private static Vec3 horizontalDirection(ServerPlayer player) {
        Vec3 look = player.getLookAngle();
        Vec3 dir = new Vec3(look.x, 0.0D, look.z);
        if (dir.lengthSqr() < 1.0e-6D) {
            return Vec3.ZERO;
        }
        return dir.normalize();
    }

    private static void cancelDashResource(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) return;

        server.getCommands().performPrefixedCommand(
                server.createCommandSourceStack()
                        .withEntity(player)
                        .withPosition(player.position())
                        .withLevel(player.serverLevel())
                        .withSuppressedOutput(),
                "execute run resource change @s forgeownfate:race/piglin/powerful_dash_resource -100"
        );
    }
}
