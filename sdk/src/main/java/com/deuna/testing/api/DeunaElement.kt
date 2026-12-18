package com.deuna.testing.api

/**
 * One element inside a DEUNA widget. Operations are a closed set, so no caller-written script
 * ever runs in the page. Operations that need the element return false/null when it is not there
 * and throw [DeunaTestingTimeoutException] when the WebView does not answer.
 */
class DeunaElement internal constructor(
    private val widget: DeunaWidgetHandle,
    private val locator: Locator,
) {
    private fun run(body: String): String? = widget.eval(
        """
        (function () {
          var el = ${locator.lookupJs()};
          if (!el) return 'not_found';
          $body
        })()
        """.trimIndent()
    )

    fun exists(): Boolean = run("return 'ok';") == "ok"

    /** Polls until the element exists or [timeoutMs] passes. */
    fun waitUntilExists(timeoutMs: Long = 10_000, pollMs: Long = 300): Boolean =
        widget.poll(timeoutMs, pollMs) { exists() }

    /** Clicks the element. False when it is not there. */
    fun click(): Boolean = run("el.click(); return 'ok';") == "ok"

    /**
     * Types [value] the way React expects (native setter, then input/change/blur/focusout).
     * False when the element is not there.
     */
    fun fill(value: String): Boolean = run(
        """
        el.focus();
        var setter = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value').set;
        setter.call(el, ${JsLiteral.quote(value)});
        el.dispatchEvent(new Event('input',  { bubbles: true }));
        el.dispatchEvent(new Event('change', { bubbles: true }));
        el.dispatchEvent(new FocusEvent('blur',     { bubbles: true, cancelable: true }));
        el.dispatchEvent(new FocusEvent('focusout', { bubbles: true, cancelable: true }));
        el.blur();
        return 'ok';
        """.trimIndent()
    ) == "ok"

    /** Visible text of the element, or null when it is not there. */
    fun text(): String? = run("return (el.innerText || '').trim();").takeIf { it != "not_found" }

    /** Count of letters and digits in the input, never its value. Null when not there. */
    fun valueLength(): Int? = run(
        "return typeof el.value === 'string' ? String(el.value.replace(/[^a-zA-Z0-9]/g, '').length) : '0';"
    )?.takeIf { it != "not_found" }?.toIntOrNull()
}
