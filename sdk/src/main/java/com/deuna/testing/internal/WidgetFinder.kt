package com.deuna.testing.internal

import android.os.Handler
import android.os.Looper
import com.deuna.maven.web_views.deuna.DeunaWidget
import java.util.WeakHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Finds the [DeunaWidget] views that are on screen.
 *
 * Widgets register themselves while they are attached to a window ([register] / [unregister],
 * called from the main thread by the widget). It only keeps weak references, so it does not
 * keep a widget alive. It does not depend on any test library.
 */
internal object WidgetFinder {

    private val attached = WeakHashMap<DeunaWidget, Unit>()

    fun register(widget: DeunaWidget) { attached[widget] = Unit }

    fun unregister(widget: DeunaWidget) { attached.remove(widget) }

    fun visibleWidgets(): List<DeunaWidget> {
        var found: List<DeunaWidget> = emptyList()
        val latch = CountDownLatch(1)
        Handler(Looper.getMainLooper()).post {
            found = attached.keys.filter { it.isShown }
            latch.countDown()
        }
        latch.await(JsBridge.DEFAULT_TIMEOUT_MS, TimeUnit.MILLISECONDS)
        return found
    }
}
