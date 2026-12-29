package de.mxrlon;

import com.mojang.blaze3d.platform.InputConstants;
import de.mxrlon.mixin.ContainerScreenAccessor;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import org.lwjgl.glfw.GLFW;

public class Unlock {
    public static boolean bypass = false;
    private static boolean wasDown = false;

    private static boolean down(Minecraft mc, int key) {
        return InputConstants.isKeyDown(mc.getWindow(), key);
    }

    private static boolean comboDown(Minecraft mc, int key, int mods) {
        if (key < 0) return false;
        if ((mods & 1) != 0 && !down(mc, GLFW.GLFW_KEY_LEFT_SHIFT) && !down(mc, GLFW.GLFW_KEY_RIGHT_SHIFT)) return false;
        if ((mods & 2) != 0 && !down(mc, GLFW.GLFW_KEY_LEFT_CONTROL) && !down(mc, GLFW.GLFW_KEY_RIGHT_CONTROL)) return false;
        if ((mods & 4) != 0 && !down(mc, GLFW.GLFW_KEY_LEFT_ALT) && !down(mc, GLFW.GLFW_KEY_RIGHT_ALT)) return false;
        return down(mc, key);
    }

    static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null || mc.gameMode == null) return;
            var d = Config.data;
            boolean single = comboDown(mc, d.unlockKey, d.unlockMods);
            boolean whole = comboDown(mc, d.stackKey, d.stackMods);
            // Passen beide, gewinnt die Kombination mit mehr Zusatztasten
            if (single && whole) {
                if (Integer.bitCount(d.stackMods) >= Integer.bitCount(d.unlockMods)) single = false;
                else whole = false;
            }
            boolean now = single || whole;
            boolean stackDrop = whole;
            boolean pressed = now && !wasDown;
            wasDown = now;
            if (!pressed || !Config.data.enabled) return;
            try {
                bypass = true;
                if (mc.screen == null) {
                    if (Config.isProtected(mc.player.getMainHandItem()) && mc.player.drop(stackDrop)) {
                        mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                    }
                } else if (mc.screen instanceof AbstractContainerScreen<?> screen
                        && !(screen instanceof CreativeModeInventoryScreen)) {
                    Slot slot = ((ContainerScreenAccessor) screen).mxrlon$hovered();
                    if (slot != null && Config.isProtected(slot.getItem())) {
                        mc.gameMode.handleInventoryMouseClick(screen.getMenu().containerId, slot.index, stackDrop ? 1 : 0,
                                ClickType.THROW, mc.player);
                    }
                }
            } finally {
                bypass = false;
            }
        });
    }
}
