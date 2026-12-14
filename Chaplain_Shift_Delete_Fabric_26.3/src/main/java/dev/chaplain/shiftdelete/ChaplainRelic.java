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

/** Server-authoritative first combat implementation for the Chaplain relic. */
public final class ChaplainRelic extends Item {
    private static final int STRIKE_COOLDOWN = 100;
    private static final int JUDGMENT_COOLDOWN = 100;
    private static final int SERMON_COOLDOWN = 100;

    public ChaplainRelic(Properties properties) {
        super(properties);
    }

    /** Right click: Apostle Strike. Sneak + right click: Holy Judgment. */
    @Override
    public InteractionResult use(Level level, Player user, InteractionHand hand) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!(level instanceof ServerLevel serverLevel)) return InteractionResult.PASS;
        ItemStack stack = user.getItemInHand(hand);

        if (user.isShiftKeyDown()) {
            if (user.getCooldowns().isOnCooldown(stack)) return InteractionResult.CONSUME;
            holyJudgment(serverLevel, user);
            user.getCooldowns().addCooldown(stack, JUDGMENT_COOLDOWN);
            user.sendOverlayMessage(Component.literal("✦ HOLY JUDGMENT ✦"));
        } else {
            if (user.getCooldowns().isOnCooldown(stack)) return InteractionResult.CONSUME;
            apostleStrike(serverLevel, user);
            user.getCooldowns().addCooldown(stack, STRIKE_COOLDOWN);
            user.sendOverlayMessage(Component.literal("✦ APOSTLE STRIKE ✦"));
        }
        return InteractionResult.SUCCESS;
    }

    /** Right click a living target while holding the relic: Black Sermon. */
    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player user, LivingEntity target, InteractionHand hand) {
        Level level = user.level();
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!(level instanceof ServerLevel serverLevel) || !target.isAlive() || target == user) {
            return InteractionResult.PASS;
        }
        if (user.getCooldowns().isOnCooldown(stack)) return InteractionResult.CONSUME;

        target.hurtServer(serverLevel, serverLevel.damageSources().playerAttack(user), 11.0F);
        target.knockback(0.85, user.getX() - target.getX(), user.getZ() - target.getZ(),
                serverLevel.damageSources().playerAttack(user), 11.0F);
        burst(serverLevel, target.position().add(0, target.getBbHeight() * 0.55, 0), 24, 0.7);
        serverLevel.playSound(null, target.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM,
                SoundSource.PLAYERS, 0.75F, 1.15F);
        user.getCooldowns().addCooldown(stack, SERMON_COOLDOWN);
        user.sendOverlayMessage(Component.literal("✦ BLACK SERMON ✦"));
        return InteractionResult.SUCCESS;
    }

    private static void apostleStrike(ServerLevel level, Player user) {
        Vec3 look = user.getLookAngle().normalize();
        AABB search = user.getBoundingBox().inflate(5.0, 2.5, 5.0);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, search,
                target -> target.isAlive() && target != user && !target.isAlliedTo(user));
        int hitCount = 0;
        for (LivingEntity target : targets) {
            Vec3 offset = target.position().add(0, target.getBbHeight() * 0.5, 0)
                    .subtract(user.position().add(0, user.getBbHeight() * 0.5, 0));
            double distance = offset.length();
            if (distance <= 5.0 && distance > 0.001 && look.dot(offset.normalize()) > 0.42) {
                if (target.hurtServer(level, level.damageSources().playerAttack(user), 8.0F)) {
                    target.knockback(0.55, -look.x, -look.z,
                            level.damageSources().playerAttack(user), 8.0F);
                    hitCount++;
                }
            }
        }
        burst(level, user.position().add(look.scale(2.0)).add(0, 1.0, 0), 34, 0.9);
        level.playSound(null, user.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP,
                SoundSource.PLAYERS, 1.0F, 0.65F);
    }

    private static void holyJudgment(ServerLevel level, Player user) {
        Vec3 center = user.position().add(user.getLookAngle().normalize().scale(2.5));
        AABB area = new AABB(center.x - 4.0, center.y - 2.0, center.z - 4.0,
                center.x + 4.0, center.y + 3.0, center.z + 4.0);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area,
                target -> target.isAlive() && target != user && !target.isAlliedTo(user));
        for (LivingEntity target : targets) {
            if (target.distanceToSqr(center) <= 20.25) {
                target.hurtServer(level, level.damageSources().playerAttack(user), 6.0F);
                target.knockback(1.15, target.getX() - center.x, target.getZ() - center.z,
                        level.damageSources().playerAttack(user), 6.0F);
            }
        }
        burst(level, center, 72, 2.0);
        level.playSound(null, user.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM,
                SoundSource.PLAYERS, 1.1F, 0.8F);
    }

    private static void burst(ServerLevel level, Vec3 center, int count, double spread) {
        level.sendParticles(ParticleTypes.END_ROD, center.x, center.y, center.z,
                count, spread, spread * 0.55, spread, 0.025);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y, center.z,
                count / 2, spread * 0.8, spread * 0.4, spread * 0.8, 0.08);
    }
}
