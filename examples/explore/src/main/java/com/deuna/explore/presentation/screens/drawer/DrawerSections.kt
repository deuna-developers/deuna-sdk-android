package com.deuna.explore.presentation.screens.drawer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deuna.explore.domain.ExplorePresentationMode
import com.deuna.explore.domain.ExploreThemeMode
import com.deuna.explore.domain.ExploreWidget
import com.deuna.explore.domain.generateDefaultCallbackUrls
import com.deuna.explore.presentation.ExploreTestTags

// ─── Keys ────────────────────────────────────────────────────────────────────

@Composable
fun KeysSection(
    publicKey: String,
    privateKey: String,
    keyErrorMessage: String?,
    onPublicKeyChange: (String) -> Unit,
    onPrivateKeyChange: (String) -> Unit,
) {
    DrawerCardSection(title = "Keys") {
        FieldTitle("PUBLIC KEY")
        ClearableTextField(
            value = publicKey,
            onValueChange = onPublicKeyChange,
            placeholder = "pub_test••••••••••••",
            modifier = Modifier.testTag(ExploreTestTags.PUBLIC_KEY_FIELD),
        )
        FieldTitle("PRIVATE KEY")
        ClearableTextField(
            value = privateKey,
            onValueChange = onPrivateKeyChange,
            placeholder = "pk_test••••••••••••",
            modifier = Modifier.testTag(ExploreTestTags.PRIVATE_KEY_FIELD),
        )
        if (!keyErrorMessage.isNullOrEmpty()) {
            Text(
                text = keyErrorMessage,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Red.copy(alpha = 0.9f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            )
        }
    }
}

// ─── Tokens ───────────────────────────────────────────────────────────────────

@Composable
fun TokensSection(
    orderToken: String,
    userToken: String,
    onOrderTokenChange: (String) -> Unit,
    onUserTokenChange: (String) -> Unit,
) {
    DrawerCardSection(title = "Tokens") {
        FieldTitle("ORDER TOKEN (OPTIONAL)")
        ClearableTextField(
            value = orderToken,
            onValueChange = onOrderTokenChange,
            placeholder = "order token",
        )
        FieldTitle("USER TOKEN (OPTIONAL)")
        ClearableTextField(
            value = userToken,
            onValueChange = onUserTokenChange,
            placeholder = "user token",
            singleLine = false,
            minLines = 3,
            maxLines = 6,
        )
    }
}

// ─── Widget Type ──────────────────────────────────────────────────────────────

@Composable
fun WidgetTypeSection(
    selected: ExploreWidget,
    onSelect: (ExploreWidget) -> Unit,
) {
    fun widgetTag(widget: ExploreWidget): String = when (widget) {
        ExploreWidget.PAYMENT_WIDGET -> ExploreTestTags.WIDGET_PAYMENT_OPTION
        ExploreWidget.VAULT_WIDGET -> ExploreTestTags.WIDGET_VAULT_OPTION
        ExploreWidget.VOUCHER_WIDGET -> ExploreTestTags.WIDGET_VOUCHER_OPTION
        else -> "explore.widget.${widget.name.lowercase()}"
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle("Widget Type")
        DrawerCard {
            ExploreWidget.entries.forEachIndexed { index, widget ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(widgetTag(widget))
                        .clickable { onSelect(widget) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    RadioButton(
                        selected = widget == selected,
                        onClick = { onSelect(widget) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = ExploreColors.brandBlue,
                            unselectedColor = ExploreColors.labelGray,
                        ),
                    )
                    Text(
                        text = widget.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Black.copy(alpha = 0.82f),
                    )
                }
                if (index < ExploreWidget.entries.size - 1) {
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp))
                }
            }
        }
    }
}

// ─── Options ─────────────────────────────────────────────────────────────────

