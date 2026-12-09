package com.deuna.maven.widgets.configuration

import com.deuna.maven.DeunaSDK
import com.deuna.maven.shared.DarkModeConfig
import com.deuna.maven.shared.DeunaLogs
import com.deuna.maven.shared.Json
import com.deuna.maven.shared.enums.ThemeMode
import java.net.URL

sealed class DeunaWidgetConfiguration(
    val sdkInstance: DeunaSDK,
    val hidePayButton: Boolean,
    val fraudCredentials: Json? = null,
    val customUserAgent: String? = null,
    val domain: String? = null,
    val autoResizeConfig: AutoResizeConfig? = null,
) {
    open val theme: ThemeMode? = null

    /**
     * Dark mode options. The init* functions copy the SDK's value here; when null the SDK's
     * [DeunaSDK.darkModeConfig] is used.
     */
    var darkModeConfig: DarkModeConfig? = null

    /** Resolved dark background color (config color or default `#302E33`). */
    internal val darkBackgroundColor: Int
        get() = DarkModeConfig.resolveDarkBackgroundColor(darkModeConfig ?: sdkInstance.darkModeConfig)

    var onCloseByUser: (() -> Unit)? = null
    @Volatile
    internal var hasReportedSuccess: Boolean = false
    abstract val link: String


    /**
     * Overrides the domain in the link with the provided domain.
     * If the domain contains https:// or http://, it will replace the entire link.
     * Otherwise, it will only replace the domain part of the link.
     */
    fun overrideBaseUrl(baseUrl: String, replaceWith: String): String {
        try { // extract the domain from the link
            val url = URL(baseUrl)

            // first check if replaceWith contains https:// or http://
            if (replaceWith.startsWith("http://") || replaceWith.startsWith("https://")) {
                val originalHost = if (url.port != -1) {
                    "${url.host}:${url.port}"
                } else {
                    url.host
                }

                return baseUrl.replace("${url.protocol}://$originalHost", replaceWith)
            }

            // For domain without protocol, preserve original protocol and port
            val originalHost = if (url.port != -1) {
                "${url.host}:${url.port}"
            } else {
                url.host
            }

            return baseUrl.replace(originalHost, replaceWith)
        } catch (e: Exception) {
            DeunaLogs.error(e.message ?: "")
            return baseUrl
        }
    }
}
