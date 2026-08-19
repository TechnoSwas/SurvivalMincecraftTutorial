package net.yourname.survivaltutorial;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Main mod entry point — registered on both server and client environments.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Registering S2C and C2S packet types</li>
 *   <li>Syncing tutorial state to clients on join</li>
 *   <li>Handling command packets received from clients</li>
 *   <li>Running the per-tick completion checks</li>
 *   <li>Registering the /tutorial command</li>
 * </ul>
 */
public final class SurvivalTutorialMod implements ModInitializer {

    public static final String MOD_ID = "survivaltutorial";

    // Tracks how many blocks a player has placed (for the shelter step)
    private static final Map<UUID, Integer> blockPlaceCounts = new ConcurrentHashMap<>();

    // Per-player tick counter for the "Basic Mining Tips" informational step
    private static final Map<UUID, Integer> miningTipTicks = new ConcurrentHashMap<>();

    // How many ticks to display the "Basic Mining Tips" step before auto-advancing (300 = 15 seconds)
    private static final int MINING_TIP_DURATION_TICKS = 300;

    // How often (in ticks) we run the inventory-check poll (every 20 ticks = 1 second)
    private static final int POLL_INTERVAL = 20;
    private int tickCounter = 0;

    @Override
    public void onInitialize() {
        // 1. Register packet payload types (must happen before any send/receive)
        PayloadTypeRegistry.playS2C().register(TutorialSyncPayload.TYPE, TutorialSyncPayload.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(TutorialCommandPayload.TYPE, TutorialCommandPayload.STREAM_CODEC);

        // 2. Register event listeners that detect step completion
        TutorialCompletionChecker.register();

        // 3. Sync tutorial state to client when player joins the game
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.player;
            // Ensure attachment exists (it will be initialised to default if absent)
            TutorialData data = player.getAttachedOrCreate(TutorialData.ATTACHMENT);
            syncToClient(player, data);

            // Greet the player on first join
            if (data.getCurrentStep() == TutorialStep.BREAK_LOG && !data.isCompleted()) {
                player.sendSystemMessage(Component.literal(
                    "§e📖 Welcome! The §6Survival Tutorial§e is active. "
                    + "It will guide you step-by-step through Minecraft. "
                    + "Type §b/tutorial§e for options."
                ));
            }
        });

        // 4. Handle command packets from the client (GUI button presses)
        ServerPlayNetworking.registerGlobalReceiver(TutorialCommandPayload.TYPE,
            (payload, context) -> {
                context.player().server.execute(() -> {
                    ServerPlayer player = context.player();
                    TutorialData data = player.getAttachedOrCreate(TutorialData.ATTACHMENT);

                    switch (payload.action()) {
                        case SKIP_FORWARD   -> data.skipForward();
                        case SKIP_BACKWARD  -> data.skipBackward();
                        case RESET          -> data.reset();
                        case TOGGLE_VISIBLE -> data.setVisible(!data.isVisible());
                    }

                    player.setAttached(TutorialData.ATTACHMENT, data);
                    syncToClient(player, data);

                    if (payload.action() == TutorialCommandPayload.Action.RESET) {
                        player.sendSystemMessage(Component.literal("§eTutorial reset to Step 1."));
                    }
                });
            });

        // 5. Tick events — poll inventory contents + handle informational step timer
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tickCounter++;
            if (tickCounter % POLL_INTERVAL != 0) return;

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                TutorialData data = player.getAttached(TutorialData.ATTACHMENT);
                if (data == null || data.isCompleted()) continue;

                TutorialStep step = data.getCurrentStep();

                // Auto-advance the "Basic Mining Tips" step after a timer
                if (step == TutorialStep.BASIC_MINING) {
                    int ticks = miningTipTicks.merge(player.getUUID(), POLL_INTERVAL, Integer::sum);
                    if (ticks >= MINING_TIP_DURATION_TICKS) {
                        miningTipTicks.remove(player.getUUID());
                        TutorialCompletionChecker.completeStep(player, data);
                        continue;
                    }
                }

                // Run inventory-based poll checks
                TutorialCompletionChecker.tickPlayer(player);

