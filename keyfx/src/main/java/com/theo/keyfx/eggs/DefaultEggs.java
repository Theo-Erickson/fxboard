package com.theo.keyfx.eggs;

/** FXboard's eggs, in menu order. Only eggs whose behavior works today; more are added as their effects land. */
final class DefaultEggs {
    private DefaultEggs() {}

    static final EggCatalog CATALOG = build();

    private static EggCatalog build() {
        EggCatalog c = EggCatalog.empty();
        // Video games
        c = c.add(Egg.builder("bases").category(EggCategory.VIDEO_GAMES).series("Zero Wing").name("All your bases")
                .hint("Somebody set up us the bomb").trigger(EggTrigger.reply("all your bases", "are belong to us")).build());
        c = c.add(Egg.builder("creeper").category(EggCategory.VIDEO_GAMES).series("Minecraft").name("Creeper")
                .hint("Something a creeper would want to hear").trigger(EggTrigger.reply("creeper", "aw man")).build());
        c = c.add(Egg.builder("creative").category(EggCategory.VIDEO_GAMES).series("Minecraft").name("Creative mode")
                .hint("Change your game mode")
                .trigger(EggTrigger.action("/gamemode creative", "Set own game mode", null)
                        .toast("Set own game mode to Creative Mode")).build());
        c = c.add(Egg.builder("time").category(EggCategory.VIDEO_GAMES).series("Minecraft").name("Night and day")
                .hint("Set the time")
                .trigger(EggTrigger.action("/time set night", "🌙 set night", "theme_night"))
                .trigger(EggTrigger.action("/time set day", "☀️ set day", "theme_day")).build());
        c = c.add(Egg.builder("fus").category(EggCategory.VIDEO_GAMES).series("Skyrim").name("Fus Ro Dah")
                .hint("The first word of a shout").trigger(EggTrigger.reply("fus", "ro dah")).build());
        c = c.add(Egg.builder("knee").category(EggCategory.VIDEO_GAMES).series("Skyrim").name("Arrow to the knee")
                .hint("What every guard used to be")
                .trigger(EggTrigger.reply("i used to be an adventurer like you", "then I took an arrow to the knee")).build());
        c = c.add(Egg.builder("awake").category(EggCategory.VIDEO_GAMES).series("Skyrim").name("Finally awake")
                .hint("Greet someone on a cart").trigger(EggTrigger.reply("hey you", "you're finally awake")).build());
        c = c.add(Egg.builder("ff").category(EggCategory.VIDEO_GAMES).series("League of Legends").name("Surrender")
                .hint("Two letters nobody wants to type").trigger(EggTrigger.reply("ff", "at 15")).shortTrigger().build());
        c = c.add(Egg.builder("gg").category(EggCategory.VIDEO_GAMES).series("League of Legends").name("Good game")
                .hint("Two letters at the end of a match").trigger(EggTrigger.reply("gg", "wp")).shortTrigger().build());
        c = c.add(Egg.builder("teemo").category(EggCategory.VIDEO_GAMES).series("League of Legends").name("Captain Teemo")
                .hint("Name the scout").trigger(EggTrigger.replace("teemo", "Captain Teemo on duty!")).build());
        // No series: "League of Legends" is the trigger
        c = c.add(Egg.builder("salt").category(EggCategory.VIDEO_GAMES).name("Salt")
                .hint("Salty gaming").trigger(EggTrigger.reply("league of legends", "🧂")).build());
        c = c.add(Egg.builder("wakeme").category(EggCategory.VIDEO_GAMES).series("Halo").name("Wake me")
                .hint("Ask Cortana when to wake you").trigger(EggTrigger.reply("wake me", "when you need me.")).build());
        c = c.add(Egg.builder("spartans").category(EggCategory.VIDEO_GAMES).series("Halo").name("Spartans never die")
                .hint("What Spartans never do")
                .trigger(EggTrigger.reply("spartans never die", "they're just missing in action")).build());
        c = c.add(Egg.builder("dracula").category(EggCategory.VIDEO_GAMES).series("Castlevania").name("Miserable little pile")
                .hint("Ask the Count what a man is")
                .trigger(EggTrigger.reply("what is a man", "a miserable little pile of secrets!")).build());
        c = c.add(Egg.builder("worldends").category(EggCategory.VIDEO_GAMES).series("Halo").name("The way the world ends")
                .hint("Not with a bang...")
                .trigger(EggTrigger.reply("this is the way the world ends", "not with a bang but a whimper")).build());
        c = c.add(Egg.builder("shepherd").category(EggCategory.VIDEO_GAMES).series("Modern Warfare 2").name("Blink of an eye")
                .hint("How Shepherd lost 30,000 men")
                .trigger(EggTrigger.reply("men in the blink of an eye", "and the world just watched.")).build());
        // The full line is a trigger too, so typing all of it is replaced whole
        c = c.add(Egg.builder("gravemind").category(EggCategory.VIDEO_GAMES).series("Halo").name("Monument")
                .hint("What the Gravemind calls himself")
                .trigger(EggTrigger.replace("monument to all your sins", "I am a monument to all your sins."))
                .trigger(EggTrigger.replace("i am a monument to all your sins", "I am a monument to all your sins.")).build());
        // Technology
        c = c.add(Egg.builder("settings").category(EggCategory.TECHNOLOGY).name("Settings gear")
                .hint("A slash command for the keyboard itself, if you wanted to change things")
                .trigger(EggTrigger.action("/settings", "⚙️", "open_settings")).build());
        c = c.add(Egg.builder("sandwich").category(EggCategory.TECHNOLOGY).name("Sandwich")
                .hint("Ask nicely, or ask as root")
                .trigger(EggTrigger.reply("sudo make me a sandwich", "okay."))
                .trigger(EggTrigger.reply("make me a sandwich", "what? make it yourself.")).build());
        c = c.add(Egg.builder("nicetry").category(EggCategory.TECHNOLOGY).name("Nice try")
                .hint("The most dangerous command there is").trigger(EggTrigger.replace("rm -rf /", "nice try")).build());
        // Maker and crafting
        c = c.add(Egg.builder("measure").category(EggCategory.MAKER).name("Measure twice")
                .hint("The first rule on every shop wall").trigger(EggTrigger.reply("measure twice", "cut once")).build());
        // Popular media
        c = c.add(Egg.builder("duel").category(EggCategory.MEDIA).series("Yu-Gi-Oh").name("Time to duel")
                .hint("It's time to...").trigger(EggTrigger.reply("its time to", "d-d-d-d-duel!")).build());
        c = c.add(Egg.builder("cowboy").category(EggCategory.MEDIA).series("Cowboy Bebop").name("Space cowboy")
                .hint("Say goodbye the way every episode ends")
                .trigger(EggTrigger.replace("later space cowboy", "See you space cowboy...")).build());
        return c;
    }
}
