package net.yourname.survivaltutorial;

/**
 * All 27 tutorial steps in order.
 * Each step has:
 *   - a short title shown in the HUD header
 *   - an instruction line shown below the title (generic, controller-friendly)
 *   - a congratulatory message shown on completion
 */
public enum TutorialStep {

    // ── Step 1 ──────────────────────────────────────────────────────────
    BREAK_LOG(
        "Break a Log",
        "Look at a tree and hold the attack button to break a wood log.",
        "Nice work! You broke your first log."
    ),

    // ── Step 2 ──────────────────────────────────────────────────────────
    OPEN_INVENTORY(
        "Open Your Inventory",
        "Open your inventory to see what you're carrying.",
        "Great! Your inventory holds everything you collect."
    ),

    // ── Step 3 ──────────────────────────────────────────────────────────
    CRAFT_PLANKS(
        "Craft Wooden Planks",
        "In your inventory, move a log into a crafting slot to make planks.",
        "Planks unlocked! These are the building block of everything."
    ),

    // ── Step 4 ──────────────────────────────────────────────────────────
    CRAFT_STICKS(
        "Craft Sticks",
        "Place two planks vertically in the crafting grid to craft sticks.",
        "Sticks crafted! You'll need these for tools."
    ),

    // ── Step 5 ──────────────────────────────────────────────────────────
    CRAFT_CRAFTING_TABLE(
        "Craft a Crafting Table",
        "Fill all four inventory crafting slots with planks (2×2) to make a Crafting Table.",
        "Crafting Table made! This unlocks many more recipes."
    ),

    // ── Step 6 ──────────────────────────────────────────────────────────
    PLACE_CRAFTING_TABLE(
        "Place the Crafting Table",
        "Select the Crafting Table in your hotbar, aim at the ground, and press the place button.",
        "Crafting Table placed! You can now use it to craft bigger items."
    ),

    // ── Step 7 ──────────────────────────────────────────────────────────
    CRAFT_WOODEN_PICKAXE(
        "Craft a Wooden Pickaxe",
        "Use the Crafting Table. Place 3 planks across the top row and 2 sticks down the middle column.",
        "Wooden Pickaxe crafted! Now you can mine stone."
    ),

    // ── Step 8 ──────────────────────────────────────────────────────────
    MINE_STONE(
        "Mine Some Stone",
        "Hold the attack button on a grey stone block to mine it with your pickaxe.",
        "Stone mined! It turned into Cobblestone — that's normal."
    ),

    // ── Step 9 ──────────────────────────────────────────────────────────
    CRAFT_STONE_TOOLS(
        "Craft Stone Tools",
        "At the Crafting Table, replace the planks in pickaxe/axe/shovel recipes with cobblestone.",
        "Stone tools ready! These last much longer than wood ones."
    ),

    // ── Step 10 ──────────────────────────────────────────────────────────
    COLLECT_FOOD(
        "Collect Food",
        "Attack animals like pigs, cows, or chickens to collect food. Or harvest wheat and bake bread.",
        "Food collected! Keep your hunger bar full to regenerate health."
    ),

    // ── Step 11 ──────────────────────────────────────────────────────────
    COOK_FOOD(
        "Cook Food",
        "Craft a Furnace (8 cobblestone in a ring at the Crafting Table), then use it to cook raw meat.",
        "Cooked food ready! Cooked food restores much more hunger."
    ),

    // ── Step 12 ──────────────────────────────────────────────────────────
    BUILD_SHELTER(
        "Build a Basic Shelter",
        "Place blocks to build four walls and a roof over yourself before nightfall. Any block works!",
        "Shelter built! Monsters can't easily reach you inside."
    ),

    // ── Step 13 ──────────────────────────────────────────────────────────
    CRAFT_PLACE_BED(
        "Craft and Place a Bed",
        "At the Crafting Table, use 3 Wool (from sheep) and 3 planks in a row. Place the bed inside your shelter.",
        "Bed placed! Time to get some rest."
    ),

    // ── Step 14 ──────────────────────────────────────────────────────────
    SLEEP(
        "Sleep Through the Night",
        "Approach your bed at night and interact with it to sleep until morning.",
        "Morning! Sleeping also resets your spawn point if you die."
    ),

    // ── Step 15 ──────────────────────────────────────────────────────────
    FIND_IRON(
        "Find Iron Ore",
        "Mine underground (dig down or find a cave). Look for orange-flecked stone — that's iron ore.",
        "Iron found! It's one of the most important resources in the game."
    ),

    // ── Step 16 ──────────────────────────────────────────────────────────
    CRAFT_IRON_PICKAXE(
        "Craft an Iron Pickaxe",
        "Smelt the raw iron in a Furnace to get iron ingots, then use 3 ingots + 2 sticks at the Crafting Table.",
        "Iron Pickaxe! This is fast, durable, and needed to mine diamonds."
    ),

