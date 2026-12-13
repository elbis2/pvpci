package com.hakan.autotap;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.world.World;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import org.lwjgl.glfw.GLFW;

public class AutoTapClient implements ClientModInitializer {
    private enum Mode { W_TAP, S_TAP }

    private static Mode mode = Mode.W_TAP;
    private static int tapTicks = 0;
    private static boolean restoreForward = false;
    private static boolean restoreBack = false;
    private static KeyBinding modeKey;

    @Override
    public void onInitializeClient() {
        MinecraftClient client = MinecraftClient.getInstance();
        modeKey = KeyBindingHelperCompat.registerModeKey();

        AttackEntityCallback.EVENT.register((PlayerEntity player, World world, Hand hand,
                                             Entity target, EntityHitResult hitResult) -> {
            if (world.isClient && player == client.player && target instanceof PlayerEntity) {
                startTap(client);
            }
            return ActionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (modeKey.wasPressed()) {
                mode = (mode == Mode.W_TAP) ? Mode.S_TAP : Mode.W_TAP;
                if (mc.player != null) {
                    mc.player.sendMessage(net.minecraft.text.Text.literal(
                            "AutoTap: " + (mode == Mode.W_TAP ? "W-Tap" : "S-Tap")), true);
                }
            }

            if (tapTicks > 0) {
                tapTicks--;
                if (tapTicks == 0 && mc.options != null) {
                    if (restoreForward) mc.options.forwardKey.setPressed(true);
                    if (restoreBack) mc.options.backKey.setPressed(true);
                    restoreForward = false;
                    restoreBack = false;
                }
            }
        });
    }

    private static void startTap(MinecraftClient client) {
        if (client.player == null || client.options == null) return;

        // Capture the physical state only at the start of a sequence. Rapid hits
        // refresh the timer without losing the original key state.
        if (tapTicks == 0) {
            restoreForward = client.options.forwardKey.isPressed();
            restoreBack = client.options.backKey.isPressed();
        }
        tapTicks = 2;
        if (mode == Mode.W_TAP) {
            client.options.forwardKey.setPressed(false);
        } else {
            // S-tap briefly applies backward input after the attack.
            client.options.backKey.setPressed(true);
        }
    }
}
