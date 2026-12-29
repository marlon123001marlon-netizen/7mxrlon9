package de.mxrlon;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/** Eigene Befehle und Texte auf Tasten. Ein Tastendruck sendet genau eine Nachricht. */
public class AutoText {
    private static final Set<Config.Macro> HELD = Collections.newSetFromMap(new IdentityHashMap<>());

    private static boolean down(Minecraft mc, int key) {
        return InputConstants.isKeyDown(mc.getWindow(), key);
    }

    private static int mods(Minecraft mc) {
        int mods = 0;
        if (down(mc, GLFW.GLFW_KEY_LEFT_SHIFT) || down(mc, GLFW.GLFW_KEY_RIGHT_SHIFT)) mods |= 1;
        if (down(mc, GLFW.GLFW_KEY_LEFT_CONTROL) || down(mc, GLFW.GLFW_KEY_RIGHT_CONTROL)) mods |= 2;
        if (down(mc, GLFW.GLFW_KEY_LEFT_ALT) || down(mc, GLFW.GLFW_KEY_RIGHT_ALT)) mods |= 4;
        return mods;
    }

    static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null) return;
            for (Config.Macro macro : Config.data.macros) {
                // Zusatztasten müssen nur dann passen, wenn welche eingestellt sind (Sprinten mit Strg stört nicht)
                boolean now = macro.key >= 0 && down(mc, macro.key) && (mods(mc) & macro.mods) == macro.mods;
                if (!now) {
                    HELD.remove(macro);
                    continue;
                }
                if (!HELD.add(macro) || mc.screen != null || !Config.data.enabled) continue;
                String text = macro.text.trim();
                if (text.startsWith("/") && text.length() > 1) mc.player.connection.sendCommand(text.substring(1));
                else if (!text.isEmpty() && !text.startsWith("/")) mc.player.connection.sendChat(text);
            }
        });
    }
}
