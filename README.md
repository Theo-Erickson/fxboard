<p align="center">
  <img src=".github/readme/banner.gif" alt="keyfx: effects for Android keyboards" width="100%">
</p>

# keyfx

[![Support on Ko-fi](https://img.shields.io/badge/Ko--fi-support%20keyfx-FF5E5B?logo=ko-fi&logoColor=white)](https://ko-fi.com/theoerickson)
[![License: Apache-2.0](https://img.shields.io/badge/license-Apache--2.0-blue)](LICENSE)

<table>
<tr>
<td width="46%"><img src=".github/readme/hero.gif" alt="keyfx effects while typing, swiping and deleting" width="100%"></td>
<td>

**An effects library for Android keyboards.** Key pops, floating letters, backspace fire and black holes, swipe trails, letter hop, hold charge, a spacebar trackpad and show and hide animations, all drawn by one `Drawable` that any keyboard can host.

Every clip here is recorded in the [keyfx lab](https://theo-erickson.github.io/keyfx/). Open it to try them yourself.

</td>
</tr>
</table>

> [!NOTE]
> keyfx, FX for FUTO Keyboard and FXboard are independent, unofficial projects by Theo Erickson. They are not made, endorsed or supported by FUTO.

keyfx is the engine behind [FX for FUTO Keyboard](https://github.com/Theo-Erickson/futo-tweaks), and runs inside [FXboard](https://github.com/Theo-Erickson/fxboard), which draws its real keys through keyfx and gets FUTO's exact swiped word. A few effects (the suggestion bar highlight, bloom popup and hide animation) are still to come there.

## Contents

- [Summary](#summary)
- [Downloads](#downloads)
- [The effects](#the-effects)
- [See it in action](#see-it-in-action)
- [Related projects](#related-projects)
- [The lab](#the-lab)
- [How it works](#how-it-works)
- [The host API](#the-host-api)
- [Writing a host](#writing-a-host)
- [Easter eggs](#easter-eggs)
- [Adding keyfx to a project](#adding-keyfx-to-a-project)
- [FAQ](#faq)
- [Support](#support)
- [Licensing](#licensing)

## Summary

Most keyboards draw their keys and stop there. keyfx adds a layer on top: a single `Drawable` (`KeyFx`) that sits over the keyboard window and draws every effect. The keyboard, called the **host**, only reports what the user does (a key went down, a letter was typed, backspace deleted these three letters, a swipe passed through these points), and keyfx decides what to draw.

- **Keyboard-agnostic.** keyfx uses plain Android graphics only. It contains no code from FUTO Keyboard, LatinIME or any other keyboard, and no Xposed code.
- **Settings-driven.** Every effect and every value is described by a schema (`Section` and `Field`), so a host can generate its settings screen instead of hand-building one.
- **Live.** Settings changes apply at once with `reload()`, even while the keyboard is open.
- **Polite.** Effects switch off when Android's "Remove animations" setting is on, and follow the Material You accent unless you choose a color.
- **Capability-aware.** A host declares what it can do. Effects that need deeper access (moving real keys, styling the suggestion bar) are hidden from hosts that can't provide it.

## Downloads

keyfx is a library, so it has no APK of its own. To try the effects on a phone, install one of the apps that use it:

| I want to... | Get this |
|---|---|
| Keep the official FUTO Keyboard and add effects (root with LSPosed or Vector) | [FX for FUTO Keyboard releases](https://github.com/Theo-Erickson/futo-tweaks/releases) |
| Install a standalone keyboard with effects built in (no root; a few effects are still to come) | [FXboard releases](https://github.com/Theo-Erickson/fxboard/releases) |
| Try the effects in a browser and design my own settings | [Open the lab](https://theo-erickson.github.io/keyfx/) (runs in any browser, phone included) |
| Use keyfx in my own keyboard | [Adding keyfx to a project](#adding-keyfx-to-a-project) |
| Get the source | [keyfx releases](https://github.com/Theo-Erickson/keyfx/releases) (a source zip per version) or `git clone https://github.com/Theo-Erickson/keyfx.git` |

## The effects

| Group | Effects |
|---|---|
| Typing | Key pop (scaling the real key in hosts with `CAP_KEY_TRANSFORM`), letter float (rise or ghost key), heat streak (glow, wave, progress bar, energizing circuit or rising embers, with an optional combo counter), neighbor wave (wave, orbit, firework or firecracker), ripple, sparks, water drop |
| Special keys | Enter: sweep, shockwave, rocket, row wave or check mark. Spacebar: stars, puff or shimmer. Backspace tap: fire, slash, shatter, laser, disintegrate, rewind, glitch, shredder, swirl in or vacuum on curves, with the deleted letters reacting too |
| Backspace hold | The key becomes a black hole, lava (shaking the real key in hosts with `CAP_KEY_TRANSFORM`), an opening box, a hole or a portal. The deleted letters swirl in, fly on curves, ride a tractor beam, or get one press each |
| Swipe trail | Key trace, comet, ink brush, circuit trail, lightning, neon tube, arrow trail, water wake, stardust, and key grow (the keys swell as the swipe crosses them; hosts with `CAP_KEY_TRANSFORM`) |
| Swipe word | Letter hop on the number row (or the top row): the letters gather by hop, drop and bounce, zip or spin, then join the suggestion, rise away, fly into the text, form the word, glow and fade or type out, while extra letters fall, burn, crumble, fly to backspace, shake off or shrink away. Also constellation and commit burst. A pick setting chooses which swiped letters count: where you turn, where you pause, or every key crossed |
| Long press | Hold charge, as a liquid fill, ring, orbiting sparks, burning fuse or clock wipe |
| Spacebar | Trackpad mode drawn as line rails, a dot field, a still grid, sonar or a spotlight, with optional pulses on each cursor step, warp streaks and arrows, and key labels fading out (hosts with `CAP_KEY_TRANSFORM`) |
| Show and hide | Show: center bloom or row cascade, key by key in hosts with `CAP_KEY_TRANSFORM`, or piano, decode and split flap, which need `CAP_KEY_TRANSFORM`. Hide: dip, fold down, sink, scatter or shrink to center (hosts with `CAP_HIDE_ANIMATION`) |
| Accent popup | Bloom arc, wheel, column, grid or row layout (hosts with `CAP_POPUP_LAYOUT`) |
| Suggestion bar | Light up the predicted word (hosts with `CAP_SUGGESTION_STYLE`) |

When one press removes a whole word (like undoing a swiped word), every letter in it gets the backspace effect, not only the last one.

## See it in action

Recorded in the [keyfx lab](https://theo-erickson.github.io/keyfx/), the browser version of these effects, with the same settings. Each clip runs through a few of the effects in its group.

<table>
<tr>
<td align="center"><img src=".github/readme/clip_typing.gif" width="360" alt="Typing: key pop, letter float, heat streak, neighbor wave, sparks"><br><b>Typing</b>: key pop, letter float, heat streak, neighbor wave, sparks</td>
<td align="center"><img src=".github/readme/clip_delete.gif" width="360" alt="Backspace tap: fire, shatter, laser, disintegrate, glitch"><br><b>Backspace tap</b>: fire, shatter, laser, disintegrate, glitch</td>
</tr>
<tr>
<td align="center"><img src=".github/readme/clip_hold.gif" width="360" alt="Backspace hold: black hole, portal, lava rumble"><br><b>Backspace hold</b>: black hole, portal, lava rumble</td>
<td align="center"><img src=".github/readme/clip_enter.gif" width="360" alt="Enter: rocket, shockwave, check mark, row wave"><br><b>Enter</b>: rocket, shockwave, check mark, row wave</td>
</tr>
<tr>
<td align="center"><img src=".github/readme/clip_spacebar.gif" width="360" alt="Spacebar: stars, puff and shimmer, then drag it as a trackpad"><br><b>Spacebar</b>: stars, puff and shimmer, then drag it as a trackpad</td>
<td align="center"><img src=".github/readme/clip_trail.gif" width="360" alt="Swipe trail: comet, lightning, neon tube, ink brush, circuit"><br><b>Swipe trail</b>: comet, lightning, neon tube, ink brush, circuit</td>
</tr>
<tr>
<td align="center"><img src=".github/readme/clip_word.gif" width="360" alt="Swiped word: letter hop three ways, and constellation"><br><b>Swiped word</b>: letter hop three ways, and constellation</td>
</tr>
</table>

## Related projects

| Project | What it is | Who it's for | License |
|---|---|---|---|
| **keyfx** (this repo) | The effects library | Keyboard developers | Apache-2.0 |
| [FX for FUTO Keyboard](https://github.com/Theo-Erickson/futo-tweaks) | An unofficial LSPosed / Vector module that adds keyfx to the official FUTO Keyboard app at runtime | Rooted phones that want to keep the official FUTO app and its updates | Apache-2.0 |
| [FXboard](https://github.com/Theo-Erickson/fxboard) | An FX keyboard: a fork of FUTO Keyboard with keyfx built in | Anyone, no root needed | FUTO Source First 1.1 |
| [FUTO Keyboard](https://keyboard.futo.org) (official) | The offline, private keyboard both apps build on. Not affiliated with these projects | Everyone | FUTO Source First 1.1 |

## The lab

The effects were designed in the lab, a mock keyboard in a single HTML file with a slider and a live preview for every setting. **[Open the lab](https://theo-erickson.github.io/keyfx/)** in any desktop or phone browser, or download [`lab/index.html`](lab/index.html) to use it offline.

The lab's section ids and setting keys match keyfx's schema exactly. Press **Export settings** in the lab, then paste the result into a host's **Import** box (FX for FUTO Keyboard and FXboard both have one) to copy your design to your phone. Anything the host doesn't support is skipped.

### Showcase mode and the README media

`lab/index.html?showcase` shows the keyboard alone, with a caption, for recording. It runs on keyfx's defaults and ignores saved settings, and recordings drive it through `window.showcase` (`only`, `set`, `defaults`, `caption`, `text`, `expect`).

The GIFs above are recorded from it with Readmotion, from `tools/readmotion/`. `showcase.py` there holds the effect gallery that FXboard and FX for FUTO Keyboard show too. To record them again:

```
python tools/readmotion/scenes.py
readmotion-cli capture tools/readmotion/readmotion.json
readmotion-cli build tools/readmotion/readmotion.json
```

`scenes.py` writes the recordings into the config, so edit it rather than the steps in the JSON. `build` also writes full-size MP4s of every clip to `tools/readmotion/.work/full/`.

## How it works

```mermaid
flowchart LR
  U["User touches<br/>the keyboard"] --> H["Host keyboard<br/>(e.g. FX for FUTO Keyboard)"]
  H -- "events: keyDown, keyTyped,<br/>deleteTap, swipePoint..." --> K["KeyFx Drawable"]
  H -- "setLayout: key rects,<br/>keyboard and suggestion bar" --> K
  P["SharedPreferences<br/>section.field keys"] -- "reload()" --> K
  K -- "draws over the<br/>keyboard window" --> S["Screen"]
```

1. The host adds `KeyFx` to an overlay covering the keyboard window.
2. The host tells keyfx where every key is (`setLayout`), in the Drawable's own coordinates.
3. As the user types, the host calls the event methods. keyfx runs the effects and invalidates itself while anything is animating.
4. Settings live in one `SharedPreferences`. The host calls `reload()` after a change.

## The host API

```java
// Layout and settings
fx.setLayout(FxLayout layout);          // keys + keyboard rect + suggestion rect, layer coordinates
fx.reload();                            // re-read settings (live reload)
fx.setSystemAccent(int color);          // Material You accent for accent = "system"
fx.setEnabled(boolean animationsOn);    // off when Android's "Remove animations" is on
fx.setInputField(editorInfo.inputType, editorInfo.imeOptions);  // privacy mode: no effects in password or incognito fields
fx.isEnabled();                         // false when either is off: send no events, read no text

// Events
fx.keyDown(FxKey k, float x, float y);
fx.keyTyped(FxKey k, String glyph, float x);           // glyph as typed, capitals included
fx.deleteTap(FxKey k, FxLetter... letters);            // everything one press deleted, text order
fx.deleteHoldStart(FxKey k); fx.deleteHoldLetter(FxLetter l); fx.deleteHoldEnd();  // hold: one call per letter, right to left
fx.longPressStart(FxKey k, float x, long timeoutMs); fx.longPressEnd();
fx.swipeStart(); fx.swipePoint(float x, float y, long t); fx.swipeEnd(); fx.swipeWord(String word); fx.swipeCancel();
fx.swipeGuess(String word);             // live best guess during a swipe, for the word highlight
fx.cursorMode(boolean on, float x, float y); fx.cursorMove(float x, float y);
fx.cursorStep(int dx, int dy);          // trackpad: call on each real cursor move (dx characters, dy lines), for the step pulse
fx.show(Bitmap snapshot, Runnable onDone);  // returns true if animating; host hides its view until onDone
fx.hide(Bitmap snapshot, Runnable onDone);  // CAP_HIDE_ANIMATION hosts only

// Hosts that draw more than the overlay
fx.setHost(FxHost host);                // redrawKeys() and wordChanged() callbacks
fx.look(FxKey k, KeyLook out);          // CAP_KEY_TRANSFORM: scale, move, fade or relabel (KeyLook.label) this real key now
fx.showNeedsSnapshot();                 // false: call show(null, onDone), keys animate through look()
fx.word();                              // CAP_SUGGESTION_STYLE: the predicted word and lit letters
fx.popupLayout(FxKey k, int n, RectF bounds, float[] outXY);  // CAP_POPUP_LAYOUT: bloom arc
fx.popupLook(int i, long msSinceOpen, float keyCx, float keyCy, float itemX, float itemY, KeyLook out);
KeyFx.capTitle(int cap); KeyFx.capReason(int cap);  // wording for settings screens
```

## Writing a host

1. **Attach.** Create a `KeyFx` and add it to an overlay that covers the keyboard window.
2. **Layout.** Build an `FxLayout` of `FxKey`s in the Drawable's coordinates, with the keyboard and suggestion bar rectangles, and call `setLayout()` whenever the keyboard changes (new layout, rotation, symbols page).
3. **Events.** Call the event methods from the points where your keyboard handles touches, typed keys, backspace and swipes.
4. **Privacy mode.** When input starts, call `setInputField(editorInfo.inputType, editorInfo.imeOptions)`. In password fields, shown or hidden, keyfx then draws nothing, so no effect gives away what is typed. It does the same in incognito fields (private browser tabs, and apps that set `IME_FLAG_NO_PERSONALIZED_LEARNING`) unless the user turns off the Privacy section's "Off in private tabs and incognito fields". The Privacy section's "Always on" switch keeps effects off in every field; hosts can offer a quick toggle for it by flipping the boolean preference `KeyFx.PRIVACY_ALWAYS_KEY`. Check `isEnabled()` before reading the app's text for backspace effects, so nothing is read there either. A choice value can need a capability too (`Field.valueRequires`); hosts without it don't offer that value, and a saved one reads as the default.
5. **Capabilities.** Declare what your host can do beyond drawing on top, with the `KeyFx.CAP_*` flags. Settings and sections that need a missing flag are hidden from that host's settings screen.

   | Flag | Lets keyfx |
   |---|---|
   | `CAP_KEY_TRANSFORM` | scale, shake, move, fade and relabel the real keys through `look()`: key pop, key grow trail, backspace glitch and lava shake, trackpad label fade, key-by-key show, and the show styles piano, decode and flap (those three are separate choice values gated with `Field.valueRequires`, and decode and flap swap in letters through `KeyLook.label`) |
   | `CAP_SUGGESTION_STYLE` | light up the predicted word in the suggestion bar through `word()` |
   | `CAP_POPUP_LAYOUT` | lay out the accent popup (bloom arc, wheel, column, grid, row) through `popupLayout()` and `popupLook()` |
   | `CAP_EXACT_WORD` | use the exact swiped word instead of a guess from committed text |
   | `CAP_HIDE_ANIMATION` | play the hide animation (all its styles) |

   Hosts with any of the first three also call `setHost()`, so keyfx can ask them to redraw.

6. **Settings.** keyfx reads one `SharedPreferences`, keys `"<sectionId>.<fieldKey>"`, with `"<sectionId>.on"` for sections that can be switched off. Ranges are floats and choices are strings. `Section` and `Field` describe every setting, so a host can generate its settings screen from them. Call `reload()` after a change to apply it at once.

## Easter eggs

keyfx can also hide easter eggs in a keyboard: phrases that get a reply in the suggestion bar (type `creeper` and the bar offers "aw man"), or play an effect. While an egg is on offer, the enter key shows a small egg as a hint, a **tell**. Eggs are off in password and private fields, and the settings get an "Easter eggs" section next to the others, with a switch for the eggs and one for the enter key tell.

The code lives in `com.theo.keyfx.eggs`, which has no Android code in it, so it can be tested and reused anywhere. Two Android classes connect it to keyfx: `EggFx` (a module that feeds typed events in and draws the tell) and `PrefsEggStore` (found and revealed eggs, kept in the same `SharedPreferences` as the settings). `KeyFx` owns one `EggEngine`, reached with `fx.eggs()`.

### The catalog

keyfx starts with an empty catalog, so nothing happens until the host chooses its eggs. The catalog is immutable: `add` and `remove` return a new one, and `setCatalog` swaps it in.

```java
// FXboard's eggs, the creeper below added to them, and one removed
Egg creeper = Egg.builder("creeper")
        .category(EggCategory.VIDEO_GAMES)
        .series("Minecraft")
        .name("Creeper")
        .hint("Something a creeper would want to hear")
        .trigger(EggTrigger.reply("creeper", "aw man"))
        .build();
fx.eggs().setCatalog(EggCatalog.defaults().add(creeper).remove("salt"));
```

`EggCatalog.defaults()` is FXboard's set and is opt in. Skip it to ship only your own eggs. A trigger's phrase must already be normalized (lowercase, no apostrophes, single spaces), and the trigger factories (`reply`, `replace`, `action`, `effect`) throw if it isn't. The builder needs a category, a name, a hint and at least one trigger. `shortTrigger()` limits an egg to the start of the text or after a sentence end, for phrases short enough to turn up in chat (like `gg`).

A trigger decides what a tap does:

| Trigger | A tap |
|---|---|
| `reply(phrase, slot)` | types the reply after what was typed |
| `replace(phrase, slot)` | deletes the typed phrase and types the reply |
| `action(phrase, slot, actionId)` | deletes the typed phrase and asks the host to run an action (`actionId` can be null) |
| `effect(phrase, slot, fxId)` | plays an effect when the word is finished, and types nothing |

Add `.toast("message")` to a trigger to have the host show a short message after a tap.

### Three levels of adoption

Pick how far your keyboard goes. Each level includes the one before.

**Tier 0: nothing to do.** `EggFx` listens to the typed events keyfx already gets (typed letters, deletes, swiped words, cursor moves) and keeps a rolling buffer of the last 64 characters. When a word ends, an effect egg whose phrase matches fires. Reply and action eggs never fire from the buffer, because they need the real text and a tap. The buffer is cleared when the field changes and when effects are switched off or privacy mode starts, since no events arrive then. It can still miss pastes and autocorrect, so an effect egg may occasionally miss. The effect plumbing is in place, but no effect ids ship yet, so `EggFx.play` currently does nothing.

**Tier 1: offers in the suggestion bar.** Describe the text around the cursor with an `EggText`. When you draw the bar, ask the engine for an offer and show `offer.slot`. When the user taps it, give the engine fresh text and apply the `EggEdit` it returns:

```java
EggText text = new EggText() {
    @Override public CharSequence before() { return ic.getTextBeforeCursor(64, 0); }
    @Override public int codePointAfter() {
        CharSequence after = ic.getTextAfterCursor(2, 0);
        return after == null || after.length() == 0 ? -1 : Character.codePointAt(after, 0);
    }
    @Override public boolean hasSelection() {
        CharSequence selected = ic.getSelectedText(0);
        return selected != null && selected.length() > 0;
    }
};

// When drawing the bar
EggOffer offer = fx.eggs().text(text, EggEngine.STYLE_NORMAL);
if (offer != null) showInBar(offer.slot);

// When the egg is tapped
EggEdit edit = fx.eggs().tapped(offer, text);
if (edit != null) {
    ic.deleteSurroundingText(edit.deleteBefore, 0);
    if (edit.text != null) ic.commitText(edit.text, 1);
    if (edit.action != null) runAction(edit.action);
    if (edit.toast != null) showToast(edit.toast);
}
```

Things to know:

- `codePointAfter()` is only called when the text before the cursor matches an egg, so a slow read there costs nothing most of the time. The engine checks it so an egg never offers in the middle of a word.
- `tapped()` checks the field and the text again before it returns an edit, because the bar may have been drawn before the text changed. It returns null when there is nothing to do, and the engine already includes any space before a reply in `edit.text`. `edit.replyCommitted()` tells you a reply was typed, for hosts that track their own space state.
- Pass `EggEngine.STYLE_SWIPE_UPDATE` while a swipe is being drawn and `STYLE_SWIPE_PENDING` once it ends but its word is not in the text yet. Both give no egg. Call `fx.eggs().noOffer()` when the bar shows something that can't carry an egg.
- `text()` reads the `EggText` without holding the engine's lock, so call it from one thread (the one that updates the bar). Two threads could finish out of order and restart the tell. `tapped()` may come from another thread.
- The `EggEnv` callbacks keyfx gives the engine (playing an effect, starting the tell) must not block, and `now()` is a monotonic clock (`SystemClock.uptimeMillis()`), so the tell is not thrown off by clock changes.

**Tier 2: the tell.** In hosts with `CAP_KEY_TRANSFORM`, `EggFx` draws the egg on the enter key through `KeyLook.label` for three seconds after a new egg appears, so you only need to draw your keys through `look()` as you already do. It follows the eggs switch rather than the effects switch, so it still shows with effects off, and it never shows in private fields. Without that capability the switch is hidden and the tell is off. Hosts that draw the hint themselves can poll `fx.eggs().tellActive()`.

### The egg menu

`fx.eggs().sections()` returns the menu: an `EggSection` per category in order, each with `EggEntry` items that carry the egg and whether it was found or revealed (`entry.locked()` means show the hint only). Eggs are marked found when they fire or are tapped. The store, at `fx.eggs().store()`, holds the rest:

```java
for (EggSection section : fx.eggs().sections()) {
    for (EggEntry entry : section.entries) {
        String line = entry.locked() ? entry.egg.hint : entry.egg.name;
    }
}
fx.eggs().store().reveal("creeper");   // mark one egg as revealed
fx.eggs().store().hideAll();           // clear revealed, keep found
```

## Adding keyfx to a project

keyfx is meant to be copied in with `git subtree`, so it arrives as plain files with no extra tooling, and anyone cloning your project gets it without submodules.

```bash
# Add keyfx to a project (once)
git remote add keyfx https://github.com/Theo-Erickson/keyfx.git
git subtree add --prefix=keyfx keyfx main --squash

# Pull keyfx updates
git subtree pull --prefix=keyfx keyfx main --squash

# Send fixes made inside keyfx/ back to the keyfx repo
git subtree push --prefix=keyfx keyfx <branch-name>
```

Then add `keyfx/src/main/java` to your app module's source set, or include it as a library module.

## FAQ

**Can I use keyfx in my own keyboard, including a paid one?**
Yes. keyfx is Apache-2.0. Keep the `LICENSE` and `NOTICE` files with your distribution and say what you changed. A credit link back here is appreciated but not required.

**Does keyfx need root or Xposed?**
No. keyfx is an ordinary library. Root is only needed by FX for FUTO Keyboard, which uses LSPosed to add keyfx to an app it can't rebuild.

**Does keyfx collect or send any data?**
No. It has no network code and no analytics. It sees only the events its host gives it and keeps nothing after an effect finishes.

**Will it slow down typing?**
Effects are drawn with plain `Canvas` calls, and keyfx only redraws while something is animating. Every effect can be switched off, and all of them switch off with Android's "Remove animations" setting.

**Why `git subtree` and not a Maven package?**
Hosts like FXboard need to build fully from source with no extra repositories, and subtree keeps the files plainly visible in the host. A published package may come later.

**Why are some settings missing in my app?**
They need a capability the host doesn't have. For example FX for FUTO Keyboard can't restyle FUTO's suggestion bar, so that setting will only appear in FXboard.

**Is this made by FUTO?**
No. keyfx, FX for FUTO Keyboard and FXboard are independent projects by Theo Erickson, and are not affiliated with or endorsed by FUTO.

**Where do I report a bug?**
Effect bugs (drawing, timing, settings) go in [keyfx issues](https://github.com/Theo-Erickson/keyfx/issues). Problems with hooking FUTO go to [FX for FUTO Keyboard](https://github.com/Theo-Erickson/futo-tweaks/issues), and problems with the fork to [FXboard](https://github.com/Theo-Erickson/fxboard/issues). Please don't report any of them to FUTO.

## Support

keyfx is free and always will be. If you enjoy the effects, in any app that uses them, you can support keyfx on [Ko-fi](https://ko-fi.com/theoerickson). Donations go to keyfx, the library, and to FX for FUTO Keyboard, which is also Apache-2.0. FXboard, as a fork of FUTO Keyboard, takes no donations itself.

## Licensing

```mermaid
flowchart LR
  K["keyfx<br/>effects library<br/>Apache-2.0 + NOTICE"]
  T["FX for FUTO Keyboard<br/>unofficial Vector/LSPosed module<br/>Apache-2.0"]
  F["FXboard<br/>fork of FUTO Keyboard<br/>FUTO Source First 1.1"]
  U["FUTO Keyboard (official)<br/>FUTO Source First 1.1"]
  K -- "git subtree" --> T
  K -- "git subtree" --> F
  U -- "forked from" --> F
  T -- "hooks at runtime, no FUTO code inside" --> U
```

| Project | License | Notes |
|---|---|---|
| keyfx | Apache-2.0 | Ship the `NOTICE` file with any distribution. |
| FX for FUTO Keyboard | Apache-2.0 | Contains no FUTO code; it hooks the official app at runtime. |
| FXboard | FUTO Source First 1.1 | The fork as a whole. The `keyfx/` folder inside it keeps its Apache-2.0 license and NOTICE. |

keyfx is licensed under the [Apache License 2.0](LICENSE). Copyright 2026 Theo Erickson.

keyfx, FX for FUTO Keyboard and FXboard are not affiliated with or endorsed by FUTO. FUTO and FUTO Keyboard are trademarks of FUTO Holdings, Inc., named here only to describe which keyboard the other projects work with. These projects claim no rights to them.
