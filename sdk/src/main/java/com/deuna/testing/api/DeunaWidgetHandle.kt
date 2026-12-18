package com.deuna.testing.api

import android.webkit.WebView
import com.deuna.maven.web_views.deuna.DeunaWidget
import com.deuna.testing.internal.JsBridge
import org.json.JSONArray
import org.json.JSONObject

/** Contract the widget publishes on `<body>`. */
data class WidgetContract(val widget: String?, val version: String?)

/** A DEUNA widget on screen. Get one from [DeunaTesting]. */
class DeunaWidgetHandle internal constructor(private val view: DeunaWidget) {

    private val bridge = JsBridge(view.webView)

    /** Escape hatch for the in-repo helper only (taps by coordinates, network capture). */
    internal val rawWebView: WebView get() = view.webView

    internal fun eval(js: String, timeoutMs: Long = JsBridge.DEFAULT_TIMEOUT_MS): String? =
        bridge.eval(js, timeoutMs)

    internal fun poll(timeoutMs: Long, pollMs: Long, attempt: () -> Boolean): Boolean {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (true) {
            if (runCatching(attempt).getOrDefault(false)) return true
            if (System.currentTimeMillis() >= deadline) return false
            Thread.sleep(pollMs)
        }
    }

    fun element(testId: String): DeunaElement = DeunaElement(this, Locator.TestId(testId))

    fun element(locator: Locator): DeunaElement = DeunaElement(this, locator)

    fun contract(): WidgetContract? {
        val json = eval(
            """
            (function () {
              var w = document.body && document.body.getAttribute('data-deuna-widget');
              if (!w) return null;
              return JSON.stringify({ widget: w, version: document.body.getAttribute('data-deuna-contract') });
            })()
            """.trimIndent()
        ) ?: return null
        val o = JSONObject(json)
        return WidgetContract(o.optString("widget"), o.optString("version"))
    }

    /** Waits until the widget publishes its contract on `<body>`. */
    fun waitUntilReady(timeoutMs: Long = 30_000): WidgetContract {
        var published: WidgetContract? = null
        val ready = poll(timeoutMs, 300) { contract().also { published = it } != null }
        check(ready) { "DEUNA widget did not publish data-deuna-widget within ${timeoutMs}ms" }
        return published!!
    }

    /** Blurs the focused element, firing the events React listens to. */
    fun blurActiveElement() {
        eval(
            """
            (function () {
              var el = document.activeElement;
              if (el && el !== document.body) {
                el.dispatchEvent(new FocusEvent('blur',     { bubbles: true, cancelable: true }));
                el.dispatchEvent(new FocusEvent('focusout', { bubbles: true, cancelable: true }));
                el.blur();
              }
              return 'ok';
            })()
            """.trimIndent()
        )
    }

    /** True when the page text contains any of [keywords], ignoring case. */
    fun containsAnyText(keywords: List<String>): Boolean = eval(
        """
        (function () {
          var text = ((document.body && document.body.innerText) || '').toLowerCase();
          var keywords = ${JSONArray(keywords)};
          for (var i = 0; i < keywords.length; i++) {
            if (text.indexOf(String(keywords[i]).toLowerCase()) !== -1) return 'found';
          }
          return 'not_found';
        })()
        """.trimIndent()
    ) == "found"

    fun currentUrl(): String? = bridge.onMain { view.webView.url }
}
