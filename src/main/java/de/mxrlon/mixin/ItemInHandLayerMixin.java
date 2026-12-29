package de.mxrlon.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import de.mxrlon.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemInHandLayer.class)
public class ItemInHandLayerMixin {
    @WrapOperation(method = "submitArmWithItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"))
    private void mxrlon$scale(ItemStackRenderState item, PoseStack pose, SubmitNodeCollector collector, int light,
                              int overlay, int outline, Operation<Void> original,
                              @Local(argsOnly = true) ArmedEntityRenderState state,
                              @Local(argsOnly = true) ItemStack stack,
                              @Local(argsOnly = true) HumanoidArm arm) {
        float scale = 1f;
        var player = Minecraft.getInstance().player;
        if (player != null && state instanceof AvatarRenderState avatar && avatar.id == player.getId()) {
            scale = Config.scale(arm == state.mainArm ? Config.data.mainHand : Config.data.offHand, stack);
        }
        pose.pushPose();
        pose.scale(scale, scale, scale);
        original.call(item, pose, collector, light, overlay, outline);
        pose.popPose();
    }
}
