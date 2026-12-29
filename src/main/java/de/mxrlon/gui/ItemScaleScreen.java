package de.mxrlon.gui;

import de.mxrlon.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.LinkedHashSet;
import java.util.Map;

/** Grösse am Boden oder in der Hand, mit Vorher/Nachher-Vorschau. */
public class ItemScaleScreen extends BaseScreen {
    private final boolean held;
    private ItemStack stack;
    private int page;

    public ItemScaleScreen(Screen parent, boolean held) {
        super(held ? "Hand-Items" : "Dropped Item Scale", parent);
        this.held = held;
        this.stack = new ItemStack(held ? Items.DIAMOND_SWORD : Items.END_CRYSTAL);
        large(held ? Icon.HAND : Icon.item(Items.END_CRYSTAL), held ? "Item-Grösse in der Hand" : "Item-Grösse am Boden");
    }

    private static ItemStack of(String id) {
        return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(id)));
    }

    private void slider(int y, String label, Map<String, Float> map) {
        String id = Config.id(stack);
        addRenderableWidget(new Slider(left + 140, top + y, 130, label, 0.1f, 5f, () -> map.getOrDefault(id, 1f), v -> {
            if (v == 1f) map.remove(id);
            else map.put(id, v);
        }));
    }

    @Override
    protected void init() {
        super.init();
        var d = Config.data;
        addRenderableWidget(new FlatButton(left + 14, top + 46, 108, 22, () -> "Item wählen",
                () -> minecraft.setScreen(new ItemListScreen(this, picked -> stack = picked.copyWithCount(1)))));
        var edited = new LinkedHashSet<String>();
        if (held) {
            edited.addAll(d.mainHand.keySet());
            edited.addAll(d.offHand.keySet());
        } else edited.addAll(d.dropped.keySet());
        var ids = edited.stream().sorted().toList();
        int pages = Math.max(1, (ids.size() + 4) / 5);
        page = Math.floorMod(page, pages);
        for (int i = page * 5; i < Math.min(ids.size(), page * 5 + 5); i++) {
            ItemStack item = of(ids.get(i));
            addRenderableWidget(new FlatButton(left + 14, top + 90 + (i % 5) * 26, 108, 23,
                    () -> item.getHoverName().getString(), () -> {
                        stack = item;
                        rebuildWidgets();
                    }).icon((g, x, y) -> g.renderItem(item, x - 8, y - 8)));
        }
        if (pages > 1) addRenderableWidget(new FlatButton(left + 14, top + 224, 108, 16,
                () -> "Seite " + (page + 1) + "/" + pages, () -> {
                    page++;
                    rebuildWidgets();
                }));
        if (held) {
            slider(90, "Haupthand", d.mainHand);
            slider(122, "Nebenhand", d.offHand);
        } else slider(90, "Grösse am Boden", d.dropped);
        addRenderableWidget(new FlatButton(left + 140, top + 214, 130, 22, () -> "Zurücksetzen", () -> {
            String id = Config.id(stack);
            if (held) {
                d.mainHand.remove(id);
                d.offHand.remove(id);
            } else d.dropped.remove(id);
        }));
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY) {
        Ui.panel(g, left + 8, top + 40, 120, 202);
        Ui.panel(g, left + 134, top + 40, 142, 202);
        g.drawString(font, Ui.text("Bearbeitet"), left + 14, top + 76, GRAY);
        g.renderItem(stack, left + 140, top + 52);
        g.drawString(font, stack.getHoverName(), left + 162, top + 56, WHITE);
        var map = held ? Config.data.mainHand : Config.data.dropped;
        preview(g, left + 282, "Normal", 1f);
        preview(g, left + 360, "Eingestellt", map.getOrDefault(Config.id(stack), 1f));
    }

    private void preview(GuiGraphics g, int x, String label, float scale) {
        Ui.panel(g, x, top + 40, 72, 202);
        g.drawCenteredString(font, Ui.text(label), x + 36, top + 48, GRAY);
        g.enableScissor(x + 1, top + 62, x + 71, top + 241);
        if (held) {
            // schematische Ich-Ansicht: Arm unten rechts, Item in der Faust
            g.fill(x + 46, top + 188, x + 72, top + 242, 0xFFC98F69);
            g.fill(x + 40, top + 174, x + 62, top + 192, 0xFFE0AC84);
            g.pose().pushMatrix();
            g.pose().translate(x + 40, top + 176);
            g.pose().scale(2.2f * scale, 2.2f * scale);
            g.renderItem(stack, -8, -12);
            g.pose().popMatrix();
        } else Ui.onBlock(g, stack, x + 36, top + 190, 3.4f, scale);
        g.disableScissor();
    }
}
