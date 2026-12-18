![](https://d-una-one.s3.us-east-2.amazonaws.com/gestionado_por_d-una.png)
# DeunaSDK Documentation
[![License](https://img.shields.io/github/license/deuna-developers/deuna-sdk-ios?style=flat-square)](https://github.com/deuna-developers/deuna-sdk-io/LICENSE)
[![Platform](https://img.shields.io/badge/platform-ios-blue?style=flat-square)](https://github.com/deuna-developers/deuna-sdk-ios#)

## Introduction

DeunaSDK is a Android-based SDK designed to facilitate integration with the DEUNA. This SDK provides a seamless way to initialize payments, handle success, error, and close actions, and manage configurations.

Get started with our [📚 integration guides](https://docs.deuna.com/docs/integracion-android-sdk) and [example projects](https://github.com/deuna-developers/deuna-sdk-android/tree/main/examples)



## Testing your integration (Android)

The SDK includes `DeunaTesting`, a small helper for **automated UI tests** of your own app. The DEUNA widgets run inside a WebView, and tools such as Espresso, Compose UI Test or UiAutomator only see the Android accessibility tree, not the widget's HTML. `DeunaTesting` finds the widget on screen and reaches its inputs and buttons through stable test IDs, so you do not write any JavaScript.

### Requirements and limits

* Use it **only in debug builds and with test cards**. It refuses to work in a non-debuggable app and in the `PRODUCTION` environment, and throws an `IllegalStateException`.
* It works with tests that run **inside your app process**: Espresso, Compose UI Test and UiAutomator with instrumentation (`androidTest`), including Firebase Test Lab.
* It does **not** work with tools that run outside the app process, such as Appium or Maestro, and not with Robolectric.
* It only operates on the widget's main page. It cannot reach cross-origin iframes, for example the card fields of some processors.
* It does not expose arbitrary JavaScript, cookies, network traffic or the value of an input. `valueLength()` returns only the number of letters and digits.

### Use

```kotlin
import com.deuna.testing.api.DeunaTesting

@Test
fun paysWithATestCard() {
    // Modal widgets open their own Activity. This waits until the widget is on screen.
    val widget = DeunaTesting.attachToResumedWidget(timeoutMs = 60_000)

    // The widget publishes its type and contract version on <body>.
    val contract = widget.waitUntilReady()
    assertEquals("payment", contract.widget)

    widget.element("deuna-card-number-input").fill("4242424242424242")
    widget.element("deuna-card-expiry-input").fill("1230")
    widget.element("deuna-card-cvv-input").fill("123")
    widget.element("deuna-card-holder-input").fill("Test User")
    widget.element("deuna-pay-button").click()
}
```

Call these methods from the test thread, never from the main thread.

If you embed the widget in your own screen and already hold the `DeunaWidget` view, use `DeunaTesting.attach(deunaWidget)` instead of `attachToResumedWidget`.

### API

| Call | What it does |
|---|---|
| `DeunaTesting.attachToResumedWidget(timeoutMs)` | Returns a handle to the widget on screen, or throws after the timeout. |
| `DeunaTesting.attach(widget)` | Returns a handle to a `DeunaWidget` you already hold. |
| `DeunaTesting.visibleWidgets()` | Handles of every widget on screen. |
| `handle.waitUntilReady(timeoutMs)` | Waits for the widget contract and returns `WidgetContract(widget, version)`. |
| `handle.element(testId)` | An element found by `data-deuna-testid`. |
| `element.exists()` / `element.waitUntilExists(timeoutMs)` | Checks, or waits, for the element. |
| `element.fill(value)` | Types into an input the way React expects. Returns `false` if not found. |
| `element.click()` | Clicks the element. Returns `false` if not found. |
| `element.text()` | Visible text of the element. |
| `element.valueLength()` | Number of letters and digits of an input, never the value. |
| `handle.blurActiveElement()` | Removes focus from the active field, to trigger validation. |

### Test IDs

These IDs are part of contract version `1` of the Payment Widget and the Vault Widget (the contract version comes from `data-deuna-contract`).

| Element | `data-deuna-testid` |
|---|---|
| Card number | `deuna-card-number-input` |
| Expiry date | `deuna-card-expiry-input` |
| CVV | `deuna-card-cvv-input` |
| Card holder | `deuna-card-holder-input` |
| Identity document number (for example RFC) | `deuna-document-number-input` |
| Identity document type selector | `deuna-document-number-country-select` |
| Pay button (it reads "Save" in the Vault Widget) | `deuna-pay-button` |

Other elements exist in the widget, such as containers and labels, but only the IDs above are documented here. The identity document fields only appear when the merchant configuration asks for them.

## FAQs
* ### How to get an **order token** ?
    To generate an order token, refer to our API documentation on our [API Referece](https://docs.deuna.com/reference/order_token)

* ### How to get an **user token** ?
    You'll need a registered user in DEUNA. Follow the instructions for ["User Registration"](https://docs.deuna.com/reference/users-register) in our API reference.

    Once you have a registered user, you can obtain an access token through a two-step process:

    **Request an OTP code**: Use our API for "[Requesting an OTP Code](https://docs.deuna.com/reference/request-otp)" via email.

    **Login with OTP code:** Use the retrieved code to "[Log in with OTP](https://docs.deuna.com/reference/login-with-otp)" and get an access token for your user.

## Author
DUENA Inc.

## License
DEUNA's SDKs and Libraries are available under the MIT license. See the LICENSE file for more info.
