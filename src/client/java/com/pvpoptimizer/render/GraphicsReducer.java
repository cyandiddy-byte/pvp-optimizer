package com.pvpoptimizer.render;

import com.pvpoptimizer.config.ModConfig;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.SimpleOption;

/**
 * Rather than reinvent fog/cloud rendering with mixins, this drives the same vanilla options
 * a player would set by hand in Video Settings - just automatically, and reversible the moment
 * you flip the toggle off. Clouds off + "Fast" graphics is one of the single biggest, safest
 * FPS wins available in vanilla, especially in busy builds or big redstone contraptions where
 * there's a lot of transparency/fog overdraw happening every frame.
 */
public final class GraphicsReducer {

    private static CloudRenderMode savedClouds = null;
    private static GraphicsMode savedGraphics = null;

    private GraphicsReducer() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(GraphicsReducer::apply);
    }

    private static void apply(MinecraftClient client) {
        ModConfig config = ModConfig.get();
        GameOptions options = client.options;
        if (options == null) {
            return;
        }

        boolean want = config.fpsFeaturesEnabled && config.reduceFogAndClouds;

        SimpleOption<CloudRenderMode> clouds = options.getCloudRenderModeOption();
        SimpleOption<GraphicsMode> graphics = options.getGraphicsMode();

        if (want) {
            if (savedClouds == null) {
                savedClouds = clouds.getValue();
                savedGraphics = graphics.getValue();
            }
            if (clouds.getValue() != CloudRenderMode.OFF) {
                clouds.setValue(CloudRenderMode.OFF);
            }
            if (graphics.getValue() != GraphicsMode.FAST) {
                graphics.setValue(GraphicsMode.FAST);
            }
        } else if (savedClouds != null) {
            clouds.setValue(savedClouds);
            graphics.setValue(savedGraphics);
            savedClouds = null;
            savedGraphics = null;
        }
    }
}