@Composable
fun OptionsSection(
    hidePayButton: Boolean,
    enableSplitPayment: Boolean,
    presentationMode: ExplorePresentationMode,
    themeMode: ExploreThemeMode,
    darkBackgroundColor: String,
    onHidePayButtonChange: (Boolean) -> Unit,
    onEnableSplitPaymentChange: (Boolean) -> Unit,
    onPresentationModeChange: (ExplorePresentationMode) -> Unit,
    onThemeModeChange: (ExploreThemeMode) -> Unit,
    onDarkBackgroundColorChange: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle("Options")
        DrawerCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Hide Widget Pay Button",
                    modifier = Modifier.weight(1f),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black.copy(alpha = 0.82f),
                )
                Switch(
                    checked = hidePayButton,
                    onCheckedChange = onHidePayButtonChange,
                    modifier = Modifier.testTag(ExploreTestTags.HIDE_PAY_BUTTON_SWITCH),
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ExploreColors.brandBlue),
                )
            }
            HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Enable Split Payment",
                    modifier = Modifier.weight(1f),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black.copy(alpha = 0.82f),
                )
                Switch(
                    checked = enableSplitPayment,
                    onCheckedChange = onEnableSplitPaymentChange,
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ExploreColors.brandBlue),
                )
            }
            HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp))
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Presentation Mode",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black.copy(alpha = 0.82f),
                )
                SegmentedPillSelector(
                    items = ExplorePresentationMode.entries,
                    selected = presentationMode,
                    labelOf = { it.title },
                    itemTagOf = {
                        when (it) {
                            ExplorePresentationMode.EMBEDDED -> ExploreTestTags.PRESENTATION_EMBEDDED_OPTION
                            ExplorePresentationMode.MODAL -> ExploreTestTags.PRESENTATION_MODAL_OPTION
                            ExplorePresentationMode.AUTO_RESIZE -> ExploreTestTags.PRESENTATION_AUTO_RESIZE_OPTION
                        }
                    },
                    onSelect = onPresentationModeChange,
                )
            }
            HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp))
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Theme Mode",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black.copy(alpha = 0.82f),
                )
                SegmentedPillSelector(
                    items = ExploreThemeMode.entries,
                    selected = themeMode,
                    labelOf = { it.title },
                    itemTagOf = {
                        when (it) {
                            ExploreThemeMode.LIGHT -> ExploreTestTags.THEME_LIGHT_OPTION
                            ExploreThemeMode.DARK -> ExploreTestTags.THEME_DARK_OPTION
                            ExploreThemeMode.SYSTEM -> ExploreTestTags.THEME_SYSTEM_OPTION
                        }
                    },
                    onSelect = onThemeModeChange,
                )
                if (themeMode.supportsDarkBackground) {
                    FieldTitle("DARK BACKGROUND COLOR (#RRGGBB, OPTIONAL)")
                    ClearableTextField(
                        value = darkBackgroundColor,
                        onValueChange = onDarkBackgroundColorChange,
                        placeholder = "#302E33",
                        modifier = Modifier.testTag(ExploreTestTags.THEME_DARK_BACKGROUND_COLOR_FIELD),
                    )
                }
            }
        }
    }
}

// ─── User Info ────────────────────────────────────────────────────────────────

@Composable
fun UserInfoSection(
    firstName: String,
    lastName: String,
    email: String,
    onFirstNameChange: (String) -> Unit,
    onLastNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
) {
    DrawerCardSection(title = "User Info") {
        FieldTitle("FIRST NAME (OPTIONAL)")
        ClearableTextField(
            value = firstName,
            onValueChange = onFirstNameChange,
            placeholder = "John",
        )
        FieldTitle("LAST NAME (OPTIONAL)")
        ClearableTextField(
            value = lastName,
            onValueChange = onLastNameChange,
            placeholder = "Doe",
        )
        FieldTitle("EMAIL")
        ClearableTextField(
            value = email,
            onValueChange = onEmailChange,
            placeholder = "john@example.com",
        )
    }
}

// ─── Domain ───────────────────────────────────────────────────────────────────

