package de.mxrlon.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import de.mxrlon.Config;
import de.mxrlon.ScaledState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public class ItemEntityRendererMixin {
    @Unique private final RandomSource mxrlon$random = RandomSource.create();

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/item/ItemEntity;Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;F)V", at = @At("TAIL"))
    private void mxrlon$extract(ItemEntity entity, ItemEntityRenderState state, float partialTick, CallbackInfo ci) {
        ((ScaledState) state).mxrlon$setScale(Config.scale(Config.data.dropped, entity.getItem())
                * (Config.data.enabled ? Config.data.lootSize : 1f));
        if (Config.data.enabled && Config.data.fast
                && (Config.data.lootMode == 1 || Config.data.lootMode == 2) && !state.item.isEmpty()
                && state.item.getModelBoundingBox().getZsize() <= 0.0625) {
            var access = (ItemStackRenderStateAccessor) state.item;
            for (int i = 0; i < access.mxrlon$count(); i++) {
                access.mxrlon$layers()[i].prepareQuadList().removeIf(quad -> quad.direction() != Direction.SOUTH);
            }
        }
    }

    @WrapMethod(method = "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V")
    private void mxrlon$submit(ItemEntityRenderState state, PoseStack pose, SubmitNodeCollector collector,
                               CameraRenderState camera, Operation<Void> original) {
        float scale = ((ScaledState) state).mxrlon$getScale();
        pose.pushPose();
        pose.scale(scale, scale, scale);
        var d = Config.data;
        int mode = d.enabled && d.fast && !state.item.isEmpty() ? d.lootMode : 0;
        // Bounding Box nur berechnen, wenn sie gebraucht wird (spart FPS bei vielen Items)
        AABB box = mode >= 2 ? state.item.getModelBoundingBox() : null;
        if (!d.fastShadows && d.enabled) state.shadowPieces.clear();
        if (mode == 2 || mode == 3) {
            float base = -(float) box.minY + 0.0625f;
            float bob = Mth.sin(state.ageInTicks / 10f + state.bobOffset) * 0.1f + 0.1f;
            pose.translate(0f, base + bob, 0f);
            pose.mulPose(camera.orientation);
            ItemEntityRenderer.submitMultipleFromCount(pose, collector, state.lightCoords, state, mxrlon$random, box);
        } else if (mode == 4) {
            pose.translate(0f, 0.04f, 0f);
            pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(90f));
            ItemEntityRenderer.submitMultipleFromCount(pose, collector, state.lightCoords, state, mxrlon$random, box);
        } else {
            original.call(state, pose, collector, camera);
        }
        pose.popPose();
    }
}
