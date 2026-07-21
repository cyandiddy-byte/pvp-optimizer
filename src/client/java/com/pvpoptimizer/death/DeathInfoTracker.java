package com.pvpoptimizer.death;

import com.pvpoptimizer.config.ModConfig;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

/**
 * Vanilla already tells you WHO/WHAT killed you on the death screen.
 * What it doesn't tell you is WHERE it happened - useful for going back to grab your stuff
 * or to remember where the fight went bad. We just track your last-known position every tick
 * while alive, and stamp it onto the death screen when it opens.
 */
public final class DeathInfoTracker {

    private static BlockPos lastKnownPos = BlockPos.ORIGIN;
    private static String lastKnownDimension = "";

    private DeathInfoTracker() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null && client.player.isAlive() && client.world != null) {
                lastKnownPos = client.player.getBlockPos();
                lastKnownDimension = client.world.getRegistryKey().getValue().toString();
            }
        });

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!(screen instanceof DeathScreen)) {
                return;
            }
            if (!ModConfig.get().pvpFeaturesEnabled || !ModConfig.get().deathInfoEnabled) {
                return;
            }
            ScreenEvents.remove(screen).register(s -> { /* no-op, just here for symmetry */ });

            ScreenEvents.beforeRender(screen).register((s, context, mouseX, mouseY, tickDelta) -> {
                String coords = String.format("Died at: %d, %d, %d (%s)",
                        lastKnownPos.getX(), lastKnownPos.getY(), lastKnownPos.getZ(), shortDimensionName());
                int x = scaledWidth / 2 - client.textRenderer.getWidth(coords) / 2;
                int y = scaledHeight / 4 + 72; // just under the vanilla death message/score area
                context.drawText(client.textRenderer, Text.literal(coords), x, y, 0xCCCCCC, true);
            });
        });
    }

    private static String shortDimensionName() {
        if (lastKnownDimension.endsWith("the_nether")) return "Nether";
        if (lastKnownDimension.endsWith("the_end")) return "End";
        if (lastKnownDimension.endsWith("overworld")) return "Overworld";
        return lastKnownDimension;
    }
}
