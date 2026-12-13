package com.hakan.autotap;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

final class KeyBindingHelperCompat {
    private KeyBindingHelperCompat() {}

    static KeyBinding registerModeKey() {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autotap.toggle_mode",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_F8,
                KeyBinding.Category.MISC
        ));
    }
}
