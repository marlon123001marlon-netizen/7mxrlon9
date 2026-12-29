package de.mxrlon.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class Ui {
    private static final Style FONT = Style.EMPTY.withFont(
            new FontDescription.Resource(Identifier.fromNamespaceAndPath("mxrlon", "ui")));

    public static Component text(String text) {
        return Component.literal(text).withStyle(FONT);
    }

    private static final Identifier CIRCLE = Identifier.fromNamespaceAndPath("mxrlon", "textures/gui/circle.png");
    private static final Identifier RING = Identifier.fromNamespaceAndPath("mxrlon", "textures/gui/ring.png");

    private static void corners(GuiGraphics g, Identifier texture, int x, int y, int w, int h, int r, int color) {
        for (int i = 0; i < 4; i++) {
            boolean east = (i & 1) != 0, south = i > 1;
            g.blit(RenderPipelines.GUI_TEXTURED, texture, east ? x + w - r : x, south ? y + h - r : y,
                    east ? 32f : 0f, south ? 32f : 0f, r, r, 32, 32, 64, 64, color);
        }
    }

    public static void round(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
        r = Math.min(r, Math.min(w, h) / 2);
        corners(g, CIRCLE, x, y, w, h, r, color);
        g.fill(x + r, y, x + w - r, y + r, color);
        g.fill(x, y + r, x + w, y + h - r, color);
        g.fill(x + r, y + h - r, x + w - r, y + h, color);
    }

    /** Dünner Rahmen mit runden Ecken. */
    public static void outline(GuiGraphics g, int x, int y, int w, int h, int color) {
        int r = Math.min(8, Math.min(w, h) / 2);
        corners(g, RING, x, y, w, h, r, color);
        g.fill(x + r, y, x + w - r, y + 1, color);
        g.fill(x + r, y + h - 1, x + w - r, y + h, color);
        g.fill(x, y + r, x + 1, y + h - r, color);
        g.fill(x + w - 1, y + r, x + w, y + h - r, color);
    }

    public static void panel(GuiGraphics g, int x, int y, int w, int h) {
        round(g, x, y, w, h, 8, 0x18FFFFFF);
        g.fill(x + 8, y + 1, x + w - 8, y + 2, 0x24FFFFFF);
        outline(g, x, y, w, h, (Theme.current().accent() & 0xFFFFFF) | 0x50000000);
    }

    /** 3D-Grasblock mit Item darauf. */
    public static void onBlock(GuiGraphics g, ItemStack item, int cx, int y, float block, float scale) {
        g.pose().pushMatrix();
        g.pose().translate(cx, y);
        g.pose().scale(block, block);
        g.renderItem(new ItemStack(Items.GRASS_BLOCK), -8, -6);
        g.pose().scale(0.6f * scale, 0.6f * scale);
        g.renderItem(item, -8, -16 - Math.round(2 / scale));
        g.pose().popMatrix();
    }
}
