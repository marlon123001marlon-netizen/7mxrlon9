package de.mxrlon.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import de.mxrlon.Config;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SoundEngine.class)
public class SoundEngineMixin {
    // Greift beim Abspielen selbst (play) und beim späteren Nachregeln laufender Sounds
    @WrapOperation(method = {"play", "calculateVolume(Lnet/minecraft/client/resources/sounds/SoundInstance;)F"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/sounds/SoundInstance;getVolume()F"))
    private float mxrlon$volume(SoundInstance sound, Operation<Float> original) {
        float volume = original.call(sound);
        if (!Config.data.enabled) return volume;
        Float factor = Config.data.sounds.get(sound.getIdentifier().toString());
        return factor == null ? volume : volume * factor;
    }
}
