package de.mxrlon.gui;

import com.mojang.blaze3d.platform.InputConstants;
import de.mxrlon.Config;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public class ProtectionScreen extends BaseScreen {
    private int recording = 0; // 1 = einzeln, 2 = Stack

    public ProtectionScreen(Screen parent) {
        super("Drop-Schutz", parent);
    }

    private String combo(int key, int mods) {
        return ((mods & 2) != 0 ? "Strg + " : "") + ((mods & 4) != 0 ? "Alt + " : "")
                + ((mods & 1) != 0 ? "Shift + " : "")
                + InputConstants.Type.KEYSYM.getOrCreate(key).getDisplayName().getString();
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(new FlatButton(left + 12, top + 34, W - 24, 22,
                () -> "Alles schützen: " + (Config.data.protectAll ? "an" : "aus"),
                () -> Config.data.protectAll = !Config.data.protectAll).icon(Icon.LOCK));
        String[] names = {"Schwerter", "Spitzhacken", "Elytra", "End-Kristalle",
                "Verz. Goldäpfel", "Maces", "Speere", "Shulker"};
        Item[] icons = {Items.DIAMOND_SWORD, Items.DIAMOND_PICKAXE, Items.ELYTRA, Items.END_CRYSTAL,
                Items.ENCHANTED_GOLDEN_APPLE, Items.MACE, Items.DIAMOND_SPEAR, Items.SHULKER_BOX};
        for (int i = 0; i < Config.GROUPS.size(); i++) {
            String group = Config.GROUPS.get(i);
            String name = names[i];
            addRenderableWidget(new FlatButton(left + 12 + (i % 2) * 180, top + 60 + (i / 2) * 27, 176, 23,
                    () -> name + ": " + (Config.data.protectedGroups.contains(group) ? "an" : "aus"),
                    () -> {
                        if (!Config.data.protectedGroups.remove(group)) Config.data.protectedGroups.add(group);
                    }).icon(Icon.item(icons[i])));
        }
        addRenderableWidget(new FlatButton(left + 12, top + 170, 176, 20, () -> "Items wählen",
                () -> minecraft.setScreen(new ItemListScreen(this, ItemListScreen.Mode.PROTECT))).icon(Icon.item(Items.CHEST)));
        addRenderableWidget(new FlatButton(left + 192, top + 170, 176, 20, () -> "Gesperrte",
                () -> minecraft.setScreen(new ItemListScreen(this, ItemListScreen.Mode.PROTECTED_LIST))).icon(Icon.item(Items.BOOK)));
        addRenderableWidget(new FlatButton(left + 12, top + 193, 176, 20,
                () -> recording == 1 ? "Tasten drücken..." : "1x: " + combo(Config.data.unlockKey, Config.data.unlockMods),
                () -> recording = 1).icon(Icon.item(Items.TRIPWIRE_HOOK)));
        addRenderableWidget(new FlatButton(left + 192, top + 193, 176, 20,
                () -> recording == 2 ? "Tasten drücken..." : "Stack: " + combo(Config.data.stackKey, Config.data.stackMods),
                () -> recording = 2).icon(Icon.item(Items.CHEST)));
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (recording == 0) return super.keyPressed(event);
        int key = event.key();
        if (key == 256) {
            recording = 0;
        } else if (key < 340 || key > 347) { // Strg, Alt, Shift allein zählen nicht
            if (recording == 1) {
                Config.data.unlockKey = key;
                Config.data.unlockMods = event.modifiers() & 7;
            } else {
                Config.data.stackKey = key;
                Config.data.stackMods = event.modifiers() & 7;
            }
            recording = 0;
        }
        return true;
    }
}
