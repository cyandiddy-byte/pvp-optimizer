package com.pvpoptimizer.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * All toggles live here. Everything defaults to "on" but every single feature
 * can be flipped off independently from the in-game config screen (bound to a
 * keybind, see PvpOptimizerClient).
 */
public class ModConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("pvpoptimizer.json");

    private static ModConfig instance;

    // --- Master switches ---
    public boolean pvpFeaturesEnabled = true;
    public boolean fpsFeaturesEnabled = true;

    // --- PvP QoL ---
    public boolean combatHudEnabled = true;
    public boolean reduceHurtOverlay = true;      // cosmetic damage-flash only, NOT knockback
    public boolean deathInfoEnabled = true;
    public boolean quickHotbarSwapEnabled = true; // shift+scroll a slot -> sends it to hotbar

    // --- FPS / lag ---
    public boolean entityCullingEnabled = true;
    public double entityCullingDistance = 48.0;   // blocks; entities beyond this aren't rendered

    public boolean particleThrottleEnabled = true;
    public float particleThrottleStrength = 0.5f; // fraction of "extra" particles skipped, 0-1

    public boolean reduceBuildEffects = true;      // thins out block-break/piston particle spam
    public boolean reduceFogAndClouds = true;      // disables clouds + shortens fog for less overdraw

    public static ModConfig get() {
        if (instance == null) {
            instance = load();
        }
        return instance;
    }

    private static ModConfig load() {
        if (Files.exists(PATH)) {
            try (Reader reader = Files.newBufferedReader(PATH, StandardCharsets.UTF_8)) {
                ModConfig loaded = GSON.fromJson(reader, ModConfig.class);
                if (loaded != null) {
                    return loaded;
                }
            } catch (IOException e) {
                System.err.println("[pvpoptimizer] Failed to read config, using defaults: " + e.getMessage());
            }
        }
        ModConfig fresh = new ModConfig();
        fresh.save();
        return fresh;
    }

    public void save() {
        try {
            Files.createDirectories(PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(PATH, StandardCharsets.UTF_8)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException e) {
            System.err.println("[pvpoptimizer] Failed to save config: " + e.getMessage());
        }
    }
}
