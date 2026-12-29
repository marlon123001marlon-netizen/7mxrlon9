package de.mxrlon;

import com.mojang.blaze3d.platform.InputConstants;
import de.mxrlon.gui.MainScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class Mxrlon implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();
        InvSee.register();
        KitOverlay.register();
        Unlock.register();
        AutoText.register();
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("mxrlon", "main"));
        KeyMapping open = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.mxrlon.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F10, category));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.consumeClick()) {
                if (mc.screen == null) mc.setScreen(new MainScreen());
            }
        });
    }
}
