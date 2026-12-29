package de.mxrlon.mixin;

import de.mxrlon.Config;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
    // Q und Strg+Q ausserhalb des Inventars
    @Inject(method = "drop(Z)Z", at = @At("HEAD"), cancellable = true)
    private void mxrlon$drop(boolean fullStack, CallbackInfoReturnable<Boolean> cir) {
        if (!de.mxrlon.Unlock.bypass && Config.isProtected(((LocalPlayer) (Object) this).getMainHandItem())) cir.setReturnValue(false);
    }
}
