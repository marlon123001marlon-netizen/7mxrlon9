package de.mxrlon.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Symbol, um den Punkt (x, y) zentriert, etwa 24 x 20 Pixel groß. */
public interface Icon {
    void draw(GuiGraphics g, int x, int y);

    static Icon item(Item item) {
        return (g, x, y) -> g.renderItem(new ItemStack(item), x - 8, y - 8);
    }

    Icon LOCK = (g, x, y) -> {
        Ui.round(g, x - 5, y - 9, 10, 10, 4, 0xFFD5D8E0);
        g.fill(x - 3, y - 7, x + 3, y, 0xFF2A2030);
        Ui.round(g, x - 8, y - 2, 16, 11, 3, 0xFFFFC23D);
        g.fill(x - 1, y + 1, x + 1, y + 6, 0xFF6B4A00);
    };

    Icon HAND = (g, x, y) -> {
        g.renderItem(new ItemStack(Items.DIAMOND_SWORD), x - 7, y - 11);
        g.fill(x - 3, y + 1, x + 5, y + 6, 0xFFE0AC84);
        g.fill(x + 1, y + 4, x + 10, y + 11, 0xFFC98F69);
        g.fill(x + 5, y + 8, x + 13, y + 12, 0xFF2FA4A4);
    };

    Icon GROUND = (g, x, y) -> {
        g.pose().pushMatrix();
        g.pose().translate(x - 17, y - 12);
        g.pose().scale(1.4f, 1.4f);
        g.renderItem(new ItemStack(Items.END_CRYSTAL), 0, 0);
        g.renderItem(new ItemStack(Items.ELYTRA), 9, 2);
        g.pose().popMatrix();
    };

    Icon LOOT = (g, x, y) -> {
        g.fill(x - 20, y + 7, x + 20, y + 9, 0x80000000);
        g.renderItem(new ItemStack(Items.ELYTRA), x - 20, y - 7);
        g.renderItem(new ItemStack(Items.END_CRYSTAL), x - 8, y - 10);
        g.renderItem(new ItemStack(Items.NETHERITE_SWORD), x + 4, y - 6);
    };
}
