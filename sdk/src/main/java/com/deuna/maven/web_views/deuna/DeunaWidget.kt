package com.deuna.maven.web_views.deuna

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import androidx.activity.result.contract.ActivityResultContracts
import com.deuna.maven.DeunaSDK
import com.deuna.maven.generateFraudId
import com.deuna.maven.widgets.checkout_widget.CheckoutBridge
import com.deuna.maven.widgets.elements_widget.ElementsBridge
import com.deuna.maven.widgets.payment_widget.PaymentWidgetBridge
import com.deuna.maven.shared.DeunaBridge
import com.deuna.maven.shared.DeunaLogs
import com.deuna.maven.shared.ElementsErrors
import com.deuna.maven.shared.Json
import com.deuna.maven.shared.NetworkUtils
import com.deuna.maven.shared.PaymentWidgetErrors
import com.deuna.maven.shared.enums.CloseAction
import com.deuna.maven.shared.extensions.findComponentActivity
import com.deuna.maven.shared.extensions.findFragmentActivity
import com.deuna.maven.web_views.ExternalUrlBrowser
import com.deuna.maven.web_views.ExternalUrlHelper
import com.deuna.maven.web_views.base.BaseWebView
import com.deuna.maven.web_views.deuna.extensions.buildBridge
import com.deuna.maven.web_views.deuna.extensions.getExternalUrlBrowser
import com.deuna.maven.web_views.file_downloaders.TakeSnapshotBridge
import com.deuna.maven.web_views.file_downloaders.downloadFile
import com.deuna.maven.web_views.file_downloaders.runOnUiThread
import com.deuna.maven.widgets.configuration.DeunaWidgetConfiguration
import org.json.JSONObject


@Suppress("UNCHECKED_CAST")
class DeunaWidget(context: Context, attrs: AttributeSet? = null) : BaseWebView(context, attrs) {

    /// When this var is false the close feature is disabled
    var closeEnabled = true

    var isWebViewLoaded = false

    val takeSnapshotBridge = TakeSnapshotBridge("paymentWidgetTakeSnapshotBridge")

    var widgetConfiguration: DeunaWidgetConfiguration? = null

    // Enum used to save what action closes the widget in modal
    var closeAction = CloseAction.systemAction

    var bridge: DeunaBridge? = null

    var deunaFraudId: String? = null

    // Stores automatic redirects already opened during this widget session
    // to avoid reopening the same browser tab after returning via deep link.
    private val openedAutomaticExternalUrls = mutableSetOf<String>()

    private var fraudCredentials: Json? = null
    private var customUserAgent: String? = null
    private var autoResizeBridge: AutoResizeBridge? = null

    inner class AutoResizeBridge {
        val bridgeName = "deunaAutoResize"

        var onScrollBy: ((Float) -> Unit)? = null

        @JavascriptInterface
        fun updateHeight(heightCssStr: String) {
            val heightCss = heightCssStr.toFloatOrNull() ?: return
            val heightPx = (heightCss * resources.displayMetrics.density).toInt()
            if (heightPx <= 0) return
            val minPx = (resources.displayMetrics.density * (widgetConfiguration?.autoResizeConfig?.initialHeightDp ?: 150)).toInt()
            val finalHeight = heightPx.coerceAtLeast(minPx)
            post {
                val lp = layoutParams ?: ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    finalHeight,
                )
                lp.height = finalHeight
                layoutParams = lp
                requestLayout()
            }
        }

        @JavascriptInterface
        fun scrollBy(amountCssStr: String) {
            val amountCss = amountCssStr.toFloatOrNull() ?: return
            if (amountCss <= 0f) return
            val amountPx = amountCss * resources.displayMetrics.density
            post { onScrollBy?.invoke(amountPx) }
        }

        @JavascriptInterface
        fun disallowParentScroll() {
            post { parent?.requestDisallowInterceptTouchEvent(true) }
        }

