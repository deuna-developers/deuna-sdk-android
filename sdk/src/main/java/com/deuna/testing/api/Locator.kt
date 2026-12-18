package com.deuna.testing.api

/** Stable attribute of the public DEUNA test-ID contract. */
const val DEUNA_TEST_ID_ATTRIBUTE = "data-deuna-testid"

/**
 * How to find an element inside a DEUNA widget. A locator is data: it is quoted before it reaches
 * the page, so it can never change the script that runs.
 */
sealed class Locator {

    /** JavaScript expression that evaluates to the element, or null. */
    internal abstract fun lookupJs(): String

    /** `[attribute="id"]`. Defaults to the stable `data-deuna-testid` contract. */
    data class TestId(
        val id: String,
        val attribute: String = DEUNA_TEST_ID_ATTRIBUTE,
    ) : Locator() {
        override fun lookupJs(): String =
            "document.querySelector(${JsLiteral.quote(cssAttribute(attribute, id))})"
    }

    /** HTML `id`. */
    data class Id(val id: String) : Locator() {
        override fun lookupJs(): String = "document.getElementById(${JsLiteral.quote(id)})"
    }

    /** Any CSS selector. */
    data class Css(val selector: String) : Locator() {
        override fun lookupJs(): String = "document.querySelector(${JsLiteral.quote(selector)})"
    }

    companion object {
        /** CSS attribute selector `[attribute="value"]` with [value] escaped. */
        fun cssAttribute(attribute: String, value: String): String =
            "[$attribute=\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\"]"
    }
}
