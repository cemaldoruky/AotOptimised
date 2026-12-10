package com.doruk.aotmod.client;

import com.doruk.aotmod.network.AotNetworking;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class KeyBindings {
    public static KeyBinding LEFT_HOOK;
    public static KeyBinding RIGHT_HOOK;
    public static KeyBinding GAS_BOOST;
    public static KeyBinding TITAN_ABILITY;
    public static KeyBinding TITAN_EXIT;
    public static KeyBinding RELOAD_BLADE;
    public static KeyBinding BOOST_FPS;

    public static void register() {
        LEFT_HOOK = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.aotmod.left_hook", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "key.categories.aotmod"));
        RIGHT_HOOK = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.aotmod.right_hook", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F, "key.categories.aotmod"));
        GAS_BOOST = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.aotmod.gas_boost", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_SHIFT, "key.categories.aotmod"));
        TITAN_ABILITY = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.aotmod.titan_ability", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, "key.categories.aotmod"));
        TITAN_EXIT = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.aotmod.titan_exit", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_X, "key.categories.aotmod"));
        RELOAD_BLADE = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.aotmod.reload_blade", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "key.categories.aotmod"));
        BOOST_FPS = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.aotmod.boost_fps", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F8, "key.categories.aotmod"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            while (LEFT_HOOK.wasPressed()) AotNetworking.sendOdmAction(1);
            while (RIGHT_HOOK.wasPressed()) AotNetworking.sendOdmAction(2);
            if (GAS_BOOST.isPressed() && !client.player.isOnGround()) AotNetworking.sendOdmAction(3);
            while (TITAN_ABILITY.wasPressed()) AotNetworking.sendOdmAction(4);
            while (TITAN_EXIT.wasPressed()) AotNetworking.sendOdmAction(5);
            while (RELOAD_BLADE.wasPressed()) AotNetworking.sendOdmAction(6);
            while (BOOST_FPS.wasPressed()) {
                PerformanceOptimizer.applyOptimalSettings(client, true);
                System.gc();
            }
        });
    }
}
