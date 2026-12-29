package de.mxrlon.gui;

import de.mxrlon.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class LootScreen extends BaseScreen {
    private static final String[] NAMES = {"3D Items", "2D Items", "2D zur Kamera", "3D zur Kamera", "Flat Loot"};
    private static final String[] HINTS = {"Wie im Spiel", "Flach, dreht sich", "Flach, schaut dich an",
            "3D, schaut dich an", "Liegt am Boden"};

    public LootScreen(Screen parent) {
        super("Dropped Loot", parent);
        large(Icon.item(Items.ELYTRA), "Darstellung am Boden");
    }

    @Override
    protected void init() {
        super.init();
        var d = Config.data;
        toggle("Dropped Loot", () -> d.fast, () -> d.fast = !d.fast);
        addRenderableWidget(new Slider(left + 302, top + 150, 124, "Gesamtgrösse", 0.5f, 3f,
                () -> d.lootSize, v -> d.lootSize = v));
        addRenderableWidget(new FlatButton(left + 302, top + 180, 124, 22,
                () -> "Schatten: " + (d.fastShadows ? "an" : "aus"), () -> d.fastShadows = !d.fastShadows));
        addRenderableWidget(new FlatButton(left + 302, top + 214, 124, 22, () -> "Zurücksetzen", () -> {
            d.lootSize = 1f;
            d.lootMode = 0;
            d.fastShadows = true;
        }));
        addRenderableWidget(new FlatButton(left + 201, top + 214, 85, 22, () -> "Item-Grösse",
                () -> minecraft.setScreen(new ItemScaleScreen(this, false))));
    }

    private int cardX(int i) { return left + 10 + (i % 3) * 94; }
    private int cardY(int i) { return top + 40 + (i / 3) * 103; }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY) {
        ItemStack totem = new ItemStack(Items.TOTEM_OF_UNDYING);
        int mode = Math.floorMod(Config.data.lootMode, 5);
        for (int i = 0; i < 5; i++) {
            int x = cardX(i), y = cardY(i);
            Ui.panel(g, x, y, 90, 99);
            if (i == mode) {
                Ui.round(g, x, y, 90, 99, 8, Theme.current().hover());
                Ui.outline(g, x, y, 90, 99, Theme.current().accent());
            }
            Ui.onBlock(g, totem, x + 45, y + 42, 2.2f, 1f);
            g.drawCenteredString(font, Ui.text(NAMES[i]), x + 45, y + 72, WHITE);
            g.pose().pushMatrix();
            g.pose().translate(x + 45, y + 85);
            g.pose().scale(0.75f, 0.75f);
            g.drawCenteredString(font, Ui.text(HINTS[i]), 0, 0, GRAY);
            g.pose().popMatrix();
        }
        Ui.panel(g, left + 296, top + 40, 136, 202);
        Ui.onBlock(g, totem, left + 364, top + 90, 3f, Config.data.lootSize);
        g.drawString(font, Ui.text("Aktiv: " + NAMES[mode]), left + 302, top + 134, WHITE);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (int i = 0; i < 5; i++) {
            if (event.x() >= cardX(i) && event.x() < cardX(i) + 90 && event.y() >= cardY(i) && event.y() < cardY(i) + 99) {
                Config.data.lootMode = i;
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }
}
