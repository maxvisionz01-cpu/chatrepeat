package com.example.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class ExampleModClient implements ClientModInitializer {
    private static final int DELAY_TICKS = 4; // 20 ticks = 1 sec
    private static String lastMessage = null;
    private static int cooldown = 0;
    private static KeyMapping repeatKey;

    @Override
    public void onInitializeClient() {
        repeatKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.chatrepeat.repeat",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_Y,
            KeyMapping.Category.MISC
        ));

        ClientSendMessageEvents.CHAT.register(msg -> lastMessage = msg);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (cooldown > 0) cooldown--;
            if (client.player == null || client.screen != null) return;
            if (repeatKey.isDown() && lastMessage != null && cooldown == 0) {
                client.player.connection.sendChat(lastMessage);
                cooldown = DELAY_TICKS;
            }
        });
    }
}	