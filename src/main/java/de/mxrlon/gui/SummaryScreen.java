package de.mxrlon.gui;

import de.mxrlon.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;

/** Standard-Liste und eigene Layouts für die InvSee Summary. */
public class SummaryScreen extends BaseScreen {
    private static final int COLS = 11, ROWS = 6;
    private int page, scroll;

    public SummaryScreen(Screen parent) {
        super("InvSee Listen", parent);
    }

    private void select(int index) {
        Config.data.activePreset = index;
        scroll = 0;
        rebuildWidgets();
    }

    @Override
    protected void init() {
        super.init();
        var presets = Config.data.presets;
        int active = Math.clamp(Config.data.activePreset, -1, presets.size() - 1);
        Config.data.activePreset = active;
        int pages = presets.size() / 5 + 1;
        page = Math.floorMod(page, pages);
        for (int row = 0; row < 5; row++) {
            int index = page * 5 + row - 1;
            if (index >= presets.size()) break;
            addRenderableWidget(new FlatButton(left + 10, top + 36 + row * 22, 110, 19,
                    () -> (Config.data.activePreset == index ? "> " : "")
                            + (index < 0 ? "Standard-PvP" : presets.get(index).name),
                    () -> select(index)));
        }
        addRenderableWidget(new FlatButton(left + 10, top + 150, 110, 18, () -> "Seite " + (page + 1) + "/" + pages,
                () -> {
                    page++;
                    rebuildWidgets();
                }));
        addRenderableWidget(new FlatButton(left + 10, top + 172, 110, 20, () -> "+ Neues Layout", () -> {
            presets.add(new Config.Preset("Layout " + (presets.size() + 1)));
            page = presets.size() / 5;
            select(presets.size() - 1);
        }));
        if (active >= 0) {
            EditBox name = new EditBox(font, left + 130, top + 36, 200, 16, Ui.text("Name"));
            name.setValue(presets.get(active).name);
            name.setResponder(value -> presets.get(active).name = value);
            addRenderableWidget(name);
        }
        addRenderableWidget(new FlatButton(left + 130, top + 196, 116, 20, () -> "+ Items",
                () -> minecraft.setScreen(new ItemListScreen(this, ItemListScreen.Mode.SUMMARY))));
        addRenderableWidget(new FlatButton(left + 252, top + 196, 116, 20,
                () -> active < 0 ? "Zurücksetzen" : "Layout löschen", () -> {
                    if (Config.data.activePreset < 0) Config.data.summary = new ArrayList<>(Config.PVP);
                    else presets.remove(Config.data.activePreset);
                    select(-1);
                }));
    }

    private ItemStack icon(String key) {
        String id = key.equals("spear") ? "diamond_spear" : key;
        Identifier parsed = Identifier.tryParse(id);
        return parsed == null ? new ItemStack(Items.BARRIER) : new ItemStack(BuiltInRegistries.ITEM.getValue(parsed));
    }

    private int indexAt(double mouseX, double mouseY) {
        int col = (int) Math.floor((mouseX - left - 130) / 22), row = (int) Math.floor((mouseY - top - 58) / 22);
        if (col < 0 || col >= COLS || row < 0 || row >= ROWS) return -1;
        int index = (scroll + row) * COLS + col;
        return index < Config.summaryList().size() ? index : -1;
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY) {
        var items = Config.summaryList();
        if (Config.data.activePreset < 0) g.drawString(font, Ui.text("Standard-PvP-Liste"), left + 130, top + 40, WHITE);
        for (int i = scroll * COLS; i < Math.min(items.size(), (scroll + ROWS) * COLS); i++) {
            int n = i - scroll * COLS, x = left + 130 + (n % COLS) * 22, y = top + 58 + (n / COLS) * 22;
            Ui.round(g, x, y, 20, 20, 6, Theme.current().tile());
            g.renderItem(icon(items.get(i)), x + 2, y + 2);
        }
        int hovered = indexAt(mouseX, mouseY);
        if (hovered >= 0) g.setTooltipForNextFrame(font, icon(items.get(hovered)).getHoverName(), mouseX, mouseY);
        g.drawString(font, Ui.text("Klick auf ein Item entfernt es"), left + 14, top + H - 13, GRAY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int index = indexAt(event.x(), event.y());
        if (index >= 0) {
            Config.summaryList().remove(index);
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        int max = Math.max(0, (Config.summaryList().size() + COLS - 1) / COLS - ROWS);
        scroll = Math.clamp(scroll - (int) Math.signum(scrollY), 0, max);
        return true;
    }
}
