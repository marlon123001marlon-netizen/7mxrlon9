package de.mxrlon.gui;

import de.mxrlon.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import de.mxrlon.Totem;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class TotemScreen extends BaseScreen {
    public TotemScreen(Screen parent) {
        super("Totem Pop Size", parent);
        large(Icon.item(Items.TOTEM_OF_UNDYING), "Bildschirm-Animation");
    }

    @Override
    protected void init() {
        super.init();
        var d = Config.data;
        toggle("Totem Pop", () -> d.popSize > 0f, () -> d.popSize = d.popSize > 0f ? 0f : 1f);
        addRenderableWidget(new Slider(left + 16, top + 48, 150, "Pop-Größe (0 = aus)", 0f, 2f, () -> d.popSize, v -> d.popSize = v));
        addRenderableWidget(new Slider(left + 16, top + 80, 150, "Höhe", -1f, 1f, () -> d.popY, v -> d.popY = v));
        addRenderableWidget(new Slider(left + 16, top + 112, 150, "Seite", -1f, 1f, () -> d.popX, v -> d.popX = v));
        addRenderableWidget(new Slider(left + 16, top + 144, 150, "Partikel-Größe", 0.1f, 3f,
                () -> d.particleSize, v -> d.particleSize = v));
        addRenderableWidget(new FlatButton(left + 16, top + 180, 150, 22, () -> "Im Spiel testen", () -> {
            var effects = Totem.renderer;
            minecraft.setScreen(null);
            if (effects != null) effects.displayItemActivation(new ItemStack(Items.TOTEM_OF_UNDYING), RandomSource.create());
        }).icon(Icon.item(Items.TOTEM_OF_UNDYING)));
        addRenderableWidget(new FlatButton(left + 16, top + 214, 150, 22, () -> "Zurücksetzen", () -> {
            d.popSize = 1f;
            d.popX = 0f;
            d.popY = 0f;
            d.particleSize = 1f;
        }));
    }

    @Override
    protected void renderContent(net.minecraft.client.gui.GuiGraphics g, int mouseX, int mouseY) {
        var d = Config.data;
        Ui.panel(g, left + 8, top + 40, 166, 202);
        Ui.panel(g, left + 180, top + 40, 252, 202);
        g.drawString(font, Ui.text("Pop " + Math.round(d.popSize * 100) + " %"), left + 188, top + 48, GRAY);
        if (d.popSize <= 0f) return;
        g.enableScissor(left + 181, top + 60, left + 431, top + 241);
        g.pose().pushMatrix();
        g.pose().translate(left + 306 + d.popX * 80, top + 141 - d.popY * 60);
        g.pose().scale(5f * d.popSize, 5f * d.popSize);
        g.renderItem(new ItemStack(Items.TOTEM_OF_UNDYING), -8, -8);
        g.pose().popMatrix();
        g.disableScissor();
    }
}
