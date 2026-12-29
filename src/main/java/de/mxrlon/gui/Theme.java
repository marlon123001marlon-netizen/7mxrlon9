package de.mxrlon.gui;

import de.mxrlon.Config;
import java.util.List;

public record Theme(String name, int panel, int tile, int hover, int accent, boolean festive) {
    private static Theme of(String name, int panel, int accent, boolean festive) {
        return new Theme(name, 0xD8000000 | panel, 0x26000000 | (accent & 0xFFFFFF),
                0x60000000 | (accent & 0xFFFFFF), accent, festive);
    }

    public static final List<Theme> ALL = List.of(
            of("Sakura", 0x2A1028, 0xFFFF6FB5, false),
            of("Violett", 0x181230, 0xFF8B6CFF, false),
            of("Ozean", 0x0A1C34, 0xFF4DB8FF, false),
            of("Smaragd", 0x0A261F, 0xFF45E0A0, false),
            of("Glut", 0x2C130D, 0xFFFF8A3D, false),
            of("Weihnachten", 0x2A0B10, 0xFFE8404A, true),
            of("Tannenbaum", 0x0A2416, 0xFF3FCB6A, true),
            of("Winterzauber", 0x10203A, 0xFFBDE8FF, true),
            of("Lebkuchen", 0x2A1A0E, 0xFFE0A458, true),
            of("Goldstern", 0x1C1708, 0xFFFFD24A, true),
            of("Mitternacht", 0x0B0B12, 0xFF6E7BFF, false),
            of("Rubin", 0x24060E, 0xFFFF3D71, false),
            of("Minze", 0x0C2224, 0xFF6FF5E0, false),
            of("Graphit", 0x17171B, 0xFFC9CCD6, false),
            of("Lavendel", 0x1E1830, 0xFFC7A6FF, false),
            of("Koralle", 0x2A1416, 0xFFFF7F6E, false),
            of("Türkis", 0x06222A, 0xFF22D3EE, false),
            of("Limette", 0x172408, 0xFFB6F24A, false));

    public static Theme current() {
        return ALL.get(Math.floorMod(Config.data.theme, ALL.size()));
    }
}
