package net.yourname.survivaltutorial.client;

import net.yourname.survivaltutorial.TutorialStep;

/**
 * Holds the tutorial state on the client side.
 * Updated by the S2C sync packet. Shared between the HUD renderer and the GUI screen.
 */
public final class ClientTutorialState {

    private static int stepOrdinal = 0;
    private static boolean completed = false;
    private static boolean visible   = true;

    private ClientTutorialState() {}

    // ── Called by the packet handler ──────────────────────────────────────

    public static void update(int stepOrdinal, boolean completed, boolean visible) {
        ClientTutorialState.stepOrdinal = stepOrdinal;
        ClientTutorialState.completed   = completed;
        ClientTutorialState.visible     = visible;
    }

    // ── Accessors ─────────────────────────────────────────────────────────

    public static TutorialStep getCurrentStep() {
        return TutorialStep.fromOrdinal(stepOrdinal);
    }

    public static boolean isCompleted() { return completed; }
    public static boolean isVisible()   { return visible; }
    public static int getStepOrdinal()  { return stepOrdinal; }
}