@Composable
fun DomainSection(
    domain: String,
    onDomainChange: (String) -> Unit,
) {
    DrawerCardSection(title = "Domain") {
        FieldTitle("DOMAIN (OPTIONAL)")
        ClearableTextField(
            value = domain,
            onValueChange = onDomainChange,
            placeholder = "https://custom.domain.com",
        )
    }
}

// ─── Fraud ────────────────────────────────────────────────────────────────────

@Composable
fun FraudSection(
    fraudProvidersJson: String,
    fraudId: String,
    fraudIdStatusMessage: String?,
    isGeneratingFraudId: Boolean,
    isApplyingConfiguration: Boolean,
    onFraudProvidersJsonChange: (String) -> Unit,
    onFraudIdChange: (String) -> Unit,
    onGenerateFraudId: () -> Unit,
) {
    val clipboard = LocalClipboardManager.current

    DrawerCard {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FieldTitle("FRAUD PROVIDERS JSON")
            ClearableTextField(
                value = fraudProvidersJson,
                onValueChange = onFraudProvidersJsonChange,
                placeholder = "{\n  \"RISKIFIED\": { \"storeDomain\": \"yourstore.com\" }\n}",
                singleLine = false,
                minLines = 4,
                maxLines = 8,
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                FieldTitle("FRAUD ID")
                Spacer(modifier = Modifier.weight(1f))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TextButton(
                        onClick = { clipboard.setText(AnnotatedString(fraudId)) },
                        enabled = fraudId.isNotBlank(),
                    ) {
                        Text(
                            "Copy",
                            color = if (fraudId.isNotBlank()) ExploreColors.brandBlue else Color.Gray,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    TextButton(
                        onClick = onGenerateFraudId,
                        enabled = !isGeneratingFraudId && !isApplyingConfiguration,
                    ) {
                        Text(
                            if (isGeneratingFraudId) "Generando..." else "Generar",
                            color = if (!isGeneratingFraudId) ExploreColors.brandBlue else Color.Gray,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            ClearableTextField(
                value = fraudId,
                onValueChange = onFraudIdChange,
                placeholder = "fraud id",
            )

            if (!fraudIdStatusMessage.isNullOrEmpty()) {
                val isError = fraudIdStatusMessage.contains("failed", ignoreCase = true)
                    || fraudIdStatusMessage.contains("invalid", ignoreCase = true)
                    || fraudIdStatusMessage.contains("error", ignoreCase = true)
                Text(
                    text = fraudIdStatusMessage,
                    color = if (isError) Color.Red else Color(0xFF34C759),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

// ─── Callback URLs (mercadopago_wallet) ────────────────────────────────────────

@Composable
fun CallbackUrlsSection(
    callbackUrlSuccess: String,
    callbackUrlCanceled: String,
    callbackUrlPending: String,
    onCallbackUrlSuccessChange: (String) -> Unit,
    onCallbackUrlCanceledChange: (String) -> Unit,
    onCallbackUrlPendingChange: (String) -> Unit,
) {
    DrawerCardSection(title = "Callback URLs (mercadopago_wallet)") {
        FieldTitle("ON SUCCESS")
        ClearableTextField(
            value = callbackUrlSuccess,
            onValueChange = onCallbackUrlSuccessChange,
            placeholder = "deuna://congrats/success",
        )
        FieldTitle("ON CANCELED")
        ClearableTextField(
            value = callbackUrlCanceled,
            onValueChange = onCallbackUrlCanceledChange,
            placeholder = "deuna://congrats/canceled",
        )
        FieldTitle("ON PENDING")
        ClearableTextField(
            value = callbackUrlPending,
            onValueChange = onCallbackUrlPendingChange,
            placeholder = "deuna://congrats/pending",
        )
        Row {
            TextButton(
                onClick = {
                    val generated = generateDefaultCallbackUrls()
                    onCallbackUrlSuccessChange(generated.success)
                    onCallbackUrlCanceledChange(generated.canceled)
                    onCallbackUrlPendingChange(generated.pending)
                },
            ) {
                Text(
                    "Generar",
                    color = Color(0xFF147AE8),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}