                // Re-sync HUD every second so client is always up-to-date
                syncToClient(player, data);
            }
        });

        // 6. Register block-place callback for the Shelter step
        net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.AFTER.register(null); // Already done in checker

        // Register block place event for shelter counting
        net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (!world.isClientSide && player instanceof ServerPlayer sp) {
                net.minecraft.world.item.ItemStack held = player.getItemInHand(hand);
                if (!held.isEmpty() && held.getItem() instanceof net.minecraft.world.level.block.Block) {
                    TutorialCompletionChecker.onBlockPlaced(sp);
                }
            }
            return net.minecraft.world.InteractionResult.PASS;
        });

        // 7. Register the /tutorial server command
        net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback.EVENT.register(
            (dispatcher, registryAccess, environment) ->
                dispatcher.register(
                    Commands.literal("tutorial")
                        .then(Commands.literal("reset")
                            .executes(ctx -> {
                                if (ctx.getSource().getEntity() instanceof ServerPlayer player) {
                                    TutorialData data = player.getAttachedOrCreate(TutorialData.ATTACHMENT);
                                    data.reset();
                                    player.setAttached(TutorialData.ATTACHMENT, data);
                                    syncToClient(player, data);
                                    ctx.getSource().sendSuccess(() ->
                                        Component.literal("§eTutorial reset to Step 1."), false);
                                }
                                return 1;
                            })
                        )
                        .then(Commands.literal("show")
                            .executes(ctx -> {
                                if (ctx.getSource().getEntity() instanceof ServerPlayer player) {
                                    TutorialData data = player.getAttachedOrCreate(TutorialData.ATTACHMENT);
                                    data.setVisible(true);
                                    player.setAttached(TutorialData.ATTACHMENT, data);
                                    syncToClient(player, data);
                                    ctx.getSource().sendSuccess(() ->
                                        Component.literal("§eTutorial overlay shown."), false);
                                }
                                return 1;
                            })
                        )
                        .then(Commands.literal("hide")
                            .executes(ctx -> {
                                if (ctx.getSource().getEntity() instanceof ServerPlayer player) {
                                    TutorialData data = player.getAttachedOrCreate(TutorialData.ATTACHMENT);
                                    data.setVisible(false);
                                    player.setAttached(TutorialData.ATTACHMENT, data);
                                    syncToClient(player, data);
                                    ctx.getSource().sendSuccess(() ->
                                        Component.literal("§eTutorial overlay hidden."), false);
                                }
                                return 1;
                            })
                        )
                        .executes(ctx -> {
                            // /tutorial with no arguments: print current step
                            if (ctx.getSource().getEntity() instanceof ServerPlayer player) {
                                TutorialData data = player.getAttachedOrCreate(TutorialData.ATTACHMENT);
                                if (data.isCompleted()) {
                                    ctx.getSource().sendSuccess(() ->
                                        Component.literal("§6🏆 Tutorial complete! Use §b/tutorial reset§6 to restart."), false);
                                } else {
                                    TutorialStep step = data.getCurrentStep();
                                    ctx.getSource().sendSuccess(() ->
                                        Component.literal("§eTutorial: Step " + step.getStepNumber()
                                            + "/" + TutorialStep.TOTAL + " — " + step.getTitle()
                                            + "\n§f" + step.getInstruction()
                                            + "\n§7Use §b/tutorial reset§7 to restart or §b/tutorial hide§7 to hide the overlay."), false);
                                }
                            }
                            return 1;
                        })
                )
        );
    }

    // ─────────────────────────────────────────────────────────────────────
    // Package-internal helpers called by TutorialCompletionChecker
    // ─────────────────────────────────────────────────────────────────────

    /** Send the latest TutorialData state to the given player's client. */
    public static void syncToClient(ServerPlayer player, TutorialData data) {
        if (ServerPlayNetworking.canSend(player, TutorialSyncPayload.TYPE)) {
            ServerPlayNetworking.send(player,
                new TutorialSyncPayload(
                    data.getCurrentStep().ordinal(),
                    data.isCompleted(),
                    data.isVisible()
                )
            );
        }
    }

    /** Increment the shelter block-place counter for a player; returns new count. */
    public static int incrementBlockPlaceCount(ServerPlayer player) {
        return blockPlaceCounts.merge(player.getUUID(), 1, Integer::sum);
    }

    /** Reset the shelter block-place counter (called after step completes). */
    public static void resetBlockPlaceCount(ServerPlayer player) {
        blockPlaceCounts.remove(player.getUUID());
    }
}
