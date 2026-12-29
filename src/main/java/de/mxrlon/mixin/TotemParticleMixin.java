package de.mxrlon.mixin;

import de.mxrlon.Config;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.TotemParticle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TotemParticle.class)
public class TotemParticleMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void mxrlon$size(CallbackInfo ci) {
        if (Config.data.enabled) ((Particle) (Object) this).scale(Config.data.particleSize);
    }
}
