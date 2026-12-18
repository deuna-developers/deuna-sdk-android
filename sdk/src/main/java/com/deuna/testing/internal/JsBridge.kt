package com.deuna.testing.internal

import android.os.Handler
import android.os.Looper
import android.webkit.WebView
import com.deuna.testing.api.DeunaTestingTimeoutException
import org.json.JSONObject
import org.json.JSONTokener
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Runs scripts in one WebView and hands back the decoded answer.
 * Depends only on the Android framework: it works under Espresso, Compose tests or UiAutomator.
 */
internal class JsBridge(private val webView: WebView) {

    private val main = Handler(Looper.getMainLooper())

    /**
     * Evaluates [js] and returns its result as a string, or null when the script returned
     * null/undefined. Must not be called from the main thread.
     *
     * @throws DeunaTestingTimeoutException when the WebView does not answer within [timeoutMs].
     */
    fun eval(js: String, timeoutMs: Long = DEFAULT_TIMEOUT_MS): String? {
        check(Looper.myLooper() != Looper.getMainLooper()) { "Call from the test thread, not the main thread" }
        var answer: String? = null
        val latch = CountDownLatch(1)
        main.post {
            try {
                webView.evaluateJavascript(js) { raw ->
                    answer = decode(raw)
                    latch.countDown()
                }
            } catch (e: Exception) {
                latch.countDown()
            }
        }
        if (!latch.await(timeoutMs, TimeUnit.MILLISECONDS)) {
            throw DeunaTestingTimeoutException("WebView did not answer within ${timeoutMs}ms")
        }
        return answer
    }

    internal fun <T> onMain(block: () -> T): T {
        var result: Result<T>? = null
        val latch = CountDownLatch(1)
        main.post {
            result = runCatching(block)
            latch.countDown()
        }
        if (!latch.await(DEFAULT_TIMEOUT_MS, TimeUnit.MILLISECONDS)) {
            throw DeunaTestingTimeoutException("Main thread did not respond within ${DEFAULT_TIMEOUT_MS}ms")
        }
        return result!!.getOrThrow()
    }

    companion object {
        const val DEFAULT_TIMEOUT_MS = 2000L

        /** Decodes the JSON-encoded value that [WebView.evaluateJavascript] returns. */
        fun decode(raw: String?): String? {
            if (raw == null) return null
            val decoded = runCatching { JSONTokener(raw).nextValue() }.getOrElse { return raw }
            return when (decoded) {
                null, JSONObject.NULL -> null
                is String -> decoded
                else -> decoded.toString()
            }
        }
    }
}
