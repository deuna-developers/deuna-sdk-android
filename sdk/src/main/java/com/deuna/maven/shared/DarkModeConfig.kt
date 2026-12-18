package com.deuna.maven.shared

import com.deuna.maven.shared.enums.ThemeMode

/**
 * Dark mode options for DEUNA widgets. Applied only when the resolved theme is dark
 * (`ThemeMode.DARK`, or `ThemeMode.SYSTEM` resolved to dark).
 *
 * New options may be added in the future without changing the SDK initialization signature.
 *
 * @property backgroundColor (Optional) Background color shown behind the WebView/loader while the
 * widget loads, as hex `#RRGGBB` (case-insensitive). Invalid or missing values silently fall back
 * to the default dark background (`#302E33`).
 */
class DarkModeConfig @JvmOverloads constructor(
    val backgroundColor: String? = null,
) {

    /** Final ARGB background color: [backgroundColor] when valid, otherwise the default. */
    internal val resolvedBackgroundColor: Int
        get() = parseHexColor(backgroundColor) ?: ThemeMode.DARK_BACKGROUND_COLOR

    internal companion object {
        private val HEX_COLOR_REGEX = Regex("^#[0-9a-fA-F]{6}$")

        /**
         * Parses `#RRGGBB` (surrounding whitespace is ignored) into an opaque ARGB int.
         * Returns null for anything else (alpha, shorthand, missing `#`, empty, garbage).
         */
        fun parseHexColor(value: String?): Int? {
            val trimmed = value?.trim() ?: return null
            if (!HEX_COLOR_REGEX.matches(trimmed)) return null
            val rgb = trimmed.substring(1).toLong(16).toInt()
            return rgb or (0xFF shl 24)
        }

        /** Single place that resolves the dark background color (config color or default). */
        fun resolveDarkBackgroundColor(config: DarkModeConfig?): Int =
            config?.resolvedBackgroundColor ?: ThemeMode.DARK_BACKGROUND_COLOR
    }
}
