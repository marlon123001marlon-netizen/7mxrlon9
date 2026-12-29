package de.mxrlon.gui;

import de.mxrlon.Config;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainScreen extends BaseScreen {
    private final List<FlatButton> cards = new ArrayList<>();
    private String query = "";
    private static int page = 0;

    public MainScreen() {
        super("7 Mxrlon Essentials", null);
        ownTitle = true;
    }

    private void card(Icon icon, String name, Runnable action) {
        cards.add(addRenderableWidget(new FlatButton(0, 0, 86, 52, () -> name, action).icon(icon)));
    }

    private void layout() {
        int n = 0;
        for (FlatButton card : cards) {
            // Ohne Suche zeigt jede Seite 8 Karten, die Suche findet alle
            card.visible = query.isEmpty() ? cards.indexOf(card) / 8 == page
                    : card.text().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT));
            if (!card.visible) continue;
            card.setPosition(left + 9 + (n % 4) * 92, top + 58 + (n / 4) * 56);
            n++;
        }
    }

    @Override
    protected void init() {
        super.init();
        cards.clear();
        EditBox search = new EditBox(font, left + 14, top + 35, W - 28, 16, Ui.text("Suche"));
        search.setHint(Ui.text("Suche"));
        search.setValue(query);
        search.setResponder(value -> {
            query = value;
            layout();
        });
        addRenderableWidget(search);
        card(Icon.LOCK, "Drop-Schutz", () -> minecraft.setScreen(new ProtectionScreen(this)));
        card(Icon.LOOT, "Dropped Loot", () -> minecraft.setScreen(new LootScreen(this)));
        card(Icon.HAND, "Hand-Items",
                () -> minecraft.setScreen(new ItemScaleScreen(this, true)));
        card(Icon.GROUND, "Boden-Items",
                () -> minecraft.setScreen(new ItemScaleScreen(this, false)));
        card(Icon.item(Items.CHEST), "Inventory Save", () -> minecraft.setScreen(new KitScreen(this)));
        card(Icon.item(Items.SPYGLASS), "InvSee",
                () -> minecraft.setScreen(new ItemListScreen(this, ItemListScreen.Mode.SUMMARY)));
        card(Icon.item(Items.TOTEM_OF_UNDYING), "Totem Pop", () -> minecraft.setScreen(new TotemScreen(this)));
        card(Icon.item(Items.JUKEBOX), "Sounds", () -> minecraft.setScreen(new SoundScreen(this)));
        card(Icon.item(Items.WRITABLE_BOOK), "Auto-Text", () -> minecraft.setScreen(new AutoTextScreen(this)));
        addRenderableWidget(new FlatButton(left + 195, top + 184, 84, 22, () -> "Seite " + (page + 1) + "/2", () -> {
            page = 1 - page;
            layout();
        }));
        addRenderableWidget(new FlatButton(left + 9, top + 184, 182, 22,
                () -> "Mod Enable  ·  " + (Config.data.enabled ? "ON" : "OFF"),
                () -> Config.data.enabled = !Config.data.enabled));
        addRenderableWidget(new FlatButton(left + 285, top + 184, 86, 22, () -> "Design",
                () -> minecraft.setScreen(new ThemeScreen(this))));
        layout();
    }

    @Override
    protected void renderContent(net.minecraft.client.gui.GuiGraphics g, int mouseX, int mouseY) {
        String text = "7 Mxrlon Essentials";
        int accent = Theme.current().accent();
        g.pose().pushMatrix();
        g.pose().translate(left + W / 2f - font.width(Ui.text(text)), top + 9);
        g.pose().scale(2f, 2f);
        int x = 0;
        for (int i = 0; i < text.length(); i++) {
            float part = i / (float) (text.length() - 1); // Verlauf von der Designfarbe nach Weiss
            int color = 0xFF000000 | net.minecraft.util.ARGB.srgbLerp(part, accent, 0xFFFFFFFF) & 0xFFFFFF;
            var letter = Ui.text(String.valueOf(text.charAt(i)));
            g.drawString(font, letter, x, 0, color);
            x += font.width(letter);
        }
        g.pose().popMatrix();
    }
}
