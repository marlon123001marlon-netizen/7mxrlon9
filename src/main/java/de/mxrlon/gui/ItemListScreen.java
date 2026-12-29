package de.mxrlon.gui;

import de.mxrlon.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

public class ItemListScreen extends BaseScreen {
    public enum Mode { PROTECT, PROTECTED_LIST, SUMMARY, PICK }

    private static final int CELL = 20;
    private int COLS = 18, ROWS = 7, gridX = 10, gridY = 53;
    private final Mode mode;
    private final List<ItemStack> all = new ArrayList<>();
    private final List<ItemStack> shown = new ArrayList<>();
    private String query = "";
    private int scroll = 0;
    private Consumer<ItemStack> picker;

    public ItemListScreen(Screen parent, Mode mode) {
        super(switch (mode) {
            case SUMMARY -> "InvSee Summary";
            case PROTECTED_LIST -> "Gesperrte Items";
            default -> "Item auswählen";
        }, parent);
        this.mode = mode;
        if (mode == Mode.SUMMARY) {
            large(Icon.item(Items.SPYGLASS), "Was bei /invsee gezählt wird");
            COLS = 12;
            gridX = 184;
            gridY = 66;
            ROWS = 7;
        }
        for (var item : BuiltInRegistries.ITEM) {
            if (item != Items.AIR) all.add(new ItemStack(item));
        }
    }

    public ItemListScreen(Screen parent, Consumer<ItemStack> picker) {
        this(parent, Mode.PICK);
        this.picker = picker;
    }

    @Override
    protected void init() {
        super.init();
        EditBox search = new EditBox(font, left + gridX, top + (mode == Mode.SUMMARY ? 46 : 33), COLS * CELL, 16, Component.literal("Suche"));
        search.setHint(Component.literal("Suche (Name oder ID)"));
        search.setValue(query);
        search.setResponder(value -> {
            query = value;
            scroll = 0;
            filter();
        });
        addRenderableWidget(search);
        if (mode == Mode.SUMMARY) {
            var d = Config.data;
            toggle("Summary", () -> d.invsee, () -> d.invsee = !d.invsee);
            option(46, "Item-Namen", () -> d.names, () -> d.names = !d.names);
            option(70, "Bei 0 zeigen", () -> d.showZero, () -> d.showZero = !d.showZero);
            option(94, "Jeder Container", () -> d.everyContainer, () -> d.everyContainer = !d.everyContainer);
            addRenderableWidget(new Slider(left + 14, top + 126, 156, "Hintergrund", 0f, 1f, () -> d.invAlpha, v -> d.invAlpha = v));
            addRenderableWidget(new Slider(left + 14, top + 156, 156, "Grösse", 0.5f, 1.5f, () -> d.invScale, v -> d.invScale = v));
            addRenderableWidget(new FlatButton(left + 14, top + 214, 156, 22, () -> "Listen & Layouts",
                    () -> minecraft.setScreen(new SummaryScreen(this))));
        }
        filter();
    }

    private void option(int y, String name, java.util.function.BooleanSupplier get, Runnable flip) {
        addRenderableWidget(new FlatButton(left + 14, top + y, 156, 22,
                () -> name + ": " + (get.getAsBoolean() ? "an" : "aus"), flip));
    }

    private void filter() {
        String q = query.toLowerCase(Locale.ROOT);
        shown.clear();
        for (ItemStack stack : all) {
            if (mode == Mode.PROTECTED_LIST && !Config.data.protectedItems.contains(Config.id(stack))) continue;
            if (stack.getHoverName().getString().toLowerCase(Locale.ROOT).contains(q) || Config.id(stack).contains(q)) {
                shown.add(stack);
            }
        }
    }

    private int indexAt(double mouseX, double mouseY) {
        int col = (int) Math.floor((mouseX - left - gridX) / CELL);
        int row = (int) Math.floor((mouseY - top - gridY) / CELL);
        if (col < 0 || col >= COLS || row < 0 || row >= ROWS) return -1;
        int index = (scroll + row) * COLS + col;
        return index < shown.size() ? index : -1;
    }

    private boolean marked(String id) {
        return switch (mode) {
            case SUMMARY -> Config.summaryList().contains(Config.summaryKey(id));
            case PICK -> false;
            default -> Config.data.protectedItems.contains(id);
        };
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY) {
        for (int i = scroll * COLS; i < Math.min(shown.size(), (scroll + ROWS) * COLS); i++) {
            int n = i - scroll * COLS;
            int x = left + gridX + (n % COLS) * CELL, y = top + gridY + (n / COLS) * CELL;
            boolean selected = marked(Config.id(shown.get(i)));
            Theme theme = Theme.current();
            Ui.round(g, x, y, 19, 19, 5, i == indexAt(mouseX, mouseY) ? theme.hover() : selected ? theme.tile() : 0x50000000);
            Ui.outline(g, x, y, 19, 19, (theme.accent() & 0xFFFFFF) | (selected ? 0xFF000000 : 0x30000000));
            g.renderItem(shown.get(i), x + 2, y + 2);
        }
        int hovered = indexAt(mouseX, mouseY);
        if (hovered >= 0) g.setTooltipForNextFrame(font, shown.get(hovered).getHoverName(), mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int index = indexAt(event.x(), event.y());
        if (index >= 0 && event.button() == 0) {
            ItemStack stack = shown.get(index);
            if (mode == Mode.PICK) {
                picker.accept(stack.copyWithCount(stack.getMaxStackSize()));
                minecraft.setScreen(parent);
            } else if (mode == Mode.SUMMARY) {
                String key = Config.summaryKey(Config.id(stack));
                if (!Config.summaryList().remove(key)) Config.summaryList().add(key);
            } else {
                String id = Config.id(stack);
                if (!Config.data.protectedItems.remove(id)) Config.data.protectedItems.add(id);
                if (mode == Mode.PROTECTED_LIST) filter();
            }
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        int max = Math.max(0, (shown.size() + COLS - 1) / COLS - ROWS);
        scroll = Math.clamp(scroll - (int) Math.signum(scrollY), 0, max);
        return true;
    }
}
