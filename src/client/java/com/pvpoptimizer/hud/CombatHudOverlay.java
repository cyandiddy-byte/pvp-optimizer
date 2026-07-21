package com.pvpoptimizer.hud;

import com.pvpoptimizer.config.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/**
 * Draws three pieces of combat info the vanilla HUD doesn't clearly show:
 *  - a big attack-cooldown percentage (crosshair one is subtle and easy to miss mid-fight)
 *  - exact seconds remaining on every potion effect, not just the icon
 *  - your armor's average remaining durability, so you know when to swap out mid-fight
 *
 * Everything here is pure rendering - it reads game state, it never changes it.
 */
public final class CombatHudOverlay {

    private CombatHudOverlay() {}

    public static void render(DrawContext context, RenderTickCounter tickCounter) {
        ModConfig config = ModConfig.get();
        if (!config.pvpFeaturesEnabled || !config.combatHudEnabled) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.player;
        if (player == null || client.options.hudHidden) {
            return;
        }

        TextRenderer font = client.textRenderer;
        int screenWidth = context.getScaledWindowWidth();
        int screenHeight = context.getScaledWindowHeight();

        // --- Attack cooldown percentage, centered just above the hotbar ---
        float cooldown = player.getAttackCooldownProgress(0.0F); // 0.0 (just swung) -> 1.0 (ready)
        int pct = Math.round(cooldown * 100);
        int cooldownColor = cooldown >= 1.0F ? 0x55FF55 : 0xFFAA00;
        String cooldownText = pct + "%";
        int cdX = screenWidth / 2 - font.getWidth(cooldownText) / 2;
        int cdY = screenHeight - 52;
        context.drawText(font, cooldownText, cdX, cdY, cooldownColor, true);

        // --- Potion effect countdowns, stacked down the right side under the vanilla icons ---
        int effectY = 40;
        for (StatusEffectInstance effect : player.getStatusEffects()) {
            int secondsLeft = effect.getDuration() / 20;
            Text name = effect.getEffectType().value().getName();
            String line = name.getString() + " " + secondsLeft + "s";
            int color = secondsLeft <= 5 ? 0xFF5555 : 0xFFFFFF;
            int x = screenWidth - font.getWidth(line) - 6;
            context.drawText(font, line, x, effectY, color, true);
            effectY += 10;
        }

        // --- Average armor durability, bottom-left near the hotbar ---
        Iterable<ItemStack> armor = player.getInventory().armor;
        int piecesWorn = 0;
        float durabilitySum = 0f;
        for (ItemStack stack : armor) {
            if (!stack.isEmpty() && stack.isDamageable()) {
                float remaining = 1.0F - ((float) stack.getDamage() / stack.getMaxDamage());
                durabilitySum += remaining;
                piecesWorn++;
            }
        }
        if (piecesWorn > 0) {
            int avgPct = Math.round((durabilitySum / piecesWorn) * 100);
            Formatting armorColor = avgPct <= 15 ? Formatting.RED : avgPct <= 40 ? Formatting.YELLOW : Formatting.GRAY;
            String armorText = "Armor: " + avgPct + "%";
            context.drawText(font, Text.literal(armorText).formatted(armorColor), 6, screenHeight - 62, 0xFFFFFF, true);
        }
    }
}
