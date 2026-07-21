package com.pvpoptimizer.gui;

import com.pvpoptimizer.config.ModConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/**
 * One simple menu, one button per feature. Green = on, red = off. Nothing fancy, no external
 * config-screen library dependency - just plain vanilla ButtonWidgets so it works no matter
 * what else is or isn't installed.
 */
public class ConfigScreen extends Screen {

    private final Screen parent;
    private final ModConfig config = ModConfig.get();

    public ConfigScreen(Screen parent) {
        super(Text.literal("PvP Optimizer Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int y = this.height / 2 - 110;
        int x = this.width / 2 - 100;
        int spacing = 22;

        addToggle(x, y, "Master: PvP features", () -> config.pvpFeaturesEnabled, v -> config.pvpFeaturesEnabled = v);
        y += spacing;
        addToggle(x, y, "Master: FPS features", () -> config.fpsFeaturesEnabled, v -> config.fpsFeaturesEnabled = v);
        y += spacing + 6;

        addToggle(x, y, "Combat HUD", () -> config.combatHudEnabled, v -> config.combatHudEnabled = v);
        y += spacing;
        addToggle(x, y, "Reduce hurt flash", () -> config.reduceHurtOverlay, v -> config.reduceHurtOverlay = v);
        y += spacing;
        addToggle(x, y, "Death coordinates", () -> config.deathInfoEnabled, v -> config.deathInfoEnabled = v);
        y += spacing;
        addToggle(x, y, "Shift+scroll hotbar swap", () -> config.quickHotbarSwapEnabled, v -> config.quickHotbarSwapEnabled = v);
        y += spacing + 6;

        addToggle(x, y, "Cull distant entities", () -> config.entityCullingEnabled, v -> config.entityCullingEnabled = v);
        y += spacing;
        addToggle(x, y, "Throttle particles", () -> config.particleThrottleEnabled, v -> config.particleThrottleEnabled = v);
        y += spacing;
        addToggle(x, y, "Reduce build/redstone effects", () -> config.reduceBuildEffects, v -> config.reduceBuildEffects = v);
        y += spacing;
        addToggle(x, y, "No clouds / fast graphics", () -> config.reduceFogAndClouds, v -> config.reduceFogAndClouds = v);
        y += spacing + 10;

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> {
            config.save();
            this.close();
        }).dimensions(this.width / 2 - 50, y, 100, 20).build());
    }

    private void addToggle(int x, int y, String label, java.util.function.BooleanSupplier getter, java.util.function.Consumer<Boolean> setter) {
        this.addDrawableChild(ButtonWidget.builder(
                buttonText(label, getter.getAsBoolean()),
                button -> {
                    boolean newValue = !getter.getAsBoolean();
                    setter.accept(newValue);
                    button.setMessage(buttonText(label, newValue));
                }
        ).dimensions(x, y, 200, 20).build());
    }

    private Text buttonText(String label, boolean on) {
        String state = on ? "ON" : "OFF";
        return Text.literal(label + ": " + state);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 20, 0xFFFFFF);
    }

    @Override
    public void close() {
        config.save();
        if (this.client != null) {
            this.client.setScreen(parent);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
