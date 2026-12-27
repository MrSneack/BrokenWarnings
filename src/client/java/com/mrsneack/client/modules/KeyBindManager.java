package com.mrsneack.client.modules;

import com.mrsneack.client.BrokenWarningsClient;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.KeyBinding.Category;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class KeyBindManager {
    public KeyBindManager() {}

    public void init() {
        KeyBinding breakProtectionStop;
        Category brokenWarningsCategory = Category.create(Identifier.of("brokenwarnings"));
        BreakProtectionManager breakProtectionManager = BrokenWarningsClient.breakProtectionManager;

        breakProtectionStop = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.brokenwarnings.breakProtectionStop",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_LEFT_ALT,
                brokenWarningsCategory
        ));
        checkKeyBindPress(breakProtectionStop, breakProtectionManager);
    }

    private void checkKeyBindPress(KeyBinding key, BreakProtectionManager bm) {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if(BrokenWarningsClient.config.isBreakProtectionEnabled) {
                bm.isKeyBindPressed = key.isPressed();
        }});
    }
}
