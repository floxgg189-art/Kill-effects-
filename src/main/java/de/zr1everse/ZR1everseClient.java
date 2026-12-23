package de.zr1everse;

import de.zr1everse.gui.ZR1everseConfigScreen;
import de.zr1everse.effect.EffectManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class ZR1everseClient implements ClientModInitializer {
    public static final String MOD_ID = "zr1everse";
    private static KeyBinding openMenu;

    @Override
    public void onInitializeClient() {
        ZR1everseConfig.load();

        openMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.zr1everse.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.zr1everse"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.wasPressed()) {
                MinecraftClient mc = MinecraftClient.getInstance();
                mc.setScreen(new ZR1everseConfigScreen(mc.currentScreen));
            }
            EffectManager.tick();
        });
    }
}
