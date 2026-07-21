package com.pvpoptimizer.mixin;

import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * HandledScreen keeps the "which slot is my mouse over" logic protected, so we expose it here.
 *
 * NOTE FOR YOU: field/method names occasionally get renamed between Minecraft versions.
 * If this doesn't compile, right-click HandledScreen in your IDE -> "Go to declaration" and
 * confirm the protected field is still called "handler" and the protected method is still
 * "getSlotAt(double, double)". Rename below to match if needed - the rest of the mod doesn't
 * depend on anything else here.
 */
@Mixin(HandledScreen.class)
public interface HandledScreenAccessor {

    @Accessor("handler")
    ScreenHandler pvpoptimizer$getHandler();

    @Invoker("getSlotAt")
    Slot pvpoptimizer$getSlotAt(double x, double y);
}
