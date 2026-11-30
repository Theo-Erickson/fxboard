// FXboard addition: stored settings for easter eggs.

package org.futo.inputmethod.latin.eggs

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import org.futo.inputmethod.latin.uix.SettingsKey

/** The master switch on the FXboard extras page. */
val EggsEnabledSetting = SettingsKey(booleanPreferencesKey("easter_eggs_enabled"), true)

/** Ids of the eggs this person has set off, for the egg menu in a later phase. */
val EggsFoundSetting = SettingsKey(stringSetPreferencesKey("easter_eggs_found"), emptySet<String>())

/** True while /time set night is in effect. */
val EggsNightOnSetting = SettingsKey(booleanPreferencesKey("easter_eggs_night_on"), false)

/** The theme in use before /time set night, restored by /time set day. */
val EggsDayThemeSetting = SettingsKey(stringPreferencesKey("easter_eggs_day_theme"), "")
