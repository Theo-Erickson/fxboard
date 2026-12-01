// FXboard addition: puts an easter egg into the suggestions the bar shows, and handles a tap on it.
// The egg only goes into the copy sent to the bar. InputLogic keeps the real suggestions, so
// autocorrect on space never picks an egg and egg replies are never learned.

package org.futo.inputmethod.latin.eggs

import android.content.Context
import android.content.Intent
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.futo.inputmethod.keyboard.KeyFxHost
import org.futo.inputmethod.latin.InputAttributes
import org.futo.inputmethod.latin.LastComposedWord
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.RichInputConnection
import org.futo.inputmethod.latin.SuggestedWords
import org.futo.inputmethod.latin.SuggestedWords.SuggestedWordInfo
import org.futo.inputmethod.latin.inputlogic.InputLogic
import org.futo.inputmethod.latin.settings.SettingsValues
import org.futo.inputmethod.latin.uix.THEME_KEY
import org.futo.inputmethod.latin.uix.getSetting
import org.futo.inputmethod.latin.uix.setSetting
import org.futo.inputmethod.latin.uix.settings.SettingsActivity
import org.futo.inputmethod.latin.uix.theme.presets.DefaultDarkScheme

/**
 * @param currentEditorInfo the live [EditorInfo] of the field being typed in. Privacy is decided
 *   from it, not from the cached settings: on a field switch, the start-input path can draw the
 *   bar before the settings (and their InputAttributes) are reloaded for the new field.
 */
