package net.yourname.survivaltutorial;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.ResourceLocation;

/**
 * Stores the tutorial state for a single player.
 *
 * <p>Uses Fabric's AttachmentRegistry with persistent + copyOnDeath so that:
 * <ul>
 *   <li>Progress survives quitting and reopening the world</li>
 *   <li>Progress survives restarting the game or the computer</li>
 *   <li>Progress survives death (copyOnDeath)</li>
 *   <li>Each player has their own independent progress (attached to the Entity)</li>
 * </ul>
 */
public final class TutorialData {

    // ── Codec for serialization ──────────────────────────────────────────
    public static final Codec<TutorialData> CODEC = RecordCodecBuilder.create(instance ->
        instance.group(
            Codec.INT.fieldOf("step").forGetter(d -> d.currentStep),
            Codec.BOOL.fieldOf("completed").forGetter(d -> d.completed),
            Codec.BOOL.fieldOf("visible").forGetter(d -> d.visible)
        ).apply(instance, TutorialData::new)
    );

    // ── Fabric Attachment ────────────────────────────────────────────────
    public static final AttachmentType<TutorialData> ATTACHMENT = AttachmentRegistry.create(
        ResourceLocation.fromNamespaceAndPath("survivaltutorial", "tutorial_progress"),
        builder -> builder
            .initializer(TutorialData::defaultState)
            .persistent(CODEC)
            .copyOnDeath()  // progress survives death
    );

    // ── State fields ─────────────────────────────────────────────────────
    /** 0-based ordinal of the current TutorialStep */
    private int currentStep;

    /** Whether the player has completed all 27 steps */
    private boolean completed;

    /** Whether the tutorial HUD overlay is currently shown */
    private boolean visible;

    // ── Constructors ─────────────────────────────────────────────────────
    public TutorialData(int currentStep, boolean completed, boolean visible) {
        this.currentStep = currentStep;
        this.completed = completed;
        this.visible = visible;
    }

    private static TutorialData defaultState() {
        return new TutorialData(0, false, true);
    }

    // ── Accessors ────────────────────────────────────────────────────────
    public TutorialStep getCurrentStep() {
        return TutorialStep.fromOrdinal(currentStep);
    }

    public boolean isCompleted() { return completed; }
    public boolean isVisible()   { return visible; }

    // ── Mutators ─────────────────────────────────────────────────────────

    /**
     * Advance to the next step.  If this was the last step, mark as completed.
     */
    public void advance() {
        TutorialStep step = getCurrentStep();
        if (step.isLast()) {
            completed = true;
        } else {
            currentStep = step.next().ordinal();
        }
    }

    /** Skip forward one step (same as advance, used by the GUI). */
    public void skipForward() {
        advance();
    }

    /** Jump back one step. */
    public void skipBackward() {
        TutorialStep prev = getCurrentStep().previous();
        if (prev != null) {
            currentStep = prev.ordinal();
            completed = false;
        }
    }

    /** Jump to a specific step by ordinal. */
    public void jumpTo(int stepOrdinal) {
        this.currentStep = Math.max(0, Math.min(stepOrdinal, TutorialStep.TOTAL - 1));
        this.completed = false;
        this.visible = true;
    }

    /** Completely reset the tutorial to the first step. */
    public void reset() {
        this.currentStep = 0;
        this.completed = false;
        this.visible = true;
    }

    public void setVisible(boolean visible) { this.visible = visible; }
}
