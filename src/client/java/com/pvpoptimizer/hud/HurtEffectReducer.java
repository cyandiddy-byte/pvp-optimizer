package com.pvpoptimizer.hud;

import com.pvpoptimizer.config.ModConfig;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.SimpleOption;

/**
 * Vanilla already has a real setting for this: Options -> Accessibility -> "FOV Effects" /
 * "Distortion Effects" controls how strongly the view punches/kicks on hits, sprinting, etc.
 * (fovEffectScale). Rather than guessing at internal render-pipeline mixins that might not
 * match your exact build, we just drive that existing, well-tested option for you and give
 * it back when you toggle the feature off.
 *
 * This only ever touches the cosmetic view-kick strength - it has zero effect on knockback,
 * hit registration, or anything else that matters for fairness in PvP.
 */
public final class HurtEffectReducer {

    private static Double savedUserValue = null;

    private HurtEffectReducer() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> apply(client));
    }

    private static void apply(MinecraftClient client) {
        ModConfig config = ModConfig.get();
        GameOptions options = client.options;
        if (options == null) {
            return;
        }
        SimpleOption<Double> fovEffect = options.getFovEffectScale();

        boolean wantReduced = config.pvpFeaturesEnabled && config.reduceHurtOverlay;

        if (wantReduced) {
            if (savedUserValue == null) {
                savedUserValue = fovEffect.getValue();
            }
            if (fovEffect.getValue() != 0.0) {
                fovEffect.setValue(0.0);
            }
        } else if (savedUserValue != null) {
            fovEffect.setValue(savedUserValue);
            savedUserValue = null;
        }
    }
}
