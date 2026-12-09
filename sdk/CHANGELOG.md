## [Unreleased]
- Added `DarkModeConfig(backgroundColor: String?)` and an optional `darkModeConfig` parameter on `DeunaSDK` / `DeunaSDK.initialize` to customize the background shown while a widget loads in dark mode. Accepts only `#RRGGBB`; invalid or missing values fall back to the default `#302E33`. Existing 2-argument constructor/`initialize` signatures remain available (`@JvmOverloads`).

## [2.12.0]
- Added `ThemeMode` (`LIGHT`, `DARK`, `SYSTEM`) dark mode support across all widgets (`initPaymentWidget`, `initElements`, `initCheckout`, `initNextAction`, `initVoucherWidget`, and widget configurations), forwarding the resolved `theme` query parameter to the WebView URL.

## [2.9.0]
Added support for:

- Embedded widgets.
- Hide pay Button.
- Generate fingerprint.
- Next Action Widget.
- Removed deprecated functions.
- Updated example app.

## [2.4.0-beta.1]
- Added support for the new payment widget. Check the implementation [here](https://docs.deuna.com/docs/integracion-payment-widget-android).

* **BREAKING CHANGES:**
* `OrderResponse` was replaced by `Map<String,Any>`.
* `ElementsResponse` was replaced by `Map<String,Any>`].
* `CheckoutError` was replaced by `PaymentsError`.

## [2.1.1]
- Set compileSdk to 32.

## [2.0.3]
- Fixed sandbox domains.

## [2.0.2]
- Updated dependency version to `2.0.2`.

## [2.0.1]
- Fixed bad elements URL on production.

## [2.0.0]

### Changed

* **Renamed classes:**
  * `DeUnaSdk` to `DeunaSDK`
  * `Callbacks` to `CheckoutCallbacks`
  * `OrderResponse` to `CheckoutResponse`
  * `CheckoutEvents` to `CheckoutEvent`
* **Changed parameter order in event listener handlers:**
  * **Before:**
      ```kotlin
      Callbacks().apply {
          eventListener = { response, type ->
              
          }
      }
      
      ElementCallbacks().apply {
          eventListener = { response, type ->
              
          }
      }
      ```
  * **Now:**
      ```kotlin
      CheckoutCallbacks().apply {
          eventListener = { type, response ->
              
          }
      }
      
      ElementCallbacks().apply {
          eventListener = { type, response ->
              
          }
      }
      ```