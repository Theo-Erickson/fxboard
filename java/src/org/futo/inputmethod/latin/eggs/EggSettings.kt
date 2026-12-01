// FXboard addition: the theme egg's stored state. The eggs themselves, their settings and found state live in keyfx.

package org.futo.inputmethod.latin.eggs

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import org.futo.inputmethod.latin.uix.SettingsKey

/** True while /time set night is in effect. */
val EggsNightOnSetting = SettingsKey(booleanPreferencesKey("easter_eggs_night_on"), false)

/** The theme in use before /time set night, restored by /time set day. */
val EggsDayThemeSetting = SettingsKey(stringPreferencesKey("easter_eggs_day_theme"), "")
