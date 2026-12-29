package de.mxrlon.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import de.mxrlon.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {
    @WrapMethod(method = "renderItem")
    private void mxrlon$scale(LivingEntity entity, ItemStack stack, ItemDisplayContext context, PoseStack pose,
                              SubmitNodeCollector collector, int light, Operation<Void> original) {
        float scale = 1f;
        if (entity == Minecraft.getInstance().player && context.firstPerson()) {
            boolean rightSide = context == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;
            boolean main = rightSide == (entity.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT);
            scale = Config.scale(main ? Config.data.mainHand : Config.data.offHand, stack);
        }
        pose.pushPose();
        pose.scale(scale, scale, scale);
        original.call(entity, stack, context, pose, collector, light);
        pose.popPose();
    }
}
