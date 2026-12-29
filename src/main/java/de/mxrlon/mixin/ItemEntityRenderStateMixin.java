package de.mxrlon.mixin;

import de.mxrlon.ScaledState;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemEntityRenderState.class)
public class ItemEntityRenderStateMixin implements ScaledState {
    @Unique private float mxrlon$scale = 1f;

    @Override public float mxrlon$getScale() { return mxrlon$scale; }
    @Override public void mxrlon$setScale(float scale) { mxrlon$scale = scale; }
}
