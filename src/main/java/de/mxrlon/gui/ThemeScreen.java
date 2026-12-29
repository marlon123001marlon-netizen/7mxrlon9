package de.mxrlon.gui;

import de.mxrlon.Config;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.Items;

public class ThemeScreen extends BaseScreen {
    public ThemeScreen(Screen parent) {
        super("Design", parent);
    }

    @Override
    protected void init() {
        super.init();
        for (int i = 0; i < Theme.ALL.size(); i++) {
            int index = i;
            Theme theme = Theme.ALL.get(i);
            addRenderableWidget(new FlatButton(left + 12 + (i % 3) * 120, top + 34 + (i / 3) * 25, 116, 23,
                    () -> (Config.data.theme == index ? "✔ " : "") + theme.name(),
                    () -> Config.data.theme = index)
                    .icon((g, x, y) -> Ui.round(g, x - 7, y - 7, 14, 14, 7, theme.accent())));
        }
        String[] effects = {"Automatisch", "Schnee", "Blütenblätter", "Sterne", "Blasen", "Keine", "Glühwürmchen", "Regen", "Konfetti"};
        addRenderableWidget(new FlatButton(left + 192, top + 186, 176, 22,
                () -> "Weichzeichner: " + (Config.data.blur ? "an" : "aus"), () -> Config.data.blur = !Config.data.blur));
        addRenderableWidget(new FlatButton(left + 12, top + 186, 176, 22,
                () -> "Effekt: " + effects[Math.floorMod(Config.data.effect, effects.length)],
                () -> Config.data.effect = Math.floorMod(Config.data.effect + 1, effects.length))
                .icon(Icon.item(Items.SNOWBALL)));
    }
}
