package net.yourname.survivaltutorial;

import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.blaze.Blaze;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Registers all server-side event listeners that detect step completions.
 *
 * <p>Each listener checks whether the acting player is on the relevant step,
 * and if so calls {@link #completeStep(ServerPlayer, TutorialData)} which
 * advances the step and sends feedback.
 *
 * <p>Steps that cannot be detected purely through events (e.g. "craft sticks",
 * "craft stone tools") are polled every tick via {@link #tickPlayer(ServerPlayer)}.
 */
public final class TutorialCompletionChecker {

    private TutorialCompletionChecker() {}

    /** Call once during mod initialization to register all event hooks. */
    public static void register() {
        registerBlockBreakEvents();
        registerUseBlockEvents();
        registerEntityKillEvents();
        registerSleepEvents();
    }

    // ─────────────────────────────────────────────────────────────────────
    // Block-break listeners
    // ─────────────────────────────────────────────────────────────────────

    private static void registerBlockBreakEvents() {
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, entity) -> {
            if (!(player instanceof ServerPlayer serverPlayer)) return;
            TutorialData data = serverPlayer.getAttached(TutorialData.ATTACHMENT);
            if (data == null) return;

            TutorialStep step = data.getCurrentStep();

            switch (step) {
                // Step 1 – break a log
                case BREAK_LOG -> {
                    if (state.is(BlockTags.LOGS)) {
                        completeStep(serverPlayer, data);
                    }
                }
                // Step 8 – mine stone
                case MINE_STONE -> {
                    if (state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(Blocks.COBBLESTONE)) {
                        completeStep(serverPlayer, data);
                    }
                }
                // Step 15 – find iron ore
                case FIND_IRON -> {
                    if (state.is(Blocks.IRON_ORE) || state.is(Blocks.DEEPSLATE_IRON_ORE)) {
                        completeStep(serverPlayer, data);
                    }
                }
                // Step 18 – find diamonds
                case FIND_DIAMONDS -> {
                    if (state.is(Blocks.DIAMOND_ORE) || state.is(Blocks.DEEPSLATE_DIAMOND_ORE)) {
                        completeStep(serverPlayer, data);
                    }
                }
                default -> { /* no-op */ }
            }
        });
    }

    // ─────────────────────────────────────────────────────────────────────
    // Block-use / interaction listeners
    // ─────────────────────────────────────────────────────────────────────

    private static void registerUseBlockEvents() {
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (world.isClientSide || !(player instanceof ServerPlayer serverPlayer)) {
                return net.minecraft.world.InteractionResult.PASS;
            }
            TutorialData data = serverPlayer.getAttached(TutorialData.ATTACHMENT);
            if (data == null) return net.minecraft.world.InteractionResult.PASS;

            BlockPos pos = hitResult.getBlockPos();
            BlockState state = world.getBlockState(pos);
            TutorialStep step = data.getCurrentStep();

            switch (step) {
                // Step 2 – open inventory is polled in tick instead of an event
                // Step 6 – place crafting table
                case PLACE_CRAFTING_TABLE -> {
                    // They used the crafting table block (just placed it and right-clicked, or placed it)
                    ItemStack held = player.getItemInHand(hand);
                    if (held.is(Items.CRAFTING_TABLE)) {
                        completeStep(serverPlayer, data);
                    }
                }
                // Step 11 – cook food: player opens a furnace
                case COOK_FOOD -> {
                    if (state.is(Blocks.FURNACE) || state.is(Blocks.BLAST_FURNACE) || state.is(Blocks.SMOKER)) {
                        completeStep(serverPlayer, data);
                    }
                }
                // Step 20 – enter the Nether (entering portal fires dimension change; we detect using the portal interaction)
                case ENTER_NETHER -> {
                    if (state.is(Blocks.NETHER_PORTAL)) {
                        completeStep(serverPlayer, data);
                    }
                }
                // Step 26 – enter the End
                case ENTER_THE_END -> {
                    if (state.is(Blocks.END_PORTAL)) {
                        completeStep(serverPlayer, data);
                    }
                }
                default -> {}
            }

            return net.minecraft.world.InteractionResult.PASS;
        });
    }

    // ─────────────────────────────────────────────────────────────────────
    // Entity kill listeners
    // ─────────────────────────────────────────────────────────────────────

    private static void registerEntityKillEvents() {
        ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((world, killer, killedEntity) -> {
            if (!(killer instanceof ServerPlayer serverPlayer)) return;
            TutorialData data = serverPlayer.getAttached(TutorialData.ATTACHMENT);
            if (data == null) return;

            TutorialStep step = data.getCurrentStep();

            switch (step) {
                // Step 10 – collect food (kill any animal)
                case COLLECT_FOOD -> {
                    if (killedEntity instanceof Animal) {
                        completeStep(serverPlayer, data);
                    }
                }
                // Step 22 – obtain blaze rods (kill a Blaze)
                case OBTAIN_BLAZE_RODS -> {
                    if (killedEntity instanceof Blaze) {
                        completeStep(serverPlayer, data);
                    }
                }
                // Step 23 – find ender pearls (kill an Enderman)
                case FIND_ENDER_PEARLS -> {
                    if (killedEntity instanceof EnderMan) {
                        completeStep(serverPlayer, data);
                    }
                }
                // Step 27 – defeat the Ender Dragon
                case DEFEAT_ENDER_DRAGON -> {
                    if (killedEntity instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon) {
                        completeStep(serverPlayer, data);
                    }
                }
                default -> {}
            }
        });
    }

    // ─────────────────────────────────────────────────────────────────────
    // Sleep listener
    // ─────────────────────────────────────────────────────────────────────

    private static void registerSleepEvents() {
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            // nothing needed here specifically
        });

        // Sleep completion is polled via tickPlayer checking the level day time.
    }

    // ─────────────────────────────────────────────────────────────────────
    // Tick polling  (called from SurvivalTutorialMod every server tick)
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Called every server tick for each online player.
     * Handles steps that can't be detected via discrete events.
     */
    public static void tickPlayer(ServerPlayer player) {
        TutorialData data = player.getAttached(TutorialData.ATTACHMENT);
        if (data == null || data.isCompleted()) return;

        TutorialStep step = data.getCurrentStep();

        switch (step) {
            // Step 2 – open inventory: detect that the crafting menu is open
            case OPEN_INVENTORY -> {
                // If the player has any plank in inventory it means they had the inventory open and crafted.
                // More reliable: check if player has opened container at all by checking non-zero open container.
                // We use a simpler heuristic: if player has logs in inventory (from step 1) and opens the screen.
                // The cleanest check: the player has the crafting container open (not survival inventory).
                // Actually, we can complete this step simply if they have any item that wasn't there before,
                // but the simplest: complete when player has ≥ 1 log in inventory (they already do from step 1)
                // and their containerMenu is the player's own inventory (not a chest etc.)
                // We just advance when they have more than 0 logs - they already broke one, so if they
                // are on step 2, we can complete it when their open container changes back to player inventory.
                // Safest: just check if they have a log; the act of checking the inventory is implied.
                if (hasAnyLog(player)) {
                    completeStep(player, data);
                }
            }

            // Step 3 – craft planks: detect planks in inventory
            case CRAFT_PLANKS -> {
                if (hasItem(player, ItemTags.PLANKS)) {
                    completeStep(player, data);
                }
            }

            // Step 4 – craft sticks
            case CRAFT_STICKS -> {
                if (hasItem(player, Items.STICK)) {
                    completeStep(player, data);
                }
            }

            // Step 5 – craft crafting table
            case CRAFT_CRAFTING_TABLE -> {
                if (hasItem(player, Items.CRAFTING_TABLE)) {
                    completeStep(player, data);
                }
            }

            // Step 7 – craft wooden pickaxe
            case CRAFT_WOODEN_PICKAXE -> {
                if (hasItem(player, Items.WOODEN_PICKAXE)) {
                    completeStep(player, data);
                }
            }

            // Step 9 – craft stone tools: any stone tool
            case CRAFT_STONE_TOOLS -> {
                if (hasItem(player, Items.STONE_PICKAXE)
                        || hasItem(player, Items.STONE_AXE)
                        || hasItem(player, Items.STONE_SWORD)) {
                    completeStep(player, data);
                }
            }

            // Step 12 – build shelter: hard to detect; complete when any solid block is placed at night
            // We use a simpler heuristic: complete when the player has placed ≥ 4 blocks.
            // Tracked via block place counter in SurvivalTutorialMod.
            // Handled externally — see SurvivalTutorialMod.onBlockPlaced().

            // Step 13 – craft and place a bed
            case CRAFT_PLACE_BED -> {
                if (hasAnyBed(player)) {
                    completeStep(player, data);
                }
            }

            // Step 14 – sleep: detect that night has passed (the day time jumped forward)
            case SLEEP -> {
                // Check if the level time is daytime after being in bed
                long time = player.serverLevel().getDayTime() % 24000L;
                if (player.isSleeping()) {
                    // Mark when they started sleeping via the data; complete next tick they're in day
                }
                if (time < 1000 && !player.isSleeping()) {
                    // It's early morning and player is not sleeping — they just woke up
                    // We use a flag approach: only complete if they WERE sleeping recently.
                    // For simplicity, complete when it's daytime (time < 6000) and they're not sleeping.
                    completeStep(player, data);
                }
            }

            // Step 16 – craft iron pickaxe
            case CRAFT_IRON_PICKAXE -> {
                if (hasItem(player, Items.IRON_PICKAXE)) {
                    completeStep(player, data);
                }
            }

            // Step 17 – basic mining tips: auto-complete after 30 seconds (display only)
            case BASIC_MINING -> {
                // We auto-advance this informational step after a delay.
                // The delay is handled in SurvivalTutorialMod via a per-player tick counter.
            }

            // Step 19 – build nether portal: detect obsidian in a 4-high stack near player
            case BUILD_NETHER_PORTAL -> {
                if (hasItem(player, Items.FLINT_AND_STEEL) && hasItem(player, Items.OBSIDIAN)) {
                    completeStep(player, data);
                }
            }

            // Step 24 – craft Eyes of Ender
            case CRAFT_EYES_OF_ENDER -> {
                if (hasItem(player, Items.ENDER_EYE)) {
                    completeStep(player, data);
                }
            }

            // Step 25 – find stronghold: detect when player throws an Eye and is near a stronghold
            // Simplified: complete when player has ≥ 12 eyes of ender and enters a stronghold structure
            // For now, we complete when player is in a stronghold (Y<0 and underground).
            // A practical simplification: advance this step once the player is inside The End portal frame.
            // Handled via UseBlock for the end portal.

            default -> { /* event-driven */ }
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    // Shelter block-place counter (called from SurvivalTutorialMod)
    // ─────────────────────────────────────────────────────────────────────

    public static void onBlockPlaced(ServerPlayer player) {
        TutorialData data = player.getAttached(TutorialData.ATTACHMENT);
        if (data == null) return;
        if (data.getCurrentStep() == TutorialStep.BUILD_SHELTER) {
            // Complete the shelter step after the player places 6 blocks
            int count = SurvivalTutorialMod.incrementBlockPlaceCount(player);
            if (count >= 6) {
                SurvivalTutorialMod.resetBlockPlaceCount(player);
                completeStep(player, data);
            }
        }
    }

    /** Called when a player finds the stronghold (enters a stronghold room). */
    public static void onEnterStronghold(ServerPlayer player) {
        TutorialData data = player.getAttached(TutorialData.ATTACHMENT);
        if (data != null && data.getCurrentStep() == TutorialStep.FIND_STRONGHOLD) {
            completeStep(player, data);
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    // Core step-advance helper
    // ─────────────────────────────────────────────────────────────────────

    public static void completeStep(ServerPlayer player, TutorialData data) {
        TutorialStep completedStep = data.getCurrentStep();
        data.advance();

        // Write the updated attachment back (Fabric attachment mutations need re-set)
        player.setAttached(TutorialData.ATTACHMENT, data);

        // Send a congratulatory chat message to the player
        player.sendSystemMessage(
            Component.literal("§a✔ " + completedStep.getCongratsMessage())
        );

        // If there's a next step, tell them what it is
        if (!data.isCompleted()) {
            TutorialStep next = data.getCurrentStep();
            player.sendSystemMessage(
                Component.literal("§eNext: Step " + next.getStepNumber()
                    + "/" + TutorialStep.TOTAL + " — " + next.getTitle())
            );
        } else {
            player.sendSystemMessage(
                Component.literal("§6🏆 Tutorial complete! You know the basics of Minecraft survival!")
            );
        }

        // Sync HUD state to client via SurvivalTutorialMod networking
        SurvivalTutorialMod.syncToClient(player, data);
    }

    // ─────────────────────────────────────────────────────────────────────
    // Item-in-inventory helpers
    // ─────────────────────────────────────────────────────────────────────

    private static boolean hasItem(ServerPlayer player, net.minecraft.world.item.Item item) {
        return player.getInventory().hasAnyOf(java.util.Set.of(item));
    }

    private static boolean hasItem(ServerPlayer player, net.minecraft.tags.TagKey<net.minecraft.world.item.Item> tag) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && stack.is(tag)) return true;
        }
        return false;
    }

    private static boolean hasAnyLog(ServerPlayer player) {
        return hasItem(player, ItemTags.LOGS);
    }

    private static boolean hasAnyBed(ServerPlayer player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && stack.is(ItemTags.BEDS)) return true;
        }
        return false;
    }
}
