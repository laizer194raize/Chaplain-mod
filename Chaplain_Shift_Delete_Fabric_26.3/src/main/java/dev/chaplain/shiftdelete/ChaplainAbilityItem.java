package dev.chaplain.shiftdelete;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Three distinct server-authoritative Chaplain ability items. */
public final class ChaplainAbilityItem extends Item {
    public enum Ability { APOSTLE_STRIKE, HOLY_JUDGMENT, BLACK_SERMON }
    private static final int COOLDOWN_TICKS = 100;
    private final Ability ability;

    public ChaplainAbilityItem(Properties properties, Ability ability) {
        super(properties);
        this.ability = ability;
    }

    @Override
    public InteractionResult use(Level level, Player user, InteractionHand hand) {
        if (ability == Ability.BLACK_SERMON) {
            user.sendOverlayMessage(Component.translatable("item.chaplain_shift_delete.black_sermon.hint"));
            return InteractionResult.SUCCESS;
        }
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!(level instanceof ServerLevel server)) return InteractionResult.PASS;
        ItemStack stack = user.getItemInHand(hand);
        if (user.getCooldowns().isOnCooldown(stack)) return InteractionResult.CONSUME;

        if (ability == Ability.APOSTLE_STRIKE) {
            apostleStrike(server, user);
            user.sendOverlayMessage(Component.translatable("message.chaplain_shift_delete.apostle_strike"));
        } else {
            holyJudgment(server, user);
            user.sendOverlayMessage(Component.translatable("message.chaplain_shift_delete.holy_judgment"));
        }
        user.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player user, LivingEntity target, InteractionHand hand) {
        if (ability != Ability.BLACK_SERMON) return InteractionResult.PASS;
        Level level = user.level();
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!(level instanceof ServerLevel server) || !target.isAlive() || target == user || target.isAlliedTo(user)) {
            return InteractionResult.PASS;
        }
        if (user.getCooldowns().isOnCooldown(stack)) return InteractionResult.CONSUME;

        target.hurtServer(server, server.damageSources().playerAttack(user), 11.0F);
        target.knockback(0.85, user.getX() - target.getX(), user.getZ() - target.getZ(),
                server.damageSources().playerAttack(user), 11.0F);
        sermonEffect(server, target.position().add(0, target.getBbHeight() * 0.55, 0));
        server.playSound(null, target.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM,
                SoundSource.PLAYERS, 0.85F, 1.1F);
        user.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
        user.sendOverlayMessage(Component.translatable("message.chaplain_shift_delete.black_sermon"));
        return InteractionResult.SUCCESS;
    }

    private static void apostleStrike(ServerLevel level, Player user) {
        Vec3 look = user.getLookAngle().normalize();
        Vec3 origin = user.position().add(0, user.getBbHeight() * 0.5, 0);
        AABB search = user.getBoundingBox().inflate(5.0, 2.5, 5.0);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, search,
                target -> target.isAlive() && target != user && !target.isAlliedTo(user));
        for (LivingEntity target : targets) {
            Vec3 offset = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(origin);
            double distance = offset.length();
            if (distance <= 5.0 && distance > 0.001 && look.dot(offset.normalize()) > 0.42) {
                if (target.hurtServer(level, level.damageSources().playerAttack(user), 8.0F)) {
                    target.knockback(0.55, -look.x, -look.z, level.damageSources().playerAttack(user), 8.0F);
                }
            }
        }
        Vec3 slashCenter = user.position().add(look.scale(2.2)).add(0, 1.0, 0);
        slashEffect(level, slashCenter, look);
        level.playSound(null, user.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP,
                SoundSource.PLAYERS, 1.0F, 0.65F);
    }

    private static void holyJudgment(ServerLevel level, Player user) {
        Vec3 center = user.position().add(user.getLookAngle().normalize().scale(2.5));
        AABB area = new AABB(center.x - 4.5, center.y - 2.0, center.z - 4.5,
                center.x + 4.5, center.y + 3.0, center.z + 4.5);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area,
                target -> target.isAlive() && target != user && !target.isAlliedTo(user));
        for (LivingEntity target : targets) {
            if (target.distanceToSqr(center) <= 20.25) {
                target.hurtServer(level, level.damageSources().playerAttack(user), 6.0F);
                target.knockback(1.15, target.getX() - center.x, target.getZ() - center.z,
                        level.damageSources().playerAttack(user), 6.0F);
            }
        }
        judgmentEffect(level, center);
        level.playSound(null, user.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM,
                SoundSource.PLAYERS, 1.1F, 0.8F);
    }

    private static void burst(ServerLevel level, Vec3 center, int count, double spread) {
        level.sendParticles(ParticleTypes.END_ROD, center.x, center.y, center.z,
                count, spread, spread * 0.55, spread, 0.025);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y, center.z,
                count / 2, spread * 0.8, spread * 0.4, spread * 0.8, 0.08);
        level.sendParticles(ParticleTypes.CRIT, center.x, center.y, center.z,
                count / 3, spread, spread * 0.35, spread, 0.12);
    }

    private static void slashEffect(ServerLevel level, Vec3 center, Vec3 look) {
        Vec3 side = new Vec3(-look.z, 0, look.x).normalize();
        for (int i = -12; i <= 12; i++) {
            double t = i / 12.0;
            Vec3 point = center.add(side.scale(t * 2.4)).add(0, Math.sin((t + 1) * Math.PI) * 0.8, 0);
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, point.x, point.y, point.z, 1, 0, 0, 0, 0);
            level.sendParticles(ParticleTypes.END_ROD, point.x, point.y, point.z, 2, 0.08, 0.08, 0.08, 0.015);
        }
        burst(level, center, 30, 0.65);
    }

    private static void judgmentEffect(ServerLevel level, Vec3 center) {
        for (int i = 0; i < 72; i++) {
            double a = Math.PI * 2.0 * i / 72.0;
            double r = 3.6;
            level.sendParticles(ParticleTypes.END_ROD, center.x + Math.cos(a) * r, center.y + 0.12,
                    center.z + Math.sin(a) * r, 1, 0, 0, 0, 0);
        }
        for (double y = 0.2; y <= 4.0; y += 0.35) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y + y, center.z,
                    8, 1.3, 0.15, 1.3, 0.04);
        }
        burst(level, center, 90, 1.8);
    }

    private static void sermonEffect(ServerLevel level, Vec3 center) {
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, center.x, center.y, center.z,
                35, 0.55, 0.7, 0.55, 0.035);
        level.sendParticles(ParticleTypes.SCULK_SOUL, center.x, center.y, center.z,
                24, 0.65, 0.8, 0.65, 0.04);
        level.sendParticles(ParticleTypes.PORTAL, center.x, center.y, center.z,
                45, 0.45, 0.8, 0.45, 0.35);
        burst(level, center, 24, 0.45);
    }
}
