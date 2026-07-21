package com.pvpoptimizer;

import com.mojang.blaze3d.platform.InputUtil;
import com.pvpoptimizer.config.ModConfig;
import com.pvpoptimizer.death.DeathInfoTracker;
import com.pvpoptimizer.gui.ConfigScreen;
import com.pvpoptimizer.hotbar.QuickHotbarSwap;
import com.pvpoptimizer.hud.CombatHudOverlay;
import com.pvpoptimizer.hud.HurtEffectReducer;
import com.pvpoptimizer.render.GraphicsReducer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil.Type;

public class PvpOptimizerClient implements ClientModInitializer {

    public static final String MOD_ID = "pvpoptimizer";

    private static KeyBinding openConfigKey;

    @Override
    public void onInitializeClient() {
        // Load config once at startup so everything below can read current toggles.
        ModConfig.get();

        // Keybind to open the on/off menu. Default: Right Shift (unlikely to clash with anything).
        openConfigKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.pvpoptimizer.open_config",
                Type.KEYSYM,
                InputUtil.GLFW_KEY_RIGHT_SHIFT,
                "category.pvpoptimizer.general"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (openConfigKey.wasPressed() && client.currentScreen == null) {
                client.setScreen(new ConfigScreen(null));
            }
        });

        // HUD: combat cooldown / potion timers / armor durability
        HudRenderCallback.EVENT.register(CombatHudOverlay::render);

        // Death coordinates tracking (records last-known position every tick, shown on death screen)
        DeathInfoTracker.register();

        // Scroll-a-slot-into-your-hotbar mouse tweak
        QuickHotbarSwap.register();

        // Cosmetic-only hurt "camera" flash/kick reduction (does not touch knockback)
        HurtEffectReducer.register();

        // Fog/clouds/graphics-load reduction for heavy scenes
        GraphicsReducer.register();
    }

    public static MinecraftClient mc() {
        return MinecraftClient.getInstance();
    }
}
