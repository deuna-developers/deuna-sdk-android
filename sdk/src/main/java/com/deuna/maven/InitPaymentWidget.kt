package com.deuna.maven

import android.content.Context
import com.deuna.maven.internal.modal.DeunaWidgetModalLauncher
import com.deuna.maven.widgets.payment_widget.PaymentWidgetCallbacks
import com.deuna.maven.shared.Json
import com.deuna.maven.shared.PaymentWidgetErrors
import com.deuna.maven.shared.WidgetIntegration
import com.deuna.maven.shared.enums.ThemeMode
import com.deuna.maven.widgets.configuration.PaymentWidgetConfiguration

/**
 * Launch the payment widget View
 *
 * @param orderToken The order token that will be used to show the payment widget
 * @param context The application or activity context
 * @param callbacks An instance of PaymentWidgetCallbacks to receive event notifications.
 * @param userToken (Optional) A user authentication token that allows skipping the OTP flow and shows the user's saved cards.
 * @param styleFile (Optional) An UUID provided by DEUNA. This applies if you want to set up a custom style file.
 * @param paymentMethods (Optional) A list of allowed payment methods. This parameter determines what type of widget should be rendered.
 * @param checkoutModules (Optional) A list  display the payment widget with new patterns or with different functionalities
 * @param behavior (Optional) Widget behavior configuration.
 * Example — overriding deep-link callback URLs for a specific APM (e.g. when the order was
 * tokenized without callback_urls, falls back to the default DEUNA redirect bridge for any field left out):
 * ```
 * mapOf(
 *     "paymentMethods" to mapOf(
 *         "apms" to mapOf(
 *             "mercadopago_wallet" to mapOf(
 *                 "callback_urls" to mapOf(
 *                     "on_success" to "myapp://payment/success",
 *                     "on_canceled" to "myapp://payment/canceled",
 *                     "on_pending" to "myapp://payment/pending"
 *                 )
 *             )
 *         )
 *     )
 * )
 * ```
 * Note: on_failed is not configurable for mercadopago_wallet.
 */
fun DeunaSDK.initPaymentWidget(
    context: Context,
    orderToken: String,
    callbacks: PaymentWidgetCallbacks,
    userToken: String? = null,
    styleFile: String? = null,
    paymentMethods: List<Json> = emptyList(),
    checkoutModules: List<Json> = emptyList(),
    language: String? = null,
    theme: ThemeMode? = null,
    behavior: Json? = null,
    fraudCredentials: Json? = null,
    customUserAgent: String? = null,
    domain: String? = null,
) {

    if (orderToken.isEmpty()) {
        callbacks.onError?.invoke(
            PaymentWidgetErrors.invalidOrderToken
        )
        return
    }


    DeunaWidgetModalLauncher.launch(
        context = context,
        widgetConfiguration = PaymentWidgetConfiguration(
            sdkInstance = this,
            orderToken = orderToken,
            callbacks = callbacks,
            userToken = userToken,
            styleFile = styleFile,
            paymentMethods = paymentMethods,
            checkoutModules = checkoutModules,
            language = language,
            theme = theme,
            behavior = behavior,
            widgetIntegration = WidgetIntegration.MODAL,
            fraudCredentials = fraudCredentials,
            customUserAgent = customUserAgent,
            domain = domain,
        ).also { it.darkModeConfig = darkModeConfig },
    )
}
