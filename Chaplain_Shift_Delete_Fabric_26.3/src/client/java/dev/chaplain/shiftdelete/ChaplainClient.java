package dev.chaplain.shiftdelete;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class ChaplainClient implements ClientModInitializer {
    private static KeyMapping shiftDeleteKey;

    @Override
    public void onInitializeClient() {
        shiftDeleteKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.chaplain_shift_delete.shift_delete",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_DELETE,
                KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (shiftDeleteKey.consumeClick()) {
                if (client.player == null || client.level == null) continue;
                if (!client.options.keyShift.isDown()) continue;
                ClientPlayNetworking.send(new ChaplainShiftDeletePayload());
                client.player.sendOverlayMessage(Component.translatable(
                        "message.chaplain_shift_delete.shift_delete"));
            }
        });
    }
}
