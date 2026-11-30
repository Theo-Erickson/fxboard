// FXboard addition: easter eggs. Typing a trigger phrase offers a reply in the middle
// suggestion slot. The list matches handoff/easter-eggs.html; this file holds the phase 1
// eggs (strip and action eggs). Effects, behavior eggs and the egg menu come later.

package org.futo.inputmethod.latin.eggs

/** What tapping an action egg does. */
enum class EggAction { OPEN_SETTINGS, NIGHT, DAY, CREATIVE }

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
 * @param shortTrigger only match at the start of the field or after a sentence end,
 *   for triggers short enough to turn up in normal chat
 */
data class EasterEgg(
    val id: String,
    val group: String,
    val name: String,
    val hint: String,
    val triggers: List<EggTrigger>,
    val shortTrigger: Boolean = false,
)

val EGGS: List<EasterEgg> = listOf(
    EasterEgg("bases", "Yours", "All your bases", "Somebody set up us the bomb",
        listOf(EggTrigger("all your bases", "are belong to us"))),
    EasterEgg("settings", "Yours", "Settings gear", "A slash command for the keyboard itself",
        listOf(EggTrigger("/settings", "⚙️", action = EggAction.OPEN_SETTINGS))),

    EasterEgg("measure", "Crashspace", "Measure twice", "The first rule on every shop wall",
        listOf(EggTrigger("measure twice", "cut once"))),
    EasterEgg("sandwich", "Crashspace", "Sandwich", "Ask nicely, or ask as root",
        listOf(
            EggTrigger("sudo make me a sandwich", "okay."),
            EggTrigger("make me a sandwich", "what? make it yourself."),
        )),
    EasterEgg("nicetry", "Crashspace", "Nice try", "The most dangerous command there is",
        listOf(EggTrigger("rm -rf /", "nice try", replace = true))),

    EasterEgg("creeper", "Minecraft", "Creeper", "Something a creeper would want to hear",
        listOf(EggTrigger("creeper", "aw man"))),
    EasterEgg("creative", "Minecraft", "Creative mode", "Change your game mode",
        listOf(EggTrigger("/gamemode creative", "Set own game mode", action = EggAction.CREATIVE))),
    EasterEgg("time", "Minecraft", "Night and day", "Set the time",
        listOf(
            EggTrigger("/time set night", "🌙 set night", action = EggAction.NIGHT),
            EggTrigger("/time set day", "☀️ set day", action = EggAction.DAY),
        )),

    EasterEgg("fus", "Skyrim", "Fus Ro Dah", "The first word of a shout",
        listOf(EggTrigger("fus", "ro dah"))),
    EasterEgg("knee", "Skyrim", "Arrow to the knee", "What every guard used to be",
        listOf(EggTrigger("i used to be an adventurer like you", "then I took an arrow to the knee"))),
    EasterEgg("awake", "Skyrim", "Finally awake", "Greet someone on a cart",
        listOf(EggTrigger("hey you", "you're finally awake"))),

    EasterEgg("ff", "League", "Surrender", "Two letters nobody wants to type",
        listOf(EggTrigger("ff", "at 15")), shortTrigger = true),
    EasterEgg("gg", "League", "Good game", "Two letters at the end of a match",
        listOf(EggTrigger("gg", "wp")), shortTrigger = true),
    EasterEgg("teemo", "League", "Captain Teemo", "Name the scout",
        listOf(EggTrigger("teemo", "Captain Teemo on duty!", replace = true))),
    EasterEgg("salt", "League", "Salt", "Name the game",
        listOf(EggTrigger("league of legends", "🧂"))),

    EasterEgg("wakeme", "Halo", "Wake me", "Ask Cortana when to wake you",
        listOf(EggTrigger("wake me", "when you need me."))),
    EasterEgg("spartans", "Halo", "Spartans never die", "What Spartans never do",
        listOf(EggTrigger("spartans never die", "they're just missing in action"))),

    EasterEgg("duel", "Yu-Gi-Oh", "Time to duel", "It's time to...",
        listOf(EggTrigger("its time to", "d-d-d-d-duel!"))),
)
