package com.example;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class ExampleModClient implements ClientModInitializer {
    private static final int DELAY_TICKS = 4; // 20 ticks = 1 sec
    private static String lastMessage = null;
    private static int cooldown = 0;
    private static KeyBinding repeatKey;

    @Override
    public void onInitializeClient() {
        repeatKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.chatrepeat.repeat",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_Y,
            KeyBinding.Category.create(Identifier.of("chatrepeat", "main"))
        ));

        // remember every normal chat message you send
        ClientSendMessageEvents.CHAT.register(msg -> lastMessage = msg);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (cooldown > 0) cooldown--;
            if (client.player == null || client.currentScreen != null) return;
            if (repeatKey.isPressed() && lastMessage != null && cooldown == 0) {
                client.player.networkHandler.sendChatMessage(lastMessage);
                cooldown = DELAY_TICKS;
            }
        });
    }
}