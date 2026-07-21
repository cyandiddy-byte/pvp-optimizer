package com.pvpoptimizer.hotbar;

import com.pvpoptimizer.config.ModConfig;
import com.pvpoptimizer.mixin.HandledScreenAccessor;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;

/**
 * Hold Shift + scroll the mouse wheel while hovering ANY inventory slot to instantly swap
 * that item into your currently selected hotbar slot. No more dragging items across the
 * screen mid-panic when you need a totem/gap-closer/food right now.
 */
public final class QuickHotbarSwap {

    private QuickHotbarSwap() {}

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!(screen instanceof HandledScreen<?> handledScreen)) {
                return;
            }

            ScreenMouseEvents.allowMouseScroll(screen).register((s, mouseX, mouseY, horizontalAmount, verticalAmount) -> {
                ModConfig config = ModConfig.get();
                if (!config.pvpFeaturesEnabled || !config.quickHotbarSwapEnabled) {
                    return true; // let vanilla scrolling behave normally
                }
                if (!Screen.hasShiftDown()) {
                    return true; // only hijack scroll when Shift is held
                }

                HandledScreenAccessor accessor = (HandledScreenAccessor) handledScreen;
                Slot hovered = accessor.pvpoptimizer$getSlotAt(mouseX, mouseY);
                if (hovered == null || !hovered.hasStack()) {
                    return true;
                }

                MinecraftClient mc = MinecraftClient.getInstance();
                if (mc.player == null || mc.interactionManager == null) {
                    return true;
                }

                int hotbarIndex = mc.player.getInventory().selectedSlot; // 0-8
                mc.interactionManager.clickSlot(
                        accessor.pvpoptimizer$getHandler().syncId,
                        hovered.id,
                        hotbarIndex,
                        SlotActionType.SWAP,
                        mc.player
                );
                return false; // consumed - don't also let vanilla scroll-to-select-hotbar fire
            });
        });
    }
}
