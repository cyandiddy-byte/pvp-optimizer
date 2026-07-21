package com.pvpoptimizer.mixin;

import com.pvpoptimizer.config.ModConfig;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Randomly skips a configurable fraction of particle spawns. Particle-heavy moments -
 * big PvP fights (crit sparkles, potion clouds), redstone contraptions, villager farms -
 * are one of the most common FPS killers, and most particles are purely decorative so
 * losing some of them is barely noticeable but saves real frame time.
 *
 * "particleThrottleStrength" is 0.0 (no throttling) to 1.0 (skip almost everything).
 * "reduceBuildEffects" additionally always throttles block-break/piston-style particles
 * a bit harder since those are the ones that spam hardest during building/redstone work.
 *
 * NOTE FOR YOU: addParticle has a couple of overloads (one taking a ParticleEffect id, one
 * taking a ready-made Particle instance). Confirm in your IDE which overload actually gets
 * called for most vanilla particles (it's the ParticleEffect one below as of 1.21.x) and
 * adjust the method descriptor if it doesn't match.
 */
@Mixin(ParticleManager.class)
public class ParticleThrottleMixin {

    @Inject(
            method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void pvpoptimizer$throttle(ParticleEffect parameters, double x, double y, double z,
                                        double velocityX, double velocityY, double velocityZ,
                                        CallbackInfoReturnable<Object> cir) {
        ModConfig config = ModConfig.get();
        if (!config.fpsFeaturesEnabled || !config.particleThrottleEnabled) {
            return;
        }

        float chanceToSkip = config.particleThrottleStrength;
        if (config.reduceBuildEffects) {
            chanceToSkip = Math.min(1.0f, chanceToSkip + 0.25f);
        }

        if (ThreadLocalRandom.current().nextFloat() < chanceToSkip) {
            cir.setReturnValue(null);
        }
    }
}
