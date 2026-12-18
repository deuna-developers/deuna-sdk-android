package com.deuna.explore.domain

import com.deuna.maven.shared.enums.ThemeMode

enum class ExploreThemeMode(val title: String, val sdkThemeMode: ThemeMode) {
    LIGHT("Light", ThemeMode.LIGHT),
    DARK("Dark", ThemeMode.DARK),
    SYSTEM("System", ThemeMode.SYSTEM);

    /** True when the SDK dark background color can apply (DARK, or SYSTEM resolving to dark). */
    val supportsDarkBackground: Boolean
        get() = this == DARK || this == SYSTEM
}
