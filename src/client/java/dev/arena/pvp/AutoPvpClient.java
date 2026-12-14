package dev.arena.pvp;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.sdl.SDLScancode;

public final class AutoPvpClient implements ClientModInitializer {
    static final CombatController AI = new CombatController();
    private KeyMapping menu, stop;
    @Override public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("autopvp", "general"));
        menu = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.autopvp.menu", InputConstants.Type.KEYBOARD, SDLScancode.SDL_SCANCODE_LEFTBRACKET, category));
        stop = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.autopvp.stop", InputConstants.Type.KEYBOARD, SDLScancode.SDL_SCANCODE_BACKSLASH, category));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            try {
                while (stop.consumeClick()) AI.stop(client, "Emergency stop");
                while (menu.consumeClick()) if (client.gui.screen() == null) client.gui.setScreen(new Dashboard(AI));
                AI.tick(client);
            } catch (RuntimeException ex) {
                AI.stop(client, "Error: " + ex.getClass().getSimpleName() + " (see log)");
                org.slf4j.LoggerFactory.getLogger("autopvp").error("AI stopped after error", ex);
            }
        });
    }
}
