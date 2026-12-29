package de.mxrlon.gui;

import com.mojang.blaze3d.platform.InputConstants;
import de.mxrlon.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.item.Items;

public class AutoTextScreen extends BaseScreen {
    private static final int ROWS = 6;
    private Config.Macro recording;
    private int page;

    public AutoTextScreen(Screen parent) {
        super("Auto-Text", parent);
        large(Icon.item(Items.WRITABLE_BOOK), "Befehle und Texte auf Tasten");
    }

    private String keyName(Config.Macro macro) {
        if (recording == macro) return "Taste drücken...";
        if (macro.key < 0) return "Keine Taste";
        return ((macro.mods & 2) != 0 ? "Strg+" : "") + ((macro.mods & 4) != 0 ? "Alt+" : "")
                + ((macro.mods & 1) != 0 ? "Shift+" : "")
                + InputConstants.Type.KEYSYM.getOrCreate(macro.key).getDisplayName().getString();
    }

    @Override
    protected void init() {
        super.init();
        var macros = Config.data.macros;
        int pages = Math.max(1, (macros.size() + ROWS - 1) / ROWS);
        page = Math.floorMod(page, pages);
        for (int i = page * ROWS; i < Math.min(macros.size(), (page + 1) * ROWS); i++) {
            Config.Macro macro = macros.get(i);
            int y = top + 44 + (i % ROWS) * 28;
            EditBox box = new EditBox(font, left + 14, y + 2, 270, 18, Ui.text("Text"));
            box.setMaxLength(256);
            box.setHint(Ui.text("/spawn"));
            box.setValue(macro.text);
            box.setResponder(value -> macro.text = value);
            addRenderableWidget(box);
            addRenderableWidget(new FlatButton(left + 290, y, 112, 22, () -> keyName(macro), () -> {
                setFocused(null);
                recording = macro;
            }));
            addRenderableWidget(new FlatButton(left + 406, y, 22, 22, () -> "x", () -> {
                macros.remove(macro);
                recording = null;
                rebuildWidgets();
            }));
        }
        addRenderableWidget(new FlatButton(left + 14, top + 218, 130, 22, () -> "+ Neu", () -> {
            macros.add(new Config.Macro());
            page = (macros.size() - 1) / ROWS;
            rebuildWidgets();
        }));
        if (pages > 1) addRenderableWidget(new FlatButton(left + 298, top + 218, 130, 22,
                () -> "Seite " + (page + 1) + "/" + pages, () -> {
                    page++;
                    rebuildWidgets();
                }));
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY) {
        if (Config.data.macros.isEmpty())
            g.drawString(font, Ui.text("Klick auf + Neu, schreib z. B. /spawn und wähle eine Taste."), left + 14, top + 50, GRAY);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (recording == null) return super.keyPressed(event);
        int key = event.key();
        if (key == 256) { // Esc entfernt die Taste
            recording.key = -1;
            recording = null;
        } else if (key >= 0 && (key < 340 || key > 347)) {
            recording.key = key;
            recording.mods = event.modifiers() & 7;
            recording = null;
        }
        return true;
    }
}
