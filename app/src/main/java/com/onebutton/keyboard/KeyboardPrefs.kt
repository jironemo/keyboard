package com.onebutton.keyboard

import android.content.Context
import android.content.SharedPreferences

data class KeyboardConfig(
    val appendSpace: Boolean = false,
    val hapticsEnabled: Boolean = true
) {
    fun textToCommit(): String = if (appendSpace) "$PHRASE " else PHRASE

    companion object {
        const val PHRASE = "ဂျီရို့ကိုချစ်တယ်"
        const val BUTTON_LABEL = "Suprise :3"
    }
}

object KeyboardPrefs {
    const val PREFS_NAME = "one_button_prefs"
    const val KEY_APPEND_SPACE = "append_space"
    const val KEY_HAPTICS_ENABLED = "haptics_enabled"

    fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(context: Context): KeyboardConfig {
        val p = prefs(context)
        return KeyboardConfig(
            appendSpace = p.getBoolean(KEY_APPEND_SPACE, false),
            hapticsEnabled = p.getBoolean(KEY_HAPTICS_ENABLED, true)
        )
    }

    fun save(context: Context, config: KeyboardConfig) {
        prefs(context).edit()
            .putBoolean(KEY_APPEND_SPACE, config.appendSpace)
            .putBoolean(KEY_HAPTICS_ENABLED, config.hapticsEnabled)
            .apply()
    }
}
