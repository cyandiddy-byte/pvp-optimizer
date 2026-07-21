package com.pvpoptimizer.mixin;

import com.pvpoptimizer.config.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips rendering entities beyond a configurable distance. This is the same idea as the
 * "EntityCulling" mod: fewer far-away mobs/players/item-frames drawn = fewer draw calls =
 * higher FPS in crowded builds, farms, or big PvP fights with lots of players/projectiles on
 * screen.
 *
 * NOTE FOR YOU: EntityRenderDispatcher's render method signature has shifted a couple of times
 * across MC versions as they refactored entity render state. If this injection point doesn't
 * match in your IDE, open EntityRenderDispatcher, find the public "render(...)" overload that
 * takes an Entity, and adjust the @Inject "method" string + parameters to match it exactly.
 */
@Mixin(EntityRenderDispatcher.class)
public class EntityRenderCullingMixin {

    @Inject(
            method = "render(Lnet/minecraft/entity/Entity;DDDFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void pvpoptimizer$cullDistantEntities(Entity entity, double x, double y, double z, float tickDelta,
                                                   Object matrices, Object vertexConsumers, int light, CallbackInfo ci) {
        ModConfig config = ModConfig.get();
        if (!config.fpsFeaturesEnabled || !config.entityCullingEnabled) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || entity == client.player || entity == client.cameraEntity) {
            return; // never cull yourself or the entity you're spectating through
        }

        double distSq = client.player.squaredDistanceTo(x, y, z);
        double maxDist = config.entityCullingDistance;
        if (distSq > maxDist * maxDist) {
            ci.cancel();
        }
    }
}