    // ── Step 17 ──────────────────────────────────────────────────────────
    BASIC_MINING(
        "Basic Mining Tips",
        "Mine in a straight tunnel at level Y=11 or lower. Use torches to light the way and mark your path home.",
        "Mining skills unlocked! Now search for diamonds deeper down."
    ),

    // ── Step 18 ──────────────────────────────────────────────────────────
    FIND_DIAMONDS(
        "Find Diamonds",
        "Diamonds generate at Y=−58 to Y=16. Mine near Y=−58 for the best chance. You need an iron pickaxe or better.",
        "Diamonds! These are the gateway to the endgame."
    ),

    // ── Step 19 ──────────────────────────────────────────────────────────
    BUILD_NETHER_PORTAL(
        "Build a Nether Portal",
        "Arrange Obsidian blocks in a 4×5 rectangle frame (no corners needed). Light the inside with a Flint & Steel.",
        "Nether Portal built! The Nether is a dangerous dimension — prepare yourself."
    ),

    // ── Step 20 ──────────────────────────────────────────────────────────
    ENTER_NETHER(
        "Enter the Nether",
        "Walk into the glowing purple portal to travel to the Nether.",
        "Welcome to the Nether! It's a hellish dimension full of danger and treasure."
    ),

    // ── Step 21 ──────────────────────────────────────────────────────────
    FIND_FORTRESS(
        "Find a Nether Fortress",
        "Explore the Nether to find a large dark brick structure — a Nether Fortress. Stick to land bridges.",
        "Fortress found! Blazes inside drop Blaze Rods — you need them."
    ),

    // ── Step 22 ──────────────────────────────────────────────────────────
    OBTAIN_BLAZE_RODS(
        "Obtain Blaze Rods",
        "Kill Blazes inside the Nether Fortress. They fly and shoot fireballs — stay mobile and use a sword.",
        "Blaze Rods obtained! Grind them into Blaze Powder — essential for Eyes of Ender."
    ),

    // ── Step 23 ──────────────────────────────────────────────────────────
    FIND_ENDER_PEARLS(
        "Find Ender Pearls",
        "Kill Endermen (tall, dark creatures in the Overworld or Nether). They drop Ender Pearls when defeated.",
        "Ender Pearls obtained! Handle them carefully — they're fragile."
    ),

    // ── Step 24 ──────────────────────────────────────────────────────────
    CRAFT_EYES_OF_ENDER(
        "Craft Eyes of Ender",
        "At the Crafting Table, combine 1 Ender Pearl + 1 Blaze Powder to craft Eyes of Ender. Make at least 12.",
        "Eyes of Ender crafted! These will guide you to the stronghold."
    ),

    // ── Step 25 ──────────────────────────────────────────────────────────
    FIND_STRONGHOLD(
        "Find the Stronghold",
        "Throw an Eye of Ender into the sky — it floats toward the stronghold. Follow it (some will break). Dig down when it drops.",
        "Stronghold found! The End Portal is inside — activate it with Eyes of Ender."
    ),

    // ── Step 26 ──────────────────────────────────────────────────────────
    ENTER_THE_END(
        "Enter the End",
        "Find the End Portal room in the stronghold. Fill all 12 frame blocks with Eyes of Ender, then jump in.",
        "You're in the End! Defeat the Ender Dragon to complete the game."
    ),

    // ── Step 27 ──────────────────────────────────────────────────────────
    DEFEAT_ENDER_DRAGON(
        "Defeat the Ender Dragon",
        "Destroy the purple End Crystals on obsidian pillars (they heal the dragon), then attack the dragon's head when it swoops.",
        "🎉 YOU WIN! You have completed Minecraft! The credits will play — thank you for playing!"
    );

    // ─────────────────────────────────────────────────────────────────────
    public static final TutorialStep[] VALUES = values();
    public static final int TOTAL = VALUES.length;

    private final String title;
    private final String instruction;
    private final String congratsMessage;

    TutorialStep(String title, String instruction, String congratsMessage) {
        this.title = title;
        this.instruction = instruction;
        this.congratsMessage = congratsMessage;
    }

    public String getTitle() { return title; }
    public String getInstruction() { return instruction; }
    public String getCongratsMessage() { return congratsMessage; }

    /** 1-based display number, e.g. 1 for BREAK_LOG */
    public int getStepNumber() { return ordinal() + 1; }

    /** True when this is the very last step */
    public boolean isLast() { return ordinal() == VALUES.length - 1; }

    /** Returns the next step, or null if this is the last one */
    public TutorialStep next() {
        int next = ordinal() + 1;
        return next < VALUES.length ? VALUES[next] : null;
    }

    /** Returns the previous step, or null if this is the first one */
    public TutorialStep previous() {
        int prev = ordinal() - 1;
        return prev >= 0 ? VALUES[prev] : null;
    }

    /** Decode from a saved integer (0-based ordinal). Returns BREAK_LOG if out of range. */
    public static TutorialStep fromOrdinal(int ordinal) {
        if (ordinal < 0 || ordinal >= VALUES.length) return BREAK_LOG;
        return VALUES[ordinal];
    }
}
