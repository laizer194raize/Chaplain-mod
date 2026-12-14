package dev.chaplain.shiftdelete;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/** Server-side implementation of the iconic Shift+Delete pillar of light. */
public final class ChaplainShiftDelete {
    private static final long COOLDOWN_TICKS = 20L * 12L;
    private static final double RANGE = 24.0;
    private static final double RADIUS = 3.25;
    private static final ConcurrentMap<UUID, Long> NEXT_USE = new ConcurrentHashMap<>();

    private ChaplainShiftDelete() {}

    public static void execute(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level) || !player.isAlive()) return;
        long now = level.getGameTime();
        long readyAt = NEXT_USE.getOrDefault(player.getUUID(), 0L);
        if (now < readyAt) return;
        NEXT_USE.put(player.getUUID(), now + COOLDOWN_TICKS);

        HitResult hit = player.pick(RANGE, 0.0F, false);
        Vec3 end = hit.getType() == HitResult.Type.MISS
                ? player.getEyePosition().add(player.getLookAngle().normalize().scale(RANGE))
                : hit.getLocation();
        // Snap the strike to the center of the selected block column.
        Vec3 center = new Vec3(Math.floor(end.x) + 0.5, Math.floor(end.y), Math.floor(end.z) + 0.5);
        makeLightPillar(level, center);

        AABB area = new AABB(center.x - RADIUS, center.y - 1.0, center.z - RADIUS,
                center.x + RADIUS, center.y + 18.0, center.z + RADIUS);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area,
                e -> e.isAlive() && e != player && !e.isAlliedTo(player))) {
            if (Math.abs(target.getX() - center.x) <= RADIUS
                    && Math.abs(target.getZ() - center.z) <= RADIUS) {
                target.hurtServer(level, level.damageSources().playerAttack(player), 18.0F);
                target.knockback(0.7, target.getX() - center.x, target.getZ() - center.z,
                        level.damageSources().playerAttack(player), 18.0F);
            }
        }
        level.playSound(null, player.blockPosition(), SoundEvents.BEACON_POWER_SELECT,
                SoundSource.PLAYERS, 1.4F, 0.55F);
        level.playSound(null, center.x, center.y, center.z, SoundEvents.WARDEN_SONIC_BOOM,
                SoundSource.PLAYERS, 1.1F, 0.7F);
    }

    private static void makeLightPillar(ServerLevel level, Vec3 c) {
        // Bright continuous-looking core, with a wider sparkling halo.
        for (double y = 0.5; y <= 18.0; y += 0.35) {
            double wobble = Math.sin(y * 1.7) * 0.12;
            level.sendParticles(ParticleTypes.END_ROD, c.x + wobble, c.y + y, c.z,
                    3, 0.10, 0.12, 0.10, 0.005);
            if (((int)(y * 10)) % 5 == 0) {
                level.sendParticles(ParticleTypes.END_ROD, c.x, c.y + y, c.z,
                        7, 0.55, 0.25, 0.55, 0.01);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y + y, c.z,
                        5, 0.75, 0.35, 0.75, 0.04);
            }
        }
        // Ground sigil and upper halo.
        ring(level, c.x, c.y + 0.15, c.z, 2.8, 64, ParticleTypes.END_ROD);
        ring(level, c.x, c.y + 17.5, c.z, 1.8, 40, ParticleTypes.END_ROD);
        // FLASH is a ParticleType<ColorParticleOption> in this Minecraft version,
        // so use a regular ParticleOptions particle for the center burst.
        level.sendParticles(ParticleTypes.END_ROD, c.x, c.y + 8.5, c.z,
                36, 0.18, 3.5, 0.18, 0.025);
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, c.x, c.y + 1.0, c.z,
                80, 1.5, 1.0, 1.5, 0.16);
    }

    private static void ring(ServerLevel level, double x, double y, double z, double radius,
                             int points, net.minecraft.core.particles.ParticleOptions particle) {
        for (int i = 0; i < points; i++) {
            double angle = Math.PI * 2.0 * i / points;
            level.sendParticles(particle, x + Math.cos(angle) * radius, y,
                    z + Math.sin(angle) * radius, 1, 0, 0, 0, 0);
        }
    }
}