class EggSuggestions(
    private val context: Context,
    private val scope: CoroutineScope,
    private val currentEditorInfo: () -> EditorInfo?
) {
    /**
     * The checks that apply both when the bar is drawn and when the egg is tapped, other than the
     * word boundary after the cursor: the master switch, no private or no-suggestion fields, and
     * no active selection. These read nothing from the app beyond the current EditorInfo.
     */
    private fun fieldAllowed(conn: RichInputConnection): Boolean {
        if (!context.getSetting(EggsEnabledSetting)) return false
        // Privacy mode blanks the bar, so an egg (or the tell) would give away what was typed
        if (KeyFxHost.isPrivacyActive()) return false
        // No editor info means the field is unknown, so treat it as private
        val editorInfo = currentEditorInfo() ?: return false
        // The same rules upstream uses for password, no-learning (incognito) and no-suggestion
        // fields, built fresh from the field that is current right now
        val attrs = InputAttributes(editorInfo, false, context.packageName)
        if (attrs.mIsPasswordField || !attrs.mShouldShowSuggestions || attrs.mNoLearning) return false
        if (conn.hasSelection()) return false
        return true
    }

    /** True when the cursor is at the end of a word. Asks the app for uncached text. */
    private fun atWordEnd(conn: RichInputConnection): Boolean =
        EggMatcher.isBoundaryAfterCursor(conn.codePointAfterCursor)

    private fun matchNow(conn: RichInputConnection): EggMatch? =
        EggMatcher.match(conn.getTextBeforeCursor(64, 0))

    /**
     * [words] with the matching egg added at the end, or null when no egg applies.
     * Adding at the end keeps the autocorrect word at its usual index.
     *
     * @param afterBatchCommit true when called after a swipe has composed its word; otherwise
     *   tail batch words are skipped because the swiped word is not in the text yet
     */
    fun decorate(
        words: SuggestedWords,
        conn: RichInputConnection,
        afterBatchCommit: Boolean = false
    ): SuggestedWords? {
        val decorated = decorateEgg(words, conn, afterBatchCommit)
        // The enter key tell starts when an egg first appears
        EggTell.offered(decorated?.mSuggestedWordInfoList?.lastOrNull()?.mWord)
        return decorated
    }

    // The egg check itself; decorate also reports the result to the enter key tell
    private fun decorateEgg(
        words: SuggestedWords,
        conn: RichInputConnection,
        afterBatchCommit: Boolean
    ): SuggestedWords? {
        // Subclasses (punctuation strips) carry behavior a plain copy would lose
        if (words.javaClass != SuggestedWords::class.java) return null
        if (words.mInputStyle == SuggestedWords.INPUT_STYLE_UPDATE_BATCH) return null
        if (words.mInputStyle == SuggestedWords.INPUT_STYLE_TAIL_BATCH && !afterBatchCommit) return null
        if (!fieldAllowed(conn)) return null

        // The cached text match runs first, so the uncached call for the text after the cursor
        // only happens when an egg actually matches
        val match = matchNow(conn) ?: return null
        if (!atWordEnd(conn)) return null

        val info = SuggestedWordInfo(
            match.trigger.slot, "", 0, SuggestedWordInfo.KIND_EASTER_EGG, null, 0, 0
        )
        val list = ArrayList(words.mSuggestedWordInfoList).apply { add(info) }
        return SuggestedWords(
            list, words.mRawSuggestions, words.mTypedWordInfo, words.mTypedWordValid,
            words.mWillAutoCorrect, words.mIsObsoleteSuggestions, words.mInputStyle,
            words.mSequenceNumber, words.mHighlightedCandidate
        )
    }

    /**
     * Handles a tap on the egg slot. Call on the main thread. The bar is drawn from a background
     * thread after a delay, so the text may have changed since; the tap checks again and does
     * nothing unless the text still shows the same egg.
     */
    fun pick(picked: SuggestedWordInfo, inputLogic: InputLogic, settingsValues: SettingsValues) {
        val conn = inputLogic.mConnection
        if (!fieldAllowed(conn) || !atWordEnd(conn)) return
        val match = EggMatcher.confirmPick(matchNow(conn), picked.mWord) ?: return
        val trigger = match.trigger

        conn.beginBatchEdit()
        conn.finishComposingText()
        inputLogic.mWordComposer.reset(true)
        if (trigger.replace || trigger.action != null) {
            conn.deleteTextBeforeCursor(match.rawLength)
        }
        if (trigger.action == null) {
            val before = conn.getTextBeforeCursor(1, 0)
            val gap = if (before.isNullOrEmpty() || before.last().isWhitespace()) "" else " "
            conn.commitText(gap + trigger.typed, 1)
        }
        conn.endBatchEdit()
        // The text before the cursor no longer ends with the last committed word, so backspace
        // must not try to revert that commit
        inputLogic.mLastComposedWord = LastComposedWord.NOT_A_COMPOSED_WORD
        // A reply gets a trailing space the way a picked suggestion does; this also clears a
        // leftover phantom space from a swipe or pick
        inputLogic.setSpaceStateAfterEggCommit(settingsValues, trigger.action == null)

        trigger.action?.let { run(it) }
        markFound(match.egg.id)
    }

    private fun run(action: EggAction) {
        when (action) {
            EggAction.OPEN_SETTINGS -> {
                val intent = Intent()
                intent.setClass(context, SettingsActivity::class.java)
                intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK
                            or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
                            or Intent.FLAG_ACTIVITY_CLEAR_TOP
                )
                context.startActivity(intent)
            }
            EggAction.CREATIVE ->
                Toast.makeText(context, R.string.egg_creative_toast, Toast.LENGTH_SHORT).show()
            // LatinIME watches THEME_KEY and redraws the keyboard when it changes
            EggAction.NIGHT -> scope.launch(Dispatchers.Default) {
                if (!context.getSetting(EggsNightOnSetting)) {
                    context.setSetting(EggsDayThemeSetting, context.getSetting(THEME_KEY))
                    context.setSetting(EggsNightOnSetting, true)
                }
                context.setSetting(THEME_KEY, DefaultDarkScheme.key)
            }
            EggAction.DAY -> scope.launch(Dispatchers.Default) {
                if (context.getSetting(EggsNightOnSetting)) {
                    context.setSetting(THEME_KEY, context.getSetting(EggsDayThemeSetting))
                    context.setSetting(EggsNightOnSetting, false)
                }
            }
        }
    }

    private fun markFound(id: String) {
        scope.launch(Dispatchers.Default) {
            val found = context.getSetting(EggsFoundSetting)
            if (id !in found) context.setSetting(EggsFoundSetting, found + id)
        }
    }
}
