package net.yourname.survivaltutorial.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.yourname.survivaltutorial.TutorialCommandPayload;
import net.yourname.survivaltutorial.TutorialStep;

/**
 * Full-screen tutorial guide.
 *
 * <p>Shows the current step's full instructions and provides controls:
 * <ul>
 *   <li>◀ Previous step (skip backward)</li>
 *   <li>Skip ▶ (skip forward)</li>
 *   <li>Reset tutorial</li>
 *   <li>Close</li>
 * </ul>
 *
 * <p>Open this screen with the keybind or from the /tutorial command on the client.
 */
public class TutorialGuiScreen extends Screen {

    private static final int BG_COLOR       = 0xCC111111;
    private static final int PANEL_COLOR     = 0xDD1A1A2E;
    private static final int BORDER_COLOR    = 0xFFFFAA00;
    private static final int TITLE_COLOR     = 0xFFFFD700;
    private static final int TEXT_COLOR      = 0xFFEEEEEE;
    private static final int DIM_COLOR       = 0xFF888888;

    public TutorialGuiScreen() {
        super(Component.literal("Survival Tutorial"));
    }

    @Override
    protected void init() {
        super.init();

        int panelW = Math.min(460, this.width - 40);
        int panelH = Math.min(300, this.height - 60);
        int panelX = (this.width  - panelW) / 2;
        int panelY = (this.height - panelH) / 2;

        int btnY   = panelY + panelH - 30;
        int btnW   = 90;
        int btnH   = 20;
        int btnGap = 8;

        // "◀ Previous"
        this.addRenderableWidget(Button.builder(
            Component.literal("◀ Previous"),
            btn -> {
                sendCommand(TutorialCommandPayload.Action.SKIP_BACKWARD);
                this.minecraft.gui.setScreen(new TutorialGuiScreen()); // refresh
            }
        ).bounds(panelX + btnGap, btnY, btnW, btnH).build());

        // "Skip ▶"
        this.addRenderableWidget(Button.builder(
            Component.literal("Skip ▶"),
            btn -> {
                sendCommand(TutorialCommandPayload.Action.SKIP_FORWARD);
                this.minecraft.gui.setScreen(new TutorialGuiScreen());
            }
        ).bounds(panelX + btnGap + btnW + btnGap, btnY, btnW, btnH).build());

        // "Reset"
        this.addRenderableWidget(Button.builder(
            Component.literal("Reset Tutorial"),
            btn -> {
                sendCommand(TutorialCommandPayload.Action.RESET);
                this.minecraft.gui.setScreen(new TutorialGuiScreen());
            }
        ).bounds(panelX + btnGap + (btnW + btnGap) * 2, btnY, btnW + 20, btnH).build());

        // "Close"
        this.addRenderableWidget(Button.builder(
            Component.literal("Close"),
            btn -> this.onClose()
        ).bounds(panelX + panelW - btnW - btnGap, btnY, btnW, btnH).build());
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        // Dim the background
        gfx.fill(0, 0, this.width, this.height, 0x88000000);

        int panelW = Math.min(460, this.width - 40);
        int panelH = Math.min(300, this.height - 60);
        int panelX = (this.width  - panelW) / 2;
        int panelY = (this.height - panelH) / 2;

        // Panel background
        gfx.fill(panelX, panelY, panelX + panelW, panelY + panelH, PANEL_COLOR);

        // Border
        gfx.fill(panelX,             panelY,              panelX + panelW, panelY + 1,         BORDER_COLOR);
        gfx.fill(panelX,             panelY + panelH - 1, panelX + panelW, panelY + panelH,    BORDER_COLOR);
        gfx.fill(panelX,             panelY,              panelX + 1,      panelY + panelH,    BORDER_COLOR);
        gfx.fill(panelX + panelW -1, panelY,              panelX + panelW, panelY + panelH,    BORDER_COLOR);

        var font = this.font;
        int cx = panelX + 12;
        int cy = panelY + 12;
        int maxW = panelW - 24;

        if (ClientTutorialState.isCompleted()) {
            renderCompleted(gfx, font, cx, cy, maxW);
        } else {
            renderStep(gfx, font, cx, cy, maxW);
        }

        super.render(gfx, mouseX, mouseY, delta);
    }

    private void renderStep(GuiGraphics gfx, net.minecraft.client.gui.Font font, int cx, int cy, int maxW) {
        TutorialStep step = ClientTutorialState.getCurrentStep();

        // Main title
        String mainTitle = "📖 Survival Tutorial Guide";
        gfx.drawCenteredString(font, Component.literal("§6§l" + mainTitle),
            cx + maxW / 2, cy, TITLE_COLOR);
        cy += 14;

        // Progress
        String progress = "Step " + step.getStepNumber() + " of " + TutorialStep.TOTAL;
        gfx.drawCenteredString(font, Component.literal("§e" + progress),
            cx + maxW / 2, cy, 0xFFFFEE00);
        cy += 14;

        // Separator
        gfx.fill(cx, cy, cx + maxW, cy + 1, BORDER_COLOR);
        cy += 6;

        // Step title
        gfx.drawString(font, "§f§l▶ " + step.getTitle(), cx, cy, TEXT_COLOR, false);
        cy += 14;

        // Instruction — word-wrapped
        java.util.List<net.minecraft.util.FormattedCharSequence> wrapped =
            font.split(net.minecraft.network.chat.Component.literal(step.getInstruction()), maxW);

        for (net.minecraft.util.FormattedCharSequence seq : wrapped) {
            gfx.drawString(font, seq, cx, cy, TEXT_COLOR, false);
            cy += 11;
        }

        cy += 6;

        // Controller tip
        gfx.drawString(font, "§7Controller: use the §bOptions§7 button to reopen this guide.",
            cx, cy, DIM_COLOR, false);
        cy += 11;
        gfx.drawString(font, "§7Tip: Objectives complete automatically when detected.",
            cx, cy, DIM_COLOR, false);
    }

    private void renderCompleted(GuiGraphics gfx, net.minecraft.client.gui.Font font, int cx, int cy, int maxW) {
        gfx.drawCenteredString(font, Component.literal("§6§l🏆 Tutorial Complete!"),
            cx + maxW / 2, cy, TITLE_COLOR);
        cy += 16;
        gfx.drawCenteredString(font, Component.literal("§eYou have learned the basics of Minecraft Survival."),
            cx + maxW / 2, cy, TEXT_COLOR);
        cy += 14;
        gfx.drawCenteredString(font, Component.literal("§7Type §b/tutorial reset §7to start over."),
            cx + maxW / 2, cy, DIM_COLOR);
    }

    @Override
    public boolean isPauseScreen() {
        return false; // Don't pause the game when the guide is open
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(null);
    }

    // ── Network helper ────────────────────────────────────────────────────

    private static void sendCommand(TutorialCommandPayload.Action action) {
        ClientPlayNetworking.send(new TutorialCommandPayload(action));
    }
}
