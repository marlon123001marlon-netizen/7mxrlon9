package de.mxrlon.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import de.mxrlon.Config;
import de.mxrlon.Totem;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class ScreenEffectMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void mxrlon$remember(CallbackInfo ci) {
        Totem.renderer = (ScreenEffectRenderer) (Object) this;
    }

    @Inject(method = "renderItemActivationAnimation", at = @At("HEAD"), cancellable = true)
    private void mxrlon$hide(PoseStack pose, float partialTick, SubmitNodeCollector collector, CallbackInfo ci) {
        if (Config.data.enabled && Config.data.popSize <= 0f) ci.cancel();
    }

    @WrapOperation(method = "renderItemActivationAnimation", require = 0,
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V"))
    private void mxrlon$size(PoseStack pose, float x, float y, float z, Operation<Void> original) {
        float s = Config.data.enabled ? Config.data.popSize : 1f;
        original.call(pose, x * s, y * s, z * s);
    }

    @WrapOperation(method = "renderItemActivationAnimation", require = 0,
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V"))
    private void mxrlon$move(PoseStack pose, float x, float y, float z, Operation<Void> original) {
        boolean on = Config.data.enabled;
        original.call(pose, x + (on ? Config.data.popX * 4f : 0f), y + (on ? Config.data.popY * 3f : 0f), z);
    }
}
