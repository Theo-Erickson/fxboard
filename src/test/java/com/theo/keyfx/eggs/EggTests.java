package com.theo.keyfx.eggs;

/** Plain JVM tests for the eggs package. Run by test.sh; exits non-zero on failure. */
public final class EggTests {
    private static int failed;
    private static final EggCatalog D = EggCatalog.defaults();

    public static void main(String[] args) {
        // Matcher (ported from FXboard's EggMatcherTest)
        matchesPhraseAtEnd();
        ignoresCase();
        matchesAfterOtherWords();
        ignoresTrailingSpaceAndPunctuation();
        ignoresApostrophes();
        collapsesSpaces();
        needsWordStart();
        shortTriggerOnlyAtSentenceStart();
        longestTriggerWins();
        rawLengthCoversTypedPhraseAndTrailingSpace();
        nothingForEmptyText();
        everyPhraseIsAlreadyNormalized();
        idsAreUnique();
        edgeCases();
        // Tap re-checks (ported from EggPickTest)
        boundaries();
        confirmsSameSlotWithFreshLength();
        rejectsWhenTextChanged();
        rejectsADifferentEgg();
        rejectsMissingSlot();
        // Phase 1b eggs and data
        newReplyEggsMatch();
        gravemindFullLineReplacesItself();
        cowboyReplacesTheTrigger();
        eggsAreInMenuOrder();
        saltSeriesWouldGiveItAway();
        updatedHints();
        // Catalog
        emptyCatalogHasNoEggs();
        addReplacesSameIdInPlace();
        removeDropsAnEgg();
        builderNeedsATrigger();
        unnormalizedPhraseIsRejected();
        addNullIsRejected();
        // Engine
        offersAndRespectsTheSwitch();
        noOfferInPrivateFields();
        noOfferWithSelectionOrMidWord();
        afterCursorIsOnlyReadOnAMatch();
        noOfferDuringSwipes();
        tellStartsOnceAndEnds();
        tellFollowsItsSetting();
        tappedReplyAddsAGapAndMarksFound();
        tappedReplaceDeletesTheFreshLength();
        tappedActionDeletesAndToasts();
        tappedChecksAgain();
        tappedReplyPlaysTapFx();
        bufferFiresOnlyEffectEggs();
        bufferDoesNotRefire();
        swipedWordsAndCursorMoves();
        sectionsGroupAndLock();
        typedTextIsNotKeptWhilePrivateOrOff();
        resetClearsTheBuffer();
        tappedWithSelectionIsRejected();
        tellIsOffWhenEggsAreOff();
        tellStartedOnlyWhenTellIsOn();
        multiCharGlyphEndingInSeparatorEndsTheWord();
        deletedNeverLeavesALoneSurrogate();
        constructorRejectsNulls();
        if (failed > 0) {
            System.out.println(failed + " egg tests failed");
            System.exit(1);
        }
        System.out.println("All egg tests passed");
    }

    static void check(boolean ok, String what) {
        if (!ok) {
            failed++;
            System.out.println("FAIL: " + what);
        }
    }

