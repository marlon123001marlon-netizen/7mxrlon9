package de.mxrlon.gui;

import de.mxrlon.Config;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Lautstärke pro Sound, mit Probehören. */
public class SoundScreen extends BaseScreen {
    private static final int ROWS = 6;
    private final List<AbstractWidget> rows = new ArrayList<>();
    private String query = "";
    private int scroll;

    public SoundScreen(Screen parent) {
        super("Sound Controller", parent);
        large(Icon.item(Items.JUKEBOX), "Jeden Sound einzeln einstellen");
    }

    private static String id(SoundEvent sound) {
        return String.valueOf(BuiltInRegistries.SOUND_EVENT.getKey(sound));
    }

    private List<SoundEvent> matches() {
        String q = query.toLowerCase(Locale.ROOT);
        return BuiltInRegistries.SOUND_EVENT.stream().filter(s -> id(s).contains(q))
                .sorted(Comparator.comparing(SoundScreen::id)).toList();
    }

    @Override
    protected void init() {
        super.init();
        rows.clear();
        EditBox search = new EditBox(font, left + 12, top + 40, 300, 16, Ui.text("Suche"));
        search.setHint(Ui.text("Suche, z. B. totem oder explode"));
        search.setValue(query);
        search.setResponder(value -> {
            query = value;
            scroll = 0;
            fill();
        });
        addRenderableWidget(search);
        addRenderableWidget(new FlatButton(left + 320, top + 38, 108, 20, () -> "Alle zurücksetzen", () -> {
            Config.data.sounds.clear();
            fill();
        }));
        fill();
    }

    private void fill() {
        rows.forEach(this::removeWidget);
        rows.clear();
        var list = matches();
        scroll = Math.clamp(scroll, 0, Math.max(0, list.size() - ROWS));
        for (int i = 0; i < Math.min(ROWS, list.size() - scroll); i++) {
            SoundEvent sound = list.get(scroll + i);
            String id = id(sound);
            int y = top + 66 + i * 30;
            rows.add(addRenderableWidget(new Slider(left + 14, y, 340, id.replace("minecraft:", ""), 0f, 2f,
                    () -> Config.data.sounds.getOrDefault(id, 1f), v -> {
                if (v == 1f) Config.data.sounds.remove(id);
                else Config.data.sounds.put(id, v);
            })));
            rows.add(addRenderableWidget(new FlatButton(left + 364, y + 2, 64, 20, () -> "Hören",
                    () -> minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound, 1f, 0.5f)))));
        }
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        scroll -= (int) Math.signum(scrollY) * 3;
        fill();
        return true;
    }
}
