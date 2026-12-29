package de.mxrlon.mixin;

import de.mxrlon.Config;
import de.mxrlon.gui.BaseScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphics.class)
public class GuiGraphicsMixin {
    // Kleines rotes Schloss oben rechts in Inventar und Hotbar
    @Inject(method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V", at = @At("TAIL"))
    private void mxrlon$lock(Font font, ItemStack stack, int x, int y, String text, CallbackInfo ci) {
        if (Minecraft.getInstance().screen instanceof BaseScreen || !Config.isProtected(stack)) return;
        GuiGraphics g = (GuiGraphics) (Object) this;
        int red = 0xFFE8303A;
        g.fill(x + 13, y, x + 15, y + 1, red);
        g.fill(x + 12, y + 1, x + 13, y + 3, red);
        g.fill(x + 15, y + 1, x + 16, y + 3, red);
        g.fill(x + 11, y + 3, x + 17, y + 6, red);
    }
}
