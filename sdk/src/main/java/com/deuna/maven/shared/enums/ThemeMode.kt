package com.deuna.maven.shared.enums

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources

enum class ThemeMode(val value: String) {
    LIGHT("light"),
    DARK("dark"),
    SYSTEM("system");

    companion object {
        const val DARK_BACKGROUND_COLOR: Int = 0xFF302E33.toInt()
    }

    fun resolvedValue(context: Context? = null): String {
        return when (this) {
            LIGHT -> LIGHT.value
            DARK -> DARK.value
            SYSTEM -> {
                val config = context?.resources?.configuration ?: Resources.getSystem().configuration
                val nightModeFlags = config.uiMode and Configuration.UI_MODE_NIGHT_MASK
                if (nightModeFlags == Configuration.UI_MODE_NIGHT_YES) DARK.value else LIGHT.value
            }
        }
    }
}
