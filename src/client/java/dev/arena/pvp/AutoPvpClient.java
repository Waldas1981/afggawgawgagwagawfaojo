package dev.arena.pvp;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class AutoPvpClient implements ClientModInitializer {
    static final CombatController AI = new CombatController();
    private KeyBinding menu, stop;

    @Override public void onInitializeClient() {
        menu = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.autopvp.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_BRACKET, "category.autopvp"));
        stop = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.autopvp.stop", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_BACKSLASH, "category.autopvp"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            try {
                while (stop.wasPressed()) AI.stop(client, "Emergency stop");
                while (menu.wasPressed()) if (client.currentScreen == null) client.setScreen(new Dashboard(AI));
                AI.tick(client);
            } catch (RuntimeException ex) {
                AI.stop(client, "Error: " + ex.getClass().getSimpleName() + " (see log)");
                org.slf4j.LoggerFactory.getLogger("autopvp").error("AI stopped after error", ex);
            }
        });
    }
}
