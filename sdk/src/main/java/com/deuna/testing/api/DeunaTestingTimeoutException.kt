package com.deuna.testing.api

/** A WebView did not answer a script in time. Different from "the element is not there". */
class DeunaTestingTimeoutException(message: String) : RuntimeException(message)
