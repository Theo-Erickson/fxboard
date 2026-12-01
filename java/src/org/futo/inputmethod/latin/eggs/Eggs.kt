// FXboard addition: easter eggs. Typing a trigger phrase offers a reply in the middle
// suggestion slot. The list is in the egg menu's order (handoff/egg-test-bench.html); this file
// holds the eggs the build supports so far. Effects, behavior eggs and the egg menu come later.

package org.futo.inputmethod.latin.eggs

/** What tapping an action egg does. */
enum class EggAction { OPEN_SETTINGS, NIGHT, DAY, CREATIVE }

/** The egg menu's sections, in display order. */
enum class EggCategory(val title: String) {
    VIDEO_GAMES("Video games"),
    TECHNOLOGY("Technology"),
    MAKER("Maker and crafting"),
    MEDIA("Popular media"),
}

/**
 * One phrase that shows an egg.
 *
 * @param phrase lowercase, without apostrophes, single spaces (see EggMatcher.normalize)
 * @param slot what the middle suggestion slot shows
 * @param text what a tap types; null means the slot text
 * @param replace a tap deletes the typed phrase before typing [text]
 * @param action a tap deletes the typed phrase, types nothing and runs this
 */
data class EggTrigger(
    val phrase: String,
    val slot: String,
    val text: String? = null,
    val replace: Boolean = false,
    val action: EggAction? = null,
) {
    val typed: String get() = text ?: slot
}

/**
 * @param series the game or show, shown in the egg menu as a clue; null when there is none or
 *   when it would give the trigger away
 * @param shortTrigger only match at the start of the field or after a sentence end,
 *   for triggers short enough to turn up in normal chat
 */
data class EasterEgg(
    val id: String,
    val category: EggCategory,
    val series: String?,
    val name: String,
    val hint: String,
    val triggers: List<EggTrigger>,
    val shortTrigger: Boolean = false,
)

val EGGS: List<EasterEgg> = listOf(
    // Video games
    EasterEgg("bases", EggCategory.VIDEO_GAMES, "Zero Wing", "All your bases", "Somebody set up us the bomb",
        listOf(EggTrigger("all your bases", "are belong to us"))),
    EasterEgg("creeper", EggCategory.VIDEO_GAMES, "Minecraft", "Creeper", "Something a creeper would want to hear",
        listOf(EggTrigger("creeper", "aw man"))),
    EasterEgg("creative", EggCategory.VIDEO_GAMES, "Minecraft", "Creative mode", "Change your game mode",
        listOf(EggTrigger("/gamemode creative", "Set own game mode", action = EggAction.CREATIVE))),
    EasterEgg("time", EggCategory.VIDEO_GAMES, "Minecraft", "Night and day", "Set the time",
        listOf(
            EggTrigger("/time set night", "🌙 set night", action = EggAction.NIGHT),
            EggTrigger("/time set day", "☀️ set day", action = EggAction.DAY),
        )),
    EasterEgg("fus", EggCategory.VIDEO_GAMES, "Skyrim", "Fus Ro Dah", "The first word of a shout",
        listOf(EggTrigger("fus", "ro dah"))),
    EasterEgg("knee", EggCategory.VIDEO_GAMES, "Skyrim", "Arrow to the knee", "What every guard used to be",
        listOf(EggTrigger("i used to be an adventurer like you", "then I took an arrow to the knee"))),
    EasterEgg("awake", EggCategory.VIDEO_GAMES, "Skyrim", "Finally awake", "Greet someone on a cart",
        listOf(EggTrigger("hey you", "you're finally awake"))),
    EasterEgg("ff", EggCategory.VIDEO_GAMES, "League of Legends", "Surrender", "Two letters nobody wants to type",
        listOf(EggTrigger("ff", "at 15")), shortTrigger = true),
    EasterEgg("gg", EggCategory.VIDEO_GAMES, "League of Legends", "Good game", "Two letters at the end of a match",
        listOf(EggTrigger("gg", "wp")), shortTrigger = true),
    EasterEgg("teemo", EggCategory.VIDEO_GAMES, "League of Legends", "Captain Teemo", "Name the scout",
        listOf(EggTrigger("teemo", "Captain Teemo on duty!", replace = true))),
    // No series: "League of Legends" is the trigger
    EasterEgg("salt", EggCategory.VIDEO_GAMES, null, "Salt", "Salty gaming",
        listOf(EggTrigger("league of legends", "🧂"))),
    EasterEgg("wakeme", EggCategory.VIDEO_GAMES, "Halo", "Wake me", "Ask Cortana when to wake you",
        listOf(EggTrigger("wake me", "when you need me."))),
    EasterEgg("spartans", EggCategory.VIDEO_GAMES, "Halo", "Spartans never die", "What Spartans never do",
        listOf(EggTrigger("spartans never die", "they're just missing in action"))),
    EasterEgg("dracula", EggCategory.VIDEO_GAMES, "Castlevania", "Miserable little pile", "Ask the Count what a man is",
        listOf(EggTrigger("what is a man", "a miserable little pile of secrets!"))),
    EasterEgg("worldends", EggCategory.VIDEO_GAMES, "Halo", "The way the world ends", "Not with a bang...",
        listOf(EggTrigger("this is the way the world ends", "not with a bang but a whimper"))),
    EasterEgg("shepherd", EggCategory.VIDEO_GAMES, "Modern Warfare 2", "Blink of an eye", "How Shepherd lost 30,000 men",
        listOf(EggTrigger("men in the blink of an eye", "and the world just watched."))),
    // The full line is a trigger too, so typing all of it is replaced whole
    EasterEgg("gravemind", EggCategory.VIDEO_GAMES, "Halo", "Monument", "What the Gravemind calls himself",
        listOf(
            EggTrigger("monument to all your sins", "I am a monument to all your sins.", replace = true),
            EggTrigger("i am a monument to all your sins", "I am a monument to all your sins.", replace = true),
        )),

    // Technology
    EasterEgg("settings", EggCategory.TECHNOLOGY, null, "Settings gear",
        "A slash command for the keyboard itself, if you wanted to change things",
        listOf(EggTrigger("/settings", "⚙️", action = EggAction.OPEN_SETTINGS))),
    EasterEgg("sandwich", EggCategory.TECHNOLOGY, null, "Sandwich", "Ask nicely, or ask as root",
        listOf(
            EggTrigger("sudo make me a sandwich", "okay."),
            EggTrigger("make me a sandwich", "what? make it yourself."),
        )),
    EasterEgg("nicetry", EggCategory.TECHNOLOGY, null, "Nice try", "The most dangerous command there is",
        listOf(EggTrigger("rm -rf /", "nice try", replace = true))),

    // Maker and crafting
    EasterEgg("measure", EggCategory.MAKER, null, "Measure twice", "The first rule on every shop wall",
        listOf(EggTrigger("measure twice", "cut once"))),

    // Popular media
    EasterEgg("duel", EggCategory.MEDIA, "Yu-Gi-Oh", "Time to duel", "It's time to...",
        listOf(EggTrigger("its time to", "d-d-d-d-duel!"))),
    EasterEgg("cowboy", EggCategory.MEDIA, "Cowboy Bebop", "Space cowboy", "Say goodbye the way every episode ends",
        listOf(EggTrigger("later space cowboy", "See you space cowboy...", replace = true))),
)
