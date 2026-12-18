package com.deuna.testing.api

import android.content.pm.ApplicationInfo
import com.deuna.maven.DeunaSDK
import com.deuna.maven.shared.Environment
import com.deuna.maven.web_views.deuna.DeunaWidget
import com.deuna.testing.internal.WidgetFinder

/**
 * Entry point of the DEUNA testing tools.
 *
 * Works with any in-process Android test (Espresso, Compose UI Test, UiAutomator with
 * instrumentation): it only needs the widget view. Use only in debug apps and with test cards.
 */
object DeunaTesting {

    /** Widgets of the Activities that are resumed right now. Empty when none is on screen. */
    fun visibleWidgets(): List<DeunaWidgetHandle> =
        WidgetFinder.visibleWidgets().mapNotNull { view ->
            runCatching { attach(view) }.getOrNull()
        }

    /** Embedded mode: you already hold the [DeunaWidget]. */
    fun attach(widget: DeunaWidget): DeunaWidgetHandle {
        val debuggable = widget.context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
        check(debuggable) { "DEUNA testing tools only work in debuggable apps" }
        val environment = runCatching { DeunaSDK.shared.environment }.getOrNull()
        check(environment != Environment.PRODUCTION) {
            "DEUNA testing tools do not work in the PRODUCTION environment"
        }
        return DeunaWidgetHandle(widget)
    }

    /** Modal mode: the SDK opens its own Activity, so look for the widget on screen. */
    fun attachToResumedWidget(timeoutMs: Long = 30_000): DeunaWidgetHandle {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (true) {
            visibleWidgets().firstOrNull()?.let { return it }
            check(System.currentTimeMillis() < deadline) { "No DeunaWidget on screen within ${timeoutMs}ms" }
            Thread.sleep(300)
        }
    }
}
