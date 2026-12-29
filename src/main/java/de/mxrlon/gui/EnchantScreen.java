package de.mxrlon.gui;

import de.mxrlon.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import de.mxrlon.Kits;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import java.util.Comparator;
import java.util.List;

public class EnchantScreen extends BaseScreen {
    private static final int ROWS = 8;
    private final Config.Kit kit;
    private final int slot;
    private List<Holder.Reference<Enchantment>> list = List.of();
    private int scroll;

    public EnchantScreen(Screen parent, Config.Kit kit, int slot) {
        super("Verzaubern", parent);
        this.kit = kit;
        this.slot = slot;
    }

    @Override
    protected void init() {
        super.init();
        ItemStack stack = Kits.get(kit, slot);
        if (minecraft.level == null) return;
        list = minecraft.level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).listElements()
                .filter(e -> e.value().canEnchant(stack))
                .sorted(Comparator.comparing(e -> e.value().description().getString()))
                .toList();
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY) {
        ItemStack stack = Kits.get(kit, slot);
        g.renderItem(stack, left + W - 50, top + 9);
        if (list.isEmpty()) g.drawString(font, Ui.text("Für dieses Item gibt es keine Verzauberungen."), left + 14, top + 45, GRAY);
        for (int i = 0; i < Math.min(ROWS, list.size() - scroll); i++) {
            var e = list.get(scroll + i);
            int y = top + 34 + i * 22, level = stack.getEnchantments().getLevel(e);
            Ui.round(g, left + 12, y, W - 24, 20, 7, level > 0 ? Theme.current().hover() : Theme.current().tile());
            g.drawString(font, e.value().description(), left + 20, y + 6, WHITE);
            String value = (level == 0 ? "aus" : "Stufe " + level) + " / " + e.value().getMaxLevel();
            g.drawString(font, value, left + W - 20 - font.width(value), y + 6, level > 0 ? WHITE : GRAY);
        }
        g.drawString(font, Ui.text("Links: Stufe hoch  Rechts: runter  Rad: scrollen"), left + 14, top + H - 13, GRAY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int row = (int) Math.floor((event.y() - top - 34) / 22);
        if (row >= 0 && row < ROWS && scroll + row < list.size() && event.x() >= left + 12 && event.x() < left + W - 12) {
            var e = list.get(scroll + row);
            ItemStack stack = Kits.get(kit, slot).copy();
            int max = e.value().getMaxLevel();
            int level = Math.floorMod(stack.getEnchantments().getLevel(e) + (event.button() == 1 ? -1 : 1), max + 1);
            EnchantmentHelper.updateEnchantments(stack, m -> m.set(e, level));
            Kits.set(kit, slot, stack);
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        scroll = Math.clamp(scroll - (int) Math.signum(scrollY), 0, Math.max(0, list.size() - ROWS));
        return true;
    }
}
