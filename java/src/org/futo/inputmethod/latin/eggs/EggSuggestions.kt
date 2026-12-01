// FXboard addition: shows keyfx's easter eggs in FUTO's suggestion bar and applies a tap on one.
// The rules (matching, privacy, re-checks, found state, the enter key tell) live in keyfx's
// EggEngine; this file only moves its offer into SuggestedWords and its edit into the text.
// The egg only goes into the copy sent to the bar. InputLogic keeps the real suggestions, so
// autocorrect on space never picks an egg and egg replies are never learned.

package org.futo.inputmethod.latin.eggs

import android.content.Context
import android.content.Intent
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import com.theo.keyfx.eggs.EggEngine
import com.theo.keyfx.eggs.EggOffer
import com.theo.keyfx.eggs.EggText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.futo.inputmethod.keyboard.KeyFxHost
import org.futo.inputmethod.latin.InputAttributes
import org.futo.inputmethod.latin.LastComposedWord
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
 * @param currentEditorInfo the live [EditorInfo] of the field being typed in. An extra privacy
 *   guard on top of keyfx's: on a field switch, the start-input path can draw the bar before
 *   keyfx hears about the new field.
 */
class EggSuggestions(
    private val context: Context,
    private val scope: CoroutineScope,
    private val currentEditorInfo: () -> EditorInfo?
) {
    private fun engine(): EggEngine? = KeyFxHost.active?.eggs

    /** Password, no-learning and no-suggestion fields, from the field that is current right now. */
    private fun fieldAllowed(): Boolean {
        // No editor info means the field is unknown, so treat it as private
        val editorInfo = currentEditorInfo() ?: return false
        val attrs = InputAttributes(editorInfo, false, context.packageName)
        return !attrs.mIsPasswordField && attrs.mShouldShowSuggestions && !attrs.mNoLearning
    }

    private fun textOf(conn: RichInputConnection) = object : EggText {
        override fun before(): CharSequence? = conn.getTextBeforeCursor(64, 0)
        override fun codePointAfter(): Int = conn.codePointAfterCursor
        override fun hasSelection(): Boolean = conn.hasSelection()
    }

    /** The bar is showing no egg, for example the plain neutral strip of a new field. */
    fun noOffer() {
        engine()?.noOffer()
    }

    /**
     * [words] with keyfx's egg added at the end, or null when no egg applies. Adding at the end
     * keeps the autocorrect word at its usual index.
     *
     * @param afterBatchCommit true when called after a swipe has composed its word; otherwise
     *   tail batch words are skipped because the swiped word is not in the text yet
     */
    fun decorate(
        words: SuggestedWords,
        conn: RichInputConnection,
        afterBatchCommit: Boolean = false
    ): SuggestedWords? {
        val engine = engine() ?: return null
        // Subclasses (punctuation strips) carry behavior a plain copy would lose
        if (words.javaClass != SuggestedWords::class.java || !fieldAllowed()) {
            engine.noOffer()
            return null
        }
        val style = when {
            words.mInputStyle == SuggestedWords.INPUT_STYLE_UPDATE_BATCH -> EggEngine.STYLE_SWIPE_UPDATE
            words.mInputStyle == SuggestedWords.INPUT_STYLE_TAIL_BATCH && !afterBatchCommit ->
                EggEngine.STYLE_SWIPE_PENDING
            else -> EggEngine.STYLE_NORMAL
        }
        val offer = engine.text(textOf(conn), style) ?: return null

        val info = SuggestedWordInfo(
            offer.slot, "", 0, SuggestedWordInfo.KIND_EASTER_EGG, null, 0, 0
        )
        val list = ArrayList(words.mSuggestedWordInfoList).apply { add(info) }
        return SuggestedWords(
            list, words.mRawSuggestions, words.mTypedWordInfo, words.mTypedWordValid,
            words.mWillAutoCorrect, words.mIsObsoleteSuggestions, words.mInputStyle,
            words.mSequenceNumber, words.mHighlightedCandidate
        )
    }

    /**
     * Handles a tap on the egg slot. Call on the main thread. keyfx checks the text again and
     * returns nothing unless it still shows the same egg.
     */
    fun pick(picked: SuggestedWordInfo, inputLogic: InputLogic, settingsValues: SettingsValues) {
        val engine = engine() ?: return
        if (!fieldAllowed()) return
        val conn = inputLogic.mConnection
        val edit = engine.tapped(EggOffer.forSlot(picked.mWord), textOf(conn)) ?: return

        conn.beginBatchEdit()
        conn.finishComposingText()
        inputLogic.mWordComposer.reset(true)
        if (edit.deleteBefore > 0) conn.deleteTextBeforeCursor(edit.deleteBefore)
        edit.text?.let { conn.commitText(it, 1) }
        conn.endBatchEdit()
        // The text before the cursor no longer ends with the last committed word, so backspace
        // must not try to revert that commit
        inputLogic.mLastComposedWord = LastComposedWord.NOT_A_COMPOSED_WORD
        // A reply gets a trailing space the way a picked suggestion does; this also clears a
        // leftover phantom space from a swipe or pick
        inputLogic.setSpaceStateAfterEggCommit(settingsValues, edit.replyCommitted())

        edit.action?.let { run(it) }
        edit.toast?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
    }

    /** keyfx's default catalog asks for these actions; unknown ids do nothing. */
    private fun run(action: String) {
        when (action) {
            "open_settings" -> {
                val intent = Intent()
                intent.setClass(context, SettingsActivity::class.java)
                intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK
                            or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
                            or Intent.FLAG_ACTIVITY_CLEAR_TOP
                )
                context.startActivity(intent)
            }
            // LatinIME watches THEME_KEY and redraws the keyboard when it changes
            "theme_night" -> scope.launch(Dispatchers.Default) {
                if (!context.getSetting(EggsNightOnSetting)) {
                    context.setSetting(EggsDayThemeSetting, context.getSetting(THEME_KEY))
                    context.setSetting(EggsNightOnSetting, true)
                }
                context.setSetting(THEME_KEY, DefaultDarkScheme.key)
            }
            "theme_day" -> scope.launch(Dispatchers.Default) {
                if (context.getSetting(EggsNightOnSetting)) {
                    context.setSetting(THEME_KEY, context.getSetting(EggsDayThemeSetting))
                    context.setSetting(EggsNightOnSetting, false)
                }
            }
        }
    }
}