    static boolean eq(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    static String id(String text) {
        final EggMatch m = EggMatcher.match(text, D);
        return m == null ? null : m.egg.id;
    }

    /** The trigger text of the match, or null (recording nothing) when there is none. */
    static String triggerText(String text) {
        final EggMatch m = EggMatcher.match(text, D);
        return m == null ? null : m.trigger.text;
    }

    /** The raw length of the match, or -1 when there is none. */
    static int rawLen(String text) {
        final EggMatch m = EggMatcher.match(text, D);
        return m == null ? -1 : m.rawLength;
    }

    // region Matcher

    static void matchesPhraseAtEnd() {
        check(eq("bases", id("all your bases")), "matches a phrase at the end");
    }

    static void ignoresCase() {
        check(eq("bases", id("ALL YOUR BASES")), "ignores case");
    }

    static void matchesAfterOtherWords() {
        check(eq("bases", id("lol all your bases")), "matches after other words");
    }

    static void ignoresTrailingSpaceAndPunctuation() {
        check(eq("creeper", id("Creeper! ")), "ignores trailing space and punctuation");
    }

    static void ignoresApostrophes() {
        check(eq("duel", id("It's time to")), "straight apostrophe");
        check(eq("duel", id("its time to")), "no apostrophe");
        check(eq("duel", id("It’s time to")), "curly apostrophe");
    }

    static void collapsesSpaces() {
        check(eq("bases", id("all  your   bases")), "collapses spaces");
    }

    static void needsWordStart() {
        check(id("stuff") == null, "no ff inside stuff");
        check(id("unfus") == null, "no fus inside unfus");
    }

    static void shortTriggerOnlyAtSentenceStart() {
        check(eq("ff", id("ff")), "ff alone");
        check(eq("gg", id("ok. gg")), "gg after a period");
        check(eq("gg", id("ok\ngg")), "gg after a newline");
        check(id("i said gg") == null, "no gg mid-sentence");
    }

    static void longestTriggerWins() {
        check(eq("okay.", triggerText("sudo make me a sandwich")), "sudo sandwich");
        check(eq("what? make it yourself.", triggerText("make me a sandwich")), "plain sandwich");
    }

    static void rawLengthCoversTypedPhraseAndTrailingSpace() {
        check(rawLen("ok Rm  -rf / ") == "Rm  -rf / ".length(), "raw length with spaces");
        check(rawLen("/settings") == "/settings".length(), "raw length of a command");
        check(rawLen("so It's time to") == "It's time to".length(), "raw length with apostrophe");
    }

    static void nothingForEmptyText() {
        check(id(null) == null, "null text");
        check(id("") == null, "empty text");
        check(id("   ") == null, "only spaces");
    }

    static void everyPhraseIsAlreadyNormalized() {
        for (Egg e : D.eggs()) for (EggTrigger t : e.triggers) {
            check(eq(t.phrase, EggMatcher.normalize(t.phrase).text), "normalized phrase: " + t.phrase);
        }
    }

    static void idsAreUnique() {
        final java.util.HashSet<String> ids = new java.util.HashSet<>();
        for (Egg e : D.eggs()) check(ids.add(e.id), "unique id: " + e.id);
    }

    static void edgeCases() {
        check(eq("bases", id("all your bases")), "non-breaking space collapses like a space");
        // A surrogate pair (emoji) just before the trigger
        check(rawLen("😀 creeper") == "creeper".length(), "raw length after an emoji");
        check(eq("ff", id("ok\r\nff")), "CRLF before a short trigger");
        check(eq("ff", id("ff.")), "ff with a period");
        check(EggMatcher.normalize(null).text.isEmpty(), "normalize null is empty");
    }

    // endregion

    // region Tap re-checks

    static void boundaries() {
        check(EggMatcher.isBoundaryAfterCursor(-1), "nothing after the cursor is a boundary");
        check(EggMatcher.isBoundaryAfterCursor(' '), "space is a boundary");
        check(EggMatcher.isBoundaryAfterCursor('\n'), "newline is a boundary");
        check(!EggMatcher.isBoundaryAfterCursor('x'), "a letter is not a boundary");
        check(!EggMatcher.isBoundaryAfterCursor('.'), "a period is not a boundary");
    }

    static void confirmsSameSlotWithFreshLength() {
        // The bar showed the teemo egg for "teemo", then a space was typed before the tap
        final EggMatch m = EggMatcher.confirmPick(EggMatcher.match("teemo ", D), "Captain Teemo on duty!");
        check(m != null && m.rawLength == 6, "same slot uses the fresh length");
    }

    static void rejectsWhenTextChanged() {
        // The bar offered night, then the text was edited to day before the tap
        final EggMatch fresh = EggMatcher.match("/time set day", D);
        check(fresh != null && eq("☀️ set day", fresh.trigger.slot), "fresh match is day");
        check(EggMatcher.confirmPick(fresh, "🌙 set night") == null, "night slot no longer confirms");
    }

    static void rejectsADifferentEgg() {
        check(EggMatcher.confirmPick(EggMatcher.match("creeper", D), "wp") == null, "different egg");
    }

    static void rejectsMissingSlot() {
        check(EggMatcher.confirmPick(EggMatcher.match("fus", D), null) == null, "missing slot");
    }

    // endregion

    // region Phase 1b eggs and data

    static void newReplyEggsMatch() {
        check(eq("dracula", id("What is a man")), "dracula");
        check(eq("worldends", id("so This is the way the world ends")), "worldends");
        check(eq("cowboy", id("Later space cowboy")), "cowboy");
        check(eq("shepherd", id("30,000 men in the blink of an eye")), "shepherd");
        check(eq("gravemind", id("a monument to all your sins")), "gravemind");
    }

    static void gravemindFullLineReplacesItself() {
        check(rawLen("a monument to all your sins") == "monument to all your sins".length(), "gravemind tail");
        final EggMatch full = EggMatcher.match("I am a monument to all your sins", D);
        check(full != null && full.rawLength == "I am a monument to all your sins".length(), "gravemind full line");
        check(full != null && full.trigger.deletesTrigger(), "gravemind replaces");
    }

    static void cowboyReplacesTheTrigger() {
        final EggMatch m = EggMatcher.match("later space cowboy", D);
        check(m != null && m.trigger.deletesTrigger(), "cowboy replaces");
    }

    static void eggsAreInMenuOrder() {
        final String[] want = {"bases", "creeper", "creative", "time", "fus", "knee", "awake", "ff", "gg",
                "teemo", "salt", "wakeme", "spartans", "dracula", "worldends", "shepherd", "gravemind",
                "settings", "sandwich", "nicetry", "measure", "duel", "cowboy"};
        check(D.size() == want.length, "default egg count");
        for (int i = 0; i < want.length && i < D.size(); i++) {
            check(eq(want[i], D.eggs().get(i).id), "menu order at " + i);
        }
        for (int i = 1; i < D.size(); i++) {
            check(D.eggs().get(i - 1).category.order <= D.eggs().get(i).category.order, "categories in order at " + i);
        }
    }

    static void saltSeriesWouldGiveItAway() {
        check(D.get("salt").series == null, "salt has no series");
    }

    static void updatedHints() {
        check(eq("Salty gaming", D.get("salt").hint), "salt hint");
        check(eq("A slash command for the keyboard itself, if you wanted to change things", D.get("settings").hint),
                "settings hint");
    }

    // endregion

    // region Catalog

    static Egg testEgg(String id, String slot) {
        return Egg.builder(id).category(EggCategory.VIDEO_GAMES).name(id).hint("h")
                .trigger(EggTrigger.reply(id, slot)).build();
    }

    static void emptyCatalogHasNoEggs() {
        check(EggCatalog.empty().size() == 0, "empty catalog");
        check(EggMatcher.match("creeper", EggCatalog.empty()) == null, "empty catalog matches nothing");
    }

    static void addReplacesSameIdInPlace() {
        final EggCatalog c = EggCatalog.empty().add(testEgg("a", "1")).add(testEgg("b", "2")).add(testEgg("a", "3"));
        check(c.size() == 2 && eq("a", c.eggs().get(0).id), "same id keeps its place");
        check(eq("3", c.get("a").triggers.get(0).slot), "same id is replaced");
    }

    static void removeDropsAnEgg() {
        check(D.remove("salt").get("salt") == null && D.get("salt") != null, "remove returns a new catalog");
    }

    static void builderNeedsATrigger() {
        boolean threw = false;
        try {
            Egg.builder("x").category(EggCategory.MEDIA).name("x").hint("h").build();
        } catch (IllegalStateException e) {
            threw = true;
        }
        check(threw, "an egg without triggers is refused");
    }

    static void unnormalizedPhraseIsRejected() {
        final String[] bad = {"Creeper", "it's time", "a  b", "x ", null, ""};
        for (String p : bad) {
            boolean threw = false;
            try {
                Egg.builder("x").category(EggCategory.MEDIA).name("x").hint("h")
                        .trigger(EggTrigger.reply(p, "s")).build();
            } catch (IllegalArgumentException e) {
                threw = true;
            }
            check(threw, "bad phrase rejected: " + p);
        }
        boolean threw = false;
        try {
            EggTrigger.reply("ok", null);
        } catch (IllegalArgumentException e) {
            threw = true;
        }
        check(threw, "null slot rejected");
    }

    static void addNullIsRejected() {
        boolean threw = false;
        try {
            EggCatalog.empty().add(null);
        } catch (IllegalArgumentException e) {
            threw = true;
        }
        check(threw, "add(null) rejected");
    }

    // endregion

    // region Engine

    static final class Env implements EggEnv {
        boolean on = true, tell = true, priv = false;
        long now = 1000;
        int tellStarts;
        final java.util.ArrayList<String> played = new java.util.ArrayList<>();
        public boolean eggsOn() { return on; }
        public boolean tellOn() { return tell; }
        public boolean privateField() { return priv; }
        public long now() { return now; }
        public void playFx(String id) { played.add(id); }
        public void tellStarted() { tellStarts++; }
    }

    static final class Txt implements EggText {
        String before;
        int after = -1;
        boolean selection;
        int afterReads;
        Txt(String before) { this.before = before; }
        public CharSequence before() { return before; }
        public int codePointAfter() { afterReads++; return after; }
        public boolean hasSelection() { return selection; }
    }

    static final Egg DIAMONDS = Egg.builder("diamonds").category(EggCategory.VIDEO_GAMES).name("Diamonds").hint("h")
            .trigger(EggTrigger.effect("diamonds", "💎", "diamonds")).build();

    static EggEngine engine(Env env, EggStore store) {
        final EggEngine e = new EggEngine(env, store);
        e.setCatalog(D.add(DIAMONDS));
        return e;
    }

    static void offersAndRespectsTheSwitch() {
        final Env env = new Env();
        final EggEngine e = engine(env, new MemoryEggStore());
        final EggOffer o = e.text(new Txt("creeper"), EggEngine.STYLE_NORMAL);
        check(o != null && eq("aw man", o.slot) && eq("creeper", o.eggId) && !o.message, "offers creeper");
        env.on = false;
        check(e.text(new Txt("creeper"), EggEngine.STYLE_NORMAL) == null, "no offer with eggs off");
    }

    static void noOfferInPrivateFields() {
        final Env env = new Env();
        env.priv = true;
        check(engine(env, new MemoryEggStore()).text(new Txt("creeper"), EggEngine.STYLE_NORMAL) == null,
                "no offer in a private field");
    }

    static void noOfferWithSelectionOrMidWord() {
        final EggEngine e = engine(new Env(), new MemoryEggStore());
        final Txt sel = new Txt("creeper");
        sel.selection = true;
        check(e.text(sel, EggEngine.STYLE_NORMAL) == null, "no offer with a selection");
        final Txt mid = new Txt("creeper");
        mid.after = 's';
        check(e.text(mid, EggEngine.STYLE_NORMAL) == null, "no offer mid-word");
    }

    static void afterCursorIsOnlyReadOnAMatch() {
        final EggEngine e = engine(new Env(), new MemoryEggStore());
        final Txt t = new Txt("hello there");
        e.text(t, EggEngine.STYLE_NORMAL);
        check(t.afterReads == 0, "no uncached read without a match");
    }

    static void noOfferDuringSwipes() {
        final EggEngine e = engine(new Env(), new MemoryEggStore());
        check(e.text(new Txt("creeper"), EggEngine.STYLE_SWIPE_UPDATE) == null, "no offer mid-swipe");
        check(e.text(new Txt("creeper"), EggEngine.STYLE_SWIPE_PENDING) == null, "no offer before the swiped word lands");
    }

    static void tellStartsOnceAndEnds() {
        final Env env = new Env();
        final EggEngine e = engine(env, new MemoryEggStore());
        e.text(new Txt("creeper"), EggEngine.STYLE_NORMAL);
        check(env.tellStarts == 1 && e.tellActive(), "the tell starts with a new egg");
        env.now += 1500;
        e.text(new Txt("creeper "), EggEngine.STYLE_NORMAL);
        check(env.tellStarts == 1, "the same egg staying doesn't restart it");
        env.now = 1000 + EggEngine.TELL_MS;
        check(!e.tellActive(), "the tell ends after its time");
        e.noOffer();
        e.text(new Txt("creeper"), EggEngine.STYLE_NORMAL);
        check(env.tellStarts == 2 && e.tellActive(), "the egg coming back restarts it");
    }

    static void tellFollowsItsSetting() {
        final Env env = new Env();
        final EggEngine e = engine(env, new MemoryEggStore());
        e.text(new Txt("creeper"), EggEngine.STYLE_NORMAL);
        env.tell = false;
        check(!e.tellActive(), "the tell setting turns it off");
        env.tell = true;
        env.priv = true;
        check(!e.tellActive(), "no tell in a private field");
    }

    static void tappedReplyAddsAGapAndMarksFound() {
        final MemoryEggStore store = new MemoryEggStore();
        final EggEngine e = engine(new Env(), store);
        final EggEdit edit = e.tapped(EggOffer.forSlot("aw man"), new Txt("creeper"));
        check(edit != null && edit.deleteBefore == 0 && eq(" aw man", edit.text), "reply after a word gets a space");
        check(store.found().contains("creeper"), "a tap marks the egg found");
        final EggEdit afterSpace = e.tapped(EggOffer.forSlot("aw man"), new Txt("creeper "));
        check(afterSpace != null && eq("aw man", afterSpace.text), "reply after a space gets none");
    }

    static void tappedReplaceDeletesTheFreshLength() {
        final EggEdit edit = engine(new Env(), new MemoryEggStore())
                .tapped(EggOffer.forSlot("Captain Teemo on duty!"), new Txt("hi teemo "));
        check(edit != null && edit.deleteBefore == 6 && eq("Captain Teemo on duty!", edit.text), "replace teemo");
    }

    static void tappedActionDeletesAndToasts() {
        final EggEngine e = engine(new Env(), new MemoryEggStore());
        final EggEdit gear = e.tapped(EggOffer.forSlot("⚙️"), new Txt("/settings"));
        check(gear != null && gear.deleteBefore == 9 && gear.text == null && eq("open_settings", gear.action), "gear");
        final EggEdit creative = e.tapped(EggOffer.forSlot("Set own game mode"), new Txt("/gamemode creative"));
        check(creative != null && creative.action == null && eq("Set own game mode to Creative Mode", creative.toast),
                "creative toasts");
    }

    static void tappedChecksAgain() {
        final Env env = new Env();
        final EggEngine e = engine(env, new MemoryEggStore());
        check(e.tapped(EggOffer.forSlot("aw man"), new Txt("creeperx")) == null, "text changed");
        final Txt mid = new Txt("creeper");
        mid.after = 's';
        check(e.tapped(EggOffer.forSlot("aw man"), mid) == null, "cursor moved mid-word");
        env.priv = true;
        check(e.tapped(EggOffer.forSlot("aw man"), new Txt("creeper")) == null, "field turned private");
        check(e.tapped(EggOffer.message("PHANTOM"), new Txt("creeper")) == null, "messages ignore taps");
    }

    static void tappedReplyPlaysTapFx() {
        final Env env = new Env();
        final EggEngine e = new EggEngine(env, new MemoryEggStore());
        e.setCatalog(EggCatalog.empty().add(Egg.builder("fus").category(EggCategory.VIDEO_GAMES).name("Fus").hint("h")
                .trigger(EggTrigger.reply("fus", "ro dah")).tapFx("shout").build()));
        e.tapped(EggOffer.forSlot("ro dah"), new Txt("fus"));
        check(env.played.size() == 1 && eq("shout", env.played.get(0)), "a reply plays its tap effect");
    }

    static void bufferFiresOnlyEffectEggs() {
        final Env env = new Env();
        final MemoryEggStore store = new MemoryEggStore();
        final EggEngine e = engine(env, store);
        for (char ch : "creeper diamonds ".toCharArray()) e.typed(String.valueOf(ch));
        check(env.played.size() == 1 && eq("diamonds", env.played.get(0)), "only the effect egg fires");
        check(store.found().contains("diamonds") && !store.found().contains("creeper"), "only the effect egg is found");
    }

    static void bufferDoesNotRefire() {
        final Env env = new Env();
        final EggEngine e = engine(env, new MemoryEggStore());
        for (char ch : "diamonds  .".toCharArray()) e.typed(String.valueOf(ch));
        check(env.played.size() == 1, "more separators don't fire it again");
        e.deleted(1);
        e.typed(" ");
        check(env.played.size() == 2, "fires again after an edit");
    }

    static void swipedWordsAndCursorMoves() {
        final Env env = new Env();
        final EggEngine e = engine(env, new MemoryEggStore());
        e.swiped("diamonds");
        check(env.played.size() == 1, "a swiped trigger fires");
        for (char ch : "diamon".toCharArray()) e.typed(String.valueOf(ch));
        e.cursorMoved();
        for (char ch : "ds ".toCharArray()) e.typed(String.valueOf(ch));
        check(env.played.size() == 1, "a cursor move clears the buffer");
    }

    static void sectionsGroupAndLock() {
        final MemoryEggStore store = new MemoryEggStore();
        final EggEngine e = engine(new Env(), store);
        store.markFound("creeper");
        store.reveal("measure");
        final java.util.List<EggSection> s = e.sections();
        check(s.size() == 4 && s.get(0).category == EggCategory.VIDEO_GAMES && s.get(3).category == EggCategory.MEDIA,
                "four sections in order");
        EggEntry creeper = null, measure = null, fus = null;
        for (EggSection sec : s) for (EggEntry en : sec.entries) {
            if (en.egg.id.equals("creeper")) creeper = en;
            if (en.egg.id.equals("measure")) measure = en;
            if (en.egg.id.equals("fus")) fus = en;
        }
        check(creeper != null && creeper.found && !creeper.locked(), "found eggs are unlocked");
        check(measure != null && !measure.found && !measure.locked(), "revealed eggs are unlocked");
        check(fus != null && fus.locked(), "other eggs are locked");
        store.hideAll();
        check(!store.revealed().contains("measure") && store.found().contains("creeper"), "hide all keeps found");
    }


    static void typedTextIsNotKeptWhilePrivateOrOff() {
        final Env env = new Env();
        final EggEngine e = engine(env, new MemoryEggStore());
        env.priv = true;
        for (char ch : "diamonds ".toCharArray()) e.typed(String.valueOf(ch));
        e.swiped("diamonds");
        env.priv = false;
        e.typed(" ");
        check(env.played.isEmpty(), "nothing kept while private");
        env.on = false;
        for (char ch : "diamonds ".toCharArray()) e.typed(String.valueOf(ch));
        env.on = true;
        e.typed(" ");
        check(env.played.isEmpty(), "nothing kept while eggs are off");
    }

    static void resetClearsTheBuffer() {
        final Env env = new Env();
        final EggEngine e = engine(env, new MemoryEggStore());
        for (char ch : "diamonds".toCharArray()) e.typed(String.valueOf(ch));
        e.reset();
        e.typed(" ");
        check(env.played.isEmpty(), "reset clears typed text");
    }

    static void tappedWithSelectionIsRejected() {
        final EggEngine e = engine(new Env(), new MemoryEggStore());
        final Txt sel = new Txt("creeper");
        sel.selection = true;
        check(e.tapped(EggOffer.forSlot("aw man"), sel) == null, "tap with a selection does nothing");
    }

    static void tellIsOffWhenEggsAreOff() {
        final Env env = new Env();
        final EggEngine e = engine(env, new MemoryEggStore());
        e.text(new Txt("creeper"), EggEngine.STYLE_NORMAL);
        env.on = false;
        check(!e.tellActive(), "no tell with eggs off");
    }

    static void tellStartedOnlyWhenTellIsOn() {
        final Env env = new Env();
        env.tell = false;
        final EggEngine e = engine(env, new MemoryEggStore());
        e.text(new Txt("creeper"), EggEngine.STYLE_NORMAL);
        check(env.tellStarts == 0, "no redraw call with the tell off");
    }

    static void multiCharGlyphEndingInSeparatorEndsTheWord() {
        final Env env = new Env();
        final EggEngine e = engine(env, new MemoryEggStore());
        e.typed("diamonds ");
        check(env.played.size() == 1, "a glyph ending in a separator ends the word");
    }

    static void deletedNeverLeavesALoneSurrogate() {
        final Env env = new Env();
        final EggEngine e = engine(env, new MemoryEggStore());
        e.typed("diamonds");
        e.typed("💎");
        e.deleted(1);
        e.typed(" ");
        check(env.played.size() == 1, "half an emoji is dropped with the rest");
    }

    static void constructorRejectsNulls() {
        boolean a = false, b = false;
        try { new EggEngine(null, new MemoryEggStore()); } catch (IllegalArgumentException x) { a = true; }
        try { new EggEngine(new Env(), null); } catch (IllegalArgumentException x) { b = true; }
        check(a && b, "null env or store rejected");
    }
    // endregion
}
