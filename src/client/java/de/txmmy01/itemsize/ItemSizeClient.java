package de.txmmy01.itemsize;

import de.txmmy01.itemsize.config.ItemSizeConfig;
import de.txmmy01.itemsize.gui.ItemSizeConfigScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class ItemSizeClient implements ClientModInitializer {
    private static KeyMapping toggleKey;
    private static KeyMapping menuKey;

    @Override
    public void onInitializeClient() {
        ItemSizeConfig.load();
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.itemsize.toggle", GLFW.GLFW_KEY_G, KeyMapping.Category.MISC));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.itemsize.menu", GLFW.GLFW_KEY_H, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.consumeClick()) {
                ItemSizeConfig.setEnabled(!ItemSizeConfig.isEnabled());
                if (client.player != null) {
                    client.player.displayClientMessage(Component.literal(
                            "ItemSize: " + (ItemSizeConfig.isEnabled() ? "Aktiviert" : "Deaktiviert")), true);
                }
            }
            while (menuKey.consumeClick()) {
                if (client.screen == null) client.setScreen(new ItemSizeConfigScreen(null));
            }
        });
    }
}
