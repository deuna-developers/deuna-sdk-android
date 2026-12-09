package com.deuna.maven

import android.content.Context
import com.deuna.maven.internal.modal.DeunaWidgetModalLauncher
import com.deuna.maven.shared.PaymentWidgetErrors
import com.deuna.maven.shared.Json
import com.deuna.maven.shared.WidgetIntegration
import com.deuna.maven.shared.enums.ThemeMode
import com.deuna.maven.widgets.configuration.NextActionWidgetConfiguration
import com.deuna.maven.widgets.next_action.NextActionCallbacks

fun DeunaSDK.initNextAction(
    context: Context,
    orderToken: String,
    callbacks: NextActionCallbacks,
    language: String? = null,
    theme: ThemeMode? = null,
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
        widgetConfiguration = NextActionWidgetConfiguration(
            sdkInstance = this,
            orderToken = orderToken,
            language = language,
            theme = theme,
            widgetIntegration = WidgetIntegration.MODAL,
            callbacks = callbacks,
            fraudCredentials = fraudCredentials,
            customUserAgent = customUserAgent,
            domain = domain,
        ).also { it.darkModeConfig = darkModeConfig },
    )
}
