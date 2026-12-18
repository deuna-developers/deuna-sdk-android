package com.deuna.testing.api

import org.json.JSONObject

internal object JsLiteral {
    /** Quotes [value] as a JavaScript string literal. Handles quotes, backslashes and line breaks. */
    fun quote(value: String): String = JSONObject.quote(value)
}
