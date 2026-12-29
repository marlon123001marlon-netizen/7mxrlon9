package de.mxrlon;

import de.mxrlon.gui.Theme;
import de.mxrlon.mixin.ContainerScreenAccessor;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;

public class InvSee {
    private static String target = "";
    private static long requested;
    private static Screen shownScreen;
    private static String shownName = "";
    private static int scroll;
    private static int boxX, boxY, boxW, boxH;

    private static final class Entry {
        final ItemStack icon;
        int count;
        Entry(ItemStack icon) { this.icon = icon; }
    }

    static void register() {
        ClientSendMessageEvents.COMMAND.register(command -> {
            String[] parts = command.trim().split(" +");
            if (parts.length > 1 && parts[0].toLowerCase(Locale.ROOT).endsWith("invsee")) {
                target = parts[1];
                requested = Util.getMillis();
            }
        });
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof AbstractContainerScreen<?> container) || screen instanceof InventoryScreen) return;
            boolean every = Config.data.everyContainer;
            // AFTER_INIT läuft auch beim Ändern der Fenstergröße: dasselbe Fenster behält die Summary
            if (screen != shownScreen && !every) {
                if (target.isEmpty() || Util.getMillis() - requested > 5000) return;
                shownScreen = screen;
                shownName = target;
                scroll = 0;
                target = "";
            }
            String name = screen == shownScreen ? shownName : screen.getTitle().getString();
            boxW = 0;
            ScreenMouseEvents.allowMouseScroll(screen).register((s, mx, my, horizontal, vertical) -> {
                if (!Config.data.enabled || !Config.data.invsee
                        || mx < boxX || mx >= boxX + boxW || my < boxY || my >= boxY + boxH) return true;
                scroll -= (int) Math.signum(vertical);
                return false;
            });
            ScreenEvents.afterRender(screen).register((s, g, mouseX, mouseY, delta) -> {
                if (Config.data.enabled && Config.data.invsee) draw(g, container, name);
            });
        });
    }

    private static void draw(GuiGraphics g, AbstractContainerScreen<?> screen, String name) {
        var entries = new LinkedHashMap<String, Entry>();
        for (String key : Config.summaryList()) entries.put(key, null);
        for (Slot slot : screen.getMenu().slots) {
            ItemStack stack = slot.getItem();
            if (slot.container instanceof Inventory || stack.isEmpty()) continue;
            String id = Config.summaryKey(Config.id(stack));
            if (!entries.containsKey(id)) continue;
            Entry entry = entries.get(id);
            if (entry == null) entries.put(id, entry = new Entry(stack));
            entry.count += stack.getCount();
        }
        if (Config.data.showZero) entries.replaceAll((key, e) -> e != null ? e : new Entry(new ItemStack(
                BuiltInRegistries.ITEM.getValue(Identifier.parse(key.equals("spear") ? "diamond_spear" : key)))));
        entries.values().removeIf(java.util.Objects::isNull);
        var list = new ArrayList<>(entries.values());
        var font = net.minecraft.client.Minecraft.getInstance().font;
        var pos = (ContainerScreenAccessor) screen;
        float sc = Config.data.invScale;
        int rows = Math.min(list.size(), Math.max(1, (int) ((screen.height - 40) / (18 * sc))));
        int w = Config.data.names ? Math.max(60, Math.min(160, (int) ((pos.mxrlon$left() - 8) / sc))) : 60;
        int x = Math.max(2, pos.mxrlon$left() - Math.round(w * sc) - 4);
        int y = Math.max(2, Math.min(pos.mxrlon$top(), screen.height - Math.round((rows * 18 + 34) * sc)));
        scroll = Math.clamp(scroll, 0, Math.max(0, list.size() - rows));
        boxX = x;
        boxY = y;
        boxW = Math.round(w * sc);
        boxH = Math.round((32 + rows * 18) * sc);
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(sc, sc);
        g.pose().translate(-x, -y);
        de.mxrlon.gui.Ui.round(g, x, y, w, 22 + rows * 18 + (list.size() > rows ? 10 : 0), 8,
                ((int) (Config.data.invAlpha * 255) << 24) | 0x15151C);
        g.drawString(font, font.plainSubstrByWidth(name, w - 12), x + 6, y + 6, 0xFFFFFFFF);
        g.fill(x + 4, y + 18, x + w - 4, y + 19, Theme.current().accent());
        for (int i = 0; i < rows; i++) {
            Entry e = list.get(scroll + i);
            int rowY = y + 21 + i * 18;
            String count = "×" + e.count;
            g.renderItem(e.icon, x + 4, rowY);
            if (Config.data.names) g.drawString(font, font.plainSubstrByWidth(e.icon.getHoverName().getString(),
                    w - 32 - font.width(count)), x + 23, rowY + 4, 0xFFC8C8D0);
            g.drawString(font, count, x + w - 6 - font.width(count), rowY + 4, 0xFFFFC94D);
        }
        if (list.size() > rows) g.drawString(font, (scroll + rows) + "/" + list.size() + " · Mausrad", x + 6,
                y + 22 + rows * 18, 0xFFAAAAB4);
        g.pose().popMatrix();
    }
}
