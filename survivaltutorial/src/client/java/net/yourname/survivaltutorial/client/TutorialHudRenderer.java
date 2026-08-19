package net.yourname.survivaltutorial.client;

import net.fabricmc.fabric.api.client.rendering.v1.HudLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.IdentifiedLayer;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.yourname.survivaltutorial.TutorialStep;

/**
 * Draws the tutorial HUD overlay in the top-left corner of the screen.
 *
 * <p>Layout (all on a semi-transparent background):
 * <pre>
 * ┌──────────────────────────────────────────────────────┐
 * │  📖  SURVIVAL TUTORIAL   Step 4 / 27                │
 * │  Craft Sticks                                        │
 * │  Place two planks vertically in the crafting grid.   │
 * │  [▼ Open Guide]  [◀ Prev]  [Skip ▶]                │
 * └──────────────────────────────────────────────────────┘
 * </pre>
 *
 * <p>The overlay is hidden when {@link ClientTutorialState#isVisible()} returns false.
 */
public final class TutorialHudRenderer {

    private static final ResourceLocation LAYER_ID =
        ResourceLocation.fromNamespaceAndPath("survivaltutorial", "tutorial_hud");

    // Layout constants (pixels)
    private static final int X        = 6;
    private static final int Y        = 6;
    private static final int W        = 230;
    private static final int PAD      = 4;
    private static final int LINE_H   = 10;
    private static final int BG_COLOR = 0xAA000000; // semi-transparent black

    private TutorialHudRenderer() {}

    public static void register() {
        HudLayerRegistrationCallback.EVENT.register(layeredDraw ->
            layeredDraw.add(IdentifiedLayer.of(LAYER_ID, TutorialHudRenderer::render))
        );
    }

    private static void render(GuiGraphics gfx, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();

        // Don't render while a screen is open (the tutorial GUI handles its own display)
        if (mc.screen != null) return;

        // Don't render if hidden
        if (!ClientTutorialState.isVisible()) return;

        if (ClientTutorialState.isCompleted()) {
            renderCompleted(gfx);
            return;
        }

        TutorialStep step = ClientTutorialState.getCurrentStep();
        renderStep(gfx, step);
    }

    // ── Step in progress ──────────────────────────────────────────────────

    private static void renderStep(GuiGraphics gfx, TutorialStep step) {
        // Word-wrap the instruction
        Minecraft mc = Minecraft.getInstance();
        var font = mc.font;

        // Header line: "📖 SURVIVAL TUTORIAL    Step X / 27"
        String header = "📖 Survival Tutorial";
        String progress = "Step " + step.getStepNumber() + " / " + TutorialStep.TOTAL;

        // Body lines
        String titleLine = "▶ " + step.getTitle();
        // We wrap the instruction manually at ~38 characters
        java.util.List<String> instructionLines = wrapText(step.getInstruction(), 38);

        // Hint line
        String hintLine = "§7[Open Guide: hold §bOptions§7 / type §b/tutorial§7]";

        int totalLines = 2 + instructionLines.size() + 1; // header + title + instructions + hint
        int boxH = PAD + totalLines * LINE_H + PAD + 1;

        // Draw background
        gfx.fill(X - PAD, Y - PAD, X + W + PAD, Y + boxH, BG_COLOR);
        // Top accent bar (gold)
        gfx.fill(X - PAD, Y - PAD, X + W + PAD, Y - PAD + 1, 0xFFFFAA00);

        int cx = X;
        int cy = Y;

        // Header (gold)
        gfx.drawString(font, "§6" + header, cx, cy, 0xFFFFAA00, false);
        // Progress (right-aligned within box)
        int progressW = font.width(progress);
        gfx.drawString(font, "§e" + progress, cx + W - progressW, cy, 0xFFFFEE00, false);
        cy += LINE_H + 1;

        // Step title (white bold-like)
        gfx.drawString(font, "§f§l" + titleLine, cx, cy, 0xFFFFFFFF, false);
        cy += LINE_H;

        // Instructions (light grey, word-wrapped)
        for (String line : instructionLines) {
            gfx.drawString(font, "§7" + line, cx, cy, 0xFFCCCCCC, false);
            cy += LINE_H;
        }

        // Hint (dim)
        gfx.drawString(font, hintLine, cx, cy, 0xFF888888, false);
    }

    // ── Tutorial complete ─────────────────────────────────────────────────

    private static void renderCompleted(GuiGraphics gfx) {
        var font = Minecraft.getInstance().font;
        String line1 = "§6🏆 Tutorial Complete!";
        String line2 = "§7You know the basics. Happy mining!";
        String line3 = "§7Type §b/tutorial reset §7to restart.";

        int boxH = PAD + 3 * LINE_H + PAD;
        gfx.fill(X - PAD, Y - PAD, X + W + PAD, Y + boxH, BG_COLOR);
        gfx.fill(X - PAD, Y - PAD, X + W + PAD, Y - PAD + 1, 0xFFFFD700);

        gfx.drawString(font, line1, X, Y, 0xFFFFD700, false);
        gfx.drawString(font, line2, X, Y + LINE_H, 0xFFAAAAAA, false);
        gfx.drawString(font, line3, X, Y + LINE_H * 2, 0xFF888888, false);
    }

    // ── Text wrapping ─────────────────────────────────────────────────────

    private static java.util.List<String> wrapText(String text, int maxChars) {
        java.util.List<String> lines = new java.util.ArrayList<>();
        String[] words = text.split(" ");
        StringBuilder current = new StringBuilder();
        for (String word : words) {
            if (current.length() + word.length() + 1 > maxChars && !current.isEmpty()) {
                lines.add(current.toString().trim());
                current = new StringBuilder();
            }
            current.append(word).append(' ');
        }
        if (!current.isEmpty()) lines.add(current.toString().trim());
        return lines;
    }
}
