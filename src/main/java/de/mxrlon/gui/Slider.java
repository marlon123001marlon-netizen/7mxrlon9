package de.mxrlon.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class Slider extends AbstractWidget {
    private final String label;
    private final float min, max;
    private final Supplier<Float> get;
    private final Consumer<Float> set;

    public Slider(int x, int y, int w, String label, float min, float max, Supplier<Float> get, Consumer<Float> set) {
        super(x, y, w, 22, Component.literal(label));
        this.label = label;
        this.min = min;
        this.max = max;
        this.get = get;
        this.set = set;
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
        float value = get.get();
        int filled = Math.round((value - min) / (max - min) * width);
        var font = Minecraft.getInstance().font;
        String shown = Math.round(value * 100) + " %";
        g.drawString(font, Ui.text(label), getX(), getY() + 1, BaseScreen.WHITE);
        g.drawString(font, shown, getX() + width - font.width(shown), getY() + 1, BaseScreen.GRAY);
        Ui.round(g, getX(), getY() + 15, width, 4, 2, 0x40FFFFFF);
        Ui.round(g, getX(), getY() + 15, Math.max(4, filled), 4, 2, Theme.current().accent());
        Ui.round(g, getX() + Math.clamp(filled - 4, 0, width - 8), getY() + 13, 8, 8, 4, BaseScreen.WHITE);
    }

    private void update(double mouseX) {
        float part = (float) Math.clamp((mouseX - getX()) / width, 0.0, 1.0);
        set.accept(Math.round((min + part * (max - min)) * 10f) / 10f);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        update(event.x());
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dx, double dy) {
        update(event.x());
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
