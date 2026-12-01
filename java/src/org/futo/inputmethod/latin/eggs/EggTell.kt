// FXboard addition: the easter egg tell. When an egg first appears in the suggestion bar, the
// enter key shows an egg for a few seconds. It is only a label: the key still sends Enter.

package org.futo.inputmethod.latin.eggs

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import org.futo.inputmethod.keyboard.KeyFxHost
import org.futo.inputmethod.keyboard.KeyboardSwitcher

/** The tell's timing, with no Android code so it runs in JVM unit tests. */
class EggTellState {
    companion object {
        const val DURATION_MS = 3000L
        const val GLYPH = "🥚"
    }

    @Volatile private var until = 0L
    @Volatile private var lastSlot: String? = null

    /**
     * Called each time the bar is drawn, with the egg slot it shows or null. Returns true when
     * this starts the tell: a new egg, or the same one again after the bar went without it.
     */
    @Synchronized
    fun offered(slot: String?, now: Long): Boolean {
        if (slot == null) { lastSlot = null; return false }
        if (slot == lastSlot) return false
        lastSlot = slot
        until = now + DURATION_MS
        return true
    }

    /** The text to draw on the enter key, or null for its own label. */
    fun label(now: Long): String? = if (now < until) GLYPH else null
}

object EggTell {
    private val state = EggTellState()
    private val main = Handler(Looper.getMainLooper())

    /** Reports the egg the bar is about to show (null for none). Any thread. */
    fun offered(slot: String?) {
        if (!state.offered(slot, SystemClock.uptimeMillis())) return
        main.post { redraw() }
        // Puts the enter key's own label back once the tell ends
        main.postDelayed({ redraw() }, EggTellState.DURATION_MS + 50)
    }

    /** For KeyboardView: the tell's text for the enter key, or null. */
    @JvmStatic
    fun label(): String? =
        // Privacy mode may have come on while the tell was showing
        if (KeyFxHost.isPrivacyActive()) null else state.label(SystemClock.uptimeMillis())

    private fun redraw() {
        KeyboardSwitcher.getInstance().mainKeyboardView?.invalidateAllKeys()
    }
}