        @JavascriptInterface
        fun allowParentScroll() {
            post { parent?.requestDisallowInterceptTouchEvent(false) }
        }
    }

    fun setOnScrollByCallback(callback: (Float) -> Unit) {
        autoResizeBridge?.onScrollBy = callback
    }

    fun onKeyboardHeightChanged(keyboardHeightPx: Int) {
        val bridge = autoResizeBridge ?: return
        webView.evaluateJavascript(
            """(function(){try{var el=document.activeElement;if(!el||el.tagName==='BODY'||el.tagName==='HTML')return null;var r=el.getBoundingClientRect();return {b:r.bottom};}catch(e){return null;}})()"""
        ) { result ->
            val obj = try { result?.let { JSONObject(it) } } catch (e: Exception) { null } ?: return@evaluateJavascript
            val bottomCss = obj.optDouble("b", -1.0)
            if (bottomCss < 0) return@evaluateJavascript

            val density = resources.displayMetrics.density
            val bottomPx = (bottomCss * density).toFloat()

            val loc = IntArray(2)
            getLocationOnScreen(loc)
            val widgetTopPx = loc[1]

            val activity = context.findComponentActivity() ?: context.findFragmentActivity()
            val windowHeight = activity?.window?.decorView?.height
                ?: resources.displayMetrics.heightPixels
            val visibleBottom = windowHeight - keyboardHeightPx

            val elementAbsoluteBottom = widgetTopPx + bottomPx
            val overlap = elementAbsoluteBottom - visibleBottom

            if (overlap > 0f) {
                post {
                    val onScroll = bridge.onScrollBy
                    if (onScroll != null) {
                        onScroll.invoke(overlap + 80f)
                    } else {
                        val rect = android.graphics.Rect(0, (bottomPx - 100).toInt(), width, (bottomPx + 80).toInt())
                        requestRectangleOnScreen(rect, false)
                    }
                }
            }
        }
    }

    fun setFraudCredentials(fraudCredentials: Json?) {
        this.fraudCredentials = fraudCredentials
    }

    fun setCustomUserAgent(customUserAgent: String?) {
        this.customUserAgent = customUserAgent
    }

    fun buildSuccessPayload(payload: Json): Json {
        val enrichedPayload = payload.toMutableMap<String, Any?>()
        val userAgent = webView.settings.userAgentString
        if (!userAgent.isNullOrBlank()) {
            enrichedPayload["user_agent"] = userAgent
        }
        val fraudId = deunaFraudId
        enrichedPayload["fraud_id"] = if (fraudId.isNullOrBlank()) null else fraudId
        return enrichedPayload
    }


    // Load the URL in the WebView
    @SuppressLint("SetJavaScriptEnabled")
    fun launch(url: String, javascriptToInject: String? = null) {
        openedAutomaticExternalUrls.clear()

        widgetConfiguration?.autoResizeConfig?.let { config ->
            autoResizeBridge = AutoResizeBridge().also {
                webView.addJavascriptInterface(it, it.bridgeName)
            }
            val initPx = (config.initialHeightDp * resources.displayMetrics.density).toInt()
            post {
                val lp = layoutParams ?: ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, initPx)
                lp.height = initPx
                layoutParams = lp
            }
        }

        fraudCredentials?.let {
            widgetConfiguration?.sdkInstance?.generateFraudId(
                context = context,
                params = it,
                callback = { fraudId ->
                    deunaFraudId = fraudId

                    if (isWebViewLoaded) {
                        webView.evaluateJavascript(
                            "window.getFraudId = function() { return '${deunaFraudId ?: ""}'; };",
                            null
                        )
                    }
                }
            )
        }


        webView.addJavascriptInterface(takeSnapshotBridge, takeSnapshotBridge.name)
        buildBridge()
        initialize()

        // Add JavascriptInterface
        bridge?.let {
            DeunaLogs.info("Adding bridge ${it.name}")
            webView.addJavascriptInterface(it, it.name)
        }
        if (!customUserAgent.isNullOrBlank()) {
            webView.settings.userAgentString = customUserAgent
        }

        fun jsToInjectCallback(): String {
            var js = """
        console.log = function(message) {
            android.consoleLog(message);
        };
         
         window.xprops = {
             hidePayButton: ${widgetConfiguration?.hidePayButton ?: false},
             onEventDispatch : function (event) {
                 android.postMessage(JSON.stringify(event));
             },
             onCustomCssSubscribe: function (setCustomCSS)  {
                 window.setCustomCss = setCustomCSS;
             },
             onCustomStyleSubscribe: function (setCustomStyle)  {
                 window.setCustomStyle = setCustomStyle;
             },
             onRefetchOrderSubscribe: function (refetchOrder) {
                 window.deunaRefetchOrder = refetchOrder;
             },
             onGetStateSubscribe: function (state){
               window.deunaWidgetState = state;
             },
             isValid: function(fn){
                window.isValid = fn;
             },
             onSubmit: function(fn){
                window.submit = fn;
             },
             getFraudId: function(){
                if(typeof window.getFraudId === 'function'){
                    return window.getFraudId();
                }
                return "";
             }
         };
            ${javascriptToInject ?: ""}
        """.trimIndent()


            if (!deunaFraudId.isNullOrEmpty()) {
                js += """
                window.getFraudId = function() {
                    return '$deunaFraudId';
                };
                """.trimIndent()
            }

            if (widgetConfiguration?.autoResizeConfig != null) {
                js += """
                ;if (window.xprops) {
                    window.xprops.onContentResize = function(dimensions) {
                        if (typeof deunaAutoResize !== 'undefined' && dimensions && dimensions.height) {
                            deunaAutoResize.updateHeight(dimensions.height.toString());
                        }
                    };
                }
                ;(function() {
                    function hasInternalScroll(el) {
                        while (el && el !== document.documentElement) {
                            var style = window.getComputedStyle(el);
                            var overflow = style.overflow + ' ' + style.overflowY + ' ' + style.overflowX;
                            if (/auto|scroll/.test(overflow) && (el.scrollHeight > el.clientHeight || el.scrollWidth > el.clientWidth)) {
                                return true;
                            }
                            el = el.parentElement;
                        }
                        return false;
                    }
                    document.addEventListener('touchstart', function(e) {
                        if (typeof deunaAutoResize === 'undefined') return;
                        if (hasInternalScroll(e.target)) {
                            deunaAutoResize.disallowParentScroll();
                        } else {
                            deunaAutoResize.allowParentScroll();
                        }
                    }, {passive: true, capture: true});
                    document.addEventListener('touchend', function() {
                        if (typeof deunaAutoResize !== 'undefined') deunaAutoResize.allowParentScroll();
                    }, {passive: true, capture: true});
                    document.addEventListener('touchcancel', function() {
                        if (typeof deunaAutoResize !== 'undefined') deunaAutoResize.allowParentScroll();
                    }, {passive: true, capture: true});
                })();
                """.trimIndent()
            }

            return js
        }


        widgetConfiguration?.let { darkBackgroundColor = it.darkBackgroundColor }

        val settingsCustomizer = widgetConfiguration?.sdkInstance?.getWebViewSettingsCustomizer()

        super.loadUrl(
            url = url,
            jsToInjectCallback = { jsToInjectCallback() },
            settingsCustomizer = settingsCustomizer,
        )

        listener = object : Listener {
            override fun onWebViewLoaded() {
                isWebViewLoaded = true
            }

            override fun onWebViewError() {
                bridge?.let {
                    runOnUiThread {
                        when (it) {
                            is PaymentWidgetBridge -> it.callbacks.onError?.invoke(
                                PaymentWidgetErrors.initializationFailed
                            )

                            is CheckoutBridge -> it.callbacks.onError?.invoke(PaymentWidgetErrors.initializationFailed)
                            is ElementsBridge -> it.callbacks.onError?.invoke(ElementsErrors.initializationFailed)
                            else -> {}
                        }
                    }
                }
            }

            override fun onOpenExternalUrl(url: String, userInitiated: Boolean) {
                DeunaLogs.info("Opening external url: $url, userInitiated: $userInitiated")
                runOnUiThread {
                    if (!userInitiated) {
                        if (openedAutomaticExternalUrls.contains(url)) {
                            return@runOnUiThread
                        }
                        openedAutomaticExternalUrls.add(url)
                    }

                    ExternalUrlHelper.openUrl(
                        context = this@DeunaWidget.context,
                        url = url,
                        browser = getExternalUrlBrowser(url),
                        onExternalUrlClosed = {
                            closeEnabled = true
                        }
                    )
                }
            }

            override fun onDownloadFile(url: String) {
                downloadFile(url)
            }

        }
        setupKeyboardListener()
    }

    // Check internet connection and initialize other components
    private fun initialize() {
        if (!NetworkUtils(context).hasInternet) {
            bridge?.let {
                runOnUiThread {
                    when (it) {
                        is PaymentWidgetBridge -> it.callbacks.onError?.invoke(PaymentWidgetErrors.noInternetConnection)
                        is CheckoutBridge -> it.callbacks.onError?.invoke(PaymentWidgetErrors.noInternetConnection)
                        is ElementsBridge -> it.callbacks.onError?.invoke(ElementsErrors.noInternetConnection)
                        else -> {}
                    }
                }
            }
            return
        }
    }


    /**
     * Configures whether the widget close action is enabled or disabled,
     * Useful for automatic redirects like 3Ds
     */
    fun updateCloseEnabled(enabled: Boolean) {
        closeEnabled = enabled
    }

    /// Closes the sub web view
    fun closeSubWebView() {
        ExternalUrlHelper.close()
    }

    override fun destroy() {
        autoResizeBridge?.let {
            runCatching { webView.removeJavascriptInterface(it.bridgeName) }
            autoResizeBridge = null
        }
        closeSubWebView()
        super.destroy()
    }

    fun waitUntilExternalUrlIsClosed(callback: () -> Unit) {
        ExternalUrlHelper.waitUntilChromeTabIsClosed(callback)
    }

    private var keyboardListener: android.view.ViewTreeObserver.OnGlobalLayoutListener? = null

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        com.deuna.testing.internal.WidgetFinder.register(this)
        setupKeyboardListener()
    }

    override fun onDetachedFromWindow() {
        removeKeyboardListener()
        com.deuna.testing.internal.WidgetFinder.unregister(this)
        super.onDetachedFromWindow()
    }

    private fun setupKeyboardListener() {
        if (keyboardListener != null) return
        if (widgetConfiguration?.autoResizeConfig == null) return
        val activity = context.findComponentActivity() ?: context.findFragmentActivity()
        val rootView = activity?.window?.decorView ?: return
        val rect = android.graphics.Rect()
        keyboardListener = android.view.ViewTreeObserver.OnGlobalLayoutListener {
            rootView.getWindowVisibleDisplayFrame(rect)
            val keyboardHeight = rootView.height - rect.bottom
            if (keyboardHeight > 150) {
                onKeyboardHeightChanged(keyboardHeight)
            }
        }.also {
            rootView.viewTreeObserver.addOnGlobalLayoutListener(it)
        }
    }

    private fun removeKeyboardListener() {
        val listener = keyboardListener ?: return
        val activity = context.findComponentActivity() ?: context.findFragmentActivity()
        val rootView = activity?.window?.decorView ?: return
        rootView.viewTreeObserver.removeOnGlobalLayoutListener(listener)
        keyboardListener = null
    }

}
