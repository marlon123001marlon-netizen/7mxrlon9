package de.mxrlon.gui;

import de.mxrlon.Config;
import de.mxrlon.Kits;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class KitScreen extends BaseScreen {
    private static int selected = 0;
    private int page = 0;

    public KitScreen(Screen parent) {
        super("Inventory Save", parent);
        large(Icon.item(Items.CHEST), "Inventare speichern und ansehen");
    }

    private Config.Kit kit() {
        var kits = Config.data.kits;
        if (kits.isEmpty()) return null;
        selected = Math.clamp(selected, 0, kits.size() - 1);
        return kits.get(selected);
    }

    @Override
    protected void init() {
        super.init();
        var kits = Config.data.kits;
        Config.Kit kit = kit();
        page = kit == null ? 0 : selected / 5;
        for (int i = page * 5; i < Math.min(kits.size(), page * 5 + 5); i++) {
            int index = i;
            addRenderableWidget(new FlatButton(left + 10, top + 46 + (i - page * 5) * 22, 92, 19,
                    () -> (selected == index ? "> " : "") + kits.get(index).name,
                    () -> {
                        selected = index;
                        rebuildWidgets();
                    }));
        }
        addRenderableWidget(new FlatButton(left + 10, top + 160, 44, 18, () -> "Hoch", () -> {
            selected = Math.max(0, selected - 1);
            rebuildWidgets();
        }));
        addRenderableWidget(new FlatButton(left + 58, top + 160, 44, 18, () -> "Runter", () -> {
            selected++;
            rebuildWidgets();
        }));
        addRenderableWidget(new FlatButton(left + 10, top + 182, 92, 20, () -> "+ Neues Kit", () -> {
            kits.add(new Config.Kit("Kit " + (kits.size() + 1)));
            selected = kits.size() - 1;
            rebuildWidgets();
        }).icon(Icon.item(Items.CHEST)));
        if (kit == null) return;
        EditBox name = new EditBox(font, left + 122, top + 42, 176, 16, Ui.text("Name"));
        name.setValue(kit.name);
        name.setResponder(value -> kit.name = value);
        addRenderableWidget(name);
        side(46, () -> "Anzeigen: " + (Config.data.activeKit == selected ? "an" : "aus"),
                () -> Config.data.activeKit = Config.data.activeKit == selected ? -1 : selected);
        side(72, () -> "Vergleich: " + (Config.data.compare ? "an" : "aus"), () -> Config.data.compare = !Config.data.compare);
        side(98, () -> "Übernehmen", () -> {
            if (minecraft.player == null) return;
            for (int slot = 0; slot <= 40; slot++) {
                Kits.set(kit, slot, minecraft.player.getInventory().getItem(slot).copy());
            }
        });
        side(124, () -> "Duplizieren", () -> {
            var copy = new Config.Kit(kit.name + " Kopie");
            copy.slots.putAll(kit.slots);
            kits.add(copy);
            selected = kits.size() - 1;
            rebuildWidgets();
        });
        side(150, () -> "Leeren", () -> kit.slots.clear());
        side(176, () -> "Löschen", () -> {
            int active = Config.data.activeKit;
            if (active == selected) Config.data.activeKit = -1;
            else if (active > selected) Config.data.activeKit = active - 1;
            kits.remove(selected);
            rebuildWidgets();
        });
    }

    private void side(int y, java.util.function.Supplier<String> label, Runnable action) {
        addRenderableWidget(new FlatButton(left + 312, top + y, 118, 22, label, action));
    }

    private int slotAt(double mouseX, double mouseY) {
        for (int slot = 0; slot <= 40; slot++) {
            double x = mouseX - left - 122 - Kits.pos(slot)[0], y = mouseY - top - 62 - Kits.pos(slot)[1];
            if (x >= 0 && x < 16 && y >= 0 && y < 16) return slot;
        }
        return -1;
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY) {
        Config.Kit kit = kit();
        if (kit == null) {
            g.drawString(font, Ui.text("Erstelle links dein erstes Kit."), left + 120, top + 90, GRAY);
            return;
        }
        // Der obere Rand des Inventars liegt unter dem Namensfeld
        Kits.draw(g, left + 122, top + 62, kit, false);
        int hovered = slotAt(mouseX, mouseY);
        if (hovered >= 0 && !Kits.get(kit, hovered).isEmpty())
            g.setTooltipForNextFrame(font, Kits.get(kit, hovered), mouseX, mouseY);
        g.drawString(font, Ui.text("Links: Item wählen  Rechts: leeren  Rad: Anzahl  Shift+Klick: verzaubern"),
                left + 122, top + H + 5, GRAY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        Config.Kit kit = kit();
        int slot = kit == null ? -1 : slotAt(event.x(), event.y());
        if (slot < 0) return super.mouseClicked(event, doubleClick);
        if (event.hasShiftDown()) {
            ItemStack stack = Kits.get(kit, slot);
            if (!stack.isEmpty()) minecraft.setScreen(new EnchantScreen(this, kit, slot));
        } else if (event.button() == 1) Kits.set(kit, slot, ItemStack.EMPTY);
        else minecraft.setScreen(new ItemListScreen(this, stack -> Kits.set(kit, slot, stack)));
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        Config.Kit kit = kit();
        int slot = kit == null ? -1 : slotAt(x, y);
        if (slot < 0) return false;
        ItemStack stack = Kits.get(kit, slot);
        if (!stack.isEmpty()) {
            int count = Math.clamp(stack.getCount() + (int) Math.signum(scrollY), 1, stack.getMaxStackSize());
            Kits.set(kit, slot, stack.copyWithCount(count));
        }
        return true;
    }
}
