package net.yourname.survivaltutorial.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.yourname.survivaltutorial.TutorialSyncPayload;
import org.lwjgl.glfw.GLFW;

/**
 * Client-side entry point.
 *
 * <p>Registers:
 * <ul>
 *   <li>The keybind to open/close the tutorial guide screen</li>
 *   <li>The HUD overlay renderer</li>
 *   <li>The S2C packet receiver that updates {@link ClientTutorialState}</li>
 * </ul>
 */
public final class SurvivalTutorialClient implements ClientModInitializer {

    /** Keybind: default GRAVE (` / tilde key). Can be rebound in Controls settings. */
    private static final KeyMapping OPEN_GUIDE_KEY = KeyBindingHelper.registerKeyBinding(
        new KeyMapping(
            "key.survivaltutorial.open_guide",   // translation key
            GLFW.GLFW_KEY_GRAVE_ACCENT,          // default: backtick/tilde key
            "key.categories.survivaltutorial"    // category shown in Controls screen
        )
    );

    @Override
    public void onInitializeClient() {
        // Register HUD overlay
        TutorialHudRenderer.register();

        // Register S2C packet receiver — updates client state and triggers HUD refresh
        ClientPlayNetworking.registerGlobalReceiver(TutorialSyncPayload.TYPE,
            (payload, context) -> {
                // Always runs on the render/client thread
                ClientTutorialState.update(
                    payload.stepOrdinal(),
                    payload.completed(),
                    payload.visible()
                );
            }
        );

        // Poll keybind every client tick
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_GUIDE_KEY.consumeClick()) {
                if (client.screen instanceof TutorialGuiScreen) {
                    // If guide is open, close it
                    client.gui.setScreen(null);
                } else {
                    // Open the guide
                    client.gui.setScreen(new TutorialGuiScreen());
                }
            }
        });
    }
}
