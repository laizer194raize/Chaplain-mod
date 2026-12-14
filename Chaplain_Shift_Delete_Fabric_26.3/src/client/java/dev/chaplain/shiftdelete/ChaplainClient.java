package dev.chaplain.shiftdelete;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.EntityHitResult;
import org.lwjgl.glfw.GLFW;

public final class ChaplainClient implements ClientModInitializer {
    private static final int COOLDOWN_TICKS = 100; // 5 seconds
    private static int cooldown = 0;

    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            net.minecraft.resources.Identifier.fromNamespaceAndPath(
                    "chaplain_shift_delete", "abilities"));

    private static final KeyMapping SHIFT_DELETE = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.chaplain_shift_delete.shift_delete",
                    InputConstants.Type.KEYBOARD,
                    GLFW.GLFW_KEY_DELETE,
                    CATEGORY
            )
    );

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (cooldown > 0) cooldown--;

            while (SHIFT_DELETE.consumeClick()) {
                if (client.player == null || client.level == null) return;
                long window = client.getWindow().handle();
                boolean shiftDown =
                        GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS ||
                        GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;

                if (!shiftDown || cooldown > 0) continue;
                activate(client);
            }
        });
    }

    private static void activate(Minecraft client) {
        var player = client.player;
        var level = client.level;
        if (player == null || level == null) return;

        cooldown = COOLDOWN_TICKS;
        player.displayClientMessage(
                Component.literal("✦ SHIFT + DELETE ✦").withStyle(style ->
                        style.withColor(0xE8C85A).withBold(true)), true);

        // Local-only visual effect: radiant burst and a forward fan of gold-white particles.
        level.playLocalSound(player.getX(), player.getY(), player.getZ(),
                SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 0.9F, 0.72F, false);

        for (int ring = 0; ring < 3; ring++) {
            double radius = 1.4 + ring * 1.25;
            int points = 32 + ring * 12;
            for (int i = 0; i < points; i++) {
                double angle = (Math.PI * 2.0 * i) / points;
                double x = player.getX() + Math.cos(angle) * radius;
                double z = player.getZ() + Math.sin(angle) * radius;
                level.addParticle(ParticleTypes.END_ROD, x, player.getY() + 1.0 + ring * 0.18,
                        z, 0, 0.025, 0);
            }
        }

        for (int i = 0; i < 48; i++) {
            double angle = (Math.PI * 2.0 * i) / 48.0;
            double dx = Math.cos(angle);
            double dz = Math.sin(angle);
            level.addParticle(ParticleTypes.ELECTRIC_SPARK,
                    player.getX() + dx * 2.0, player.getY() + 1.0,
                    player.getZ() + dz * 2.0, dx * 0.12, 0.04, dz * 0.12);
        }

        // The client can request one ordinary vanilla hit on the entity under the crosshair.
        // The server still validates reach, cooldown, weapon damage and PvP rules.
        if (client.hitResult instanceof EntityHitResult hit && client.gameMode != null) {
            Entity target = hit.getEntity();
            if (target.isAlive() && target != player) {
                client.gameMode.attack(player, target);
                player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            }
        }
    }
}
