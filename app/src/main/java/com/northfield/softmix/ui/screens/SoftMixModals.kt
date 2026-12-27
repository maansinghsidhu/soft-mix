package com.northfield.softmix.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.softmix.BuildConfig
import com.northfield.softmix.R
import com.northfield.softmix.data.billing.BillingUiState
import com.northfield.softmix.data.preferences.SoftMixPreferences
import com.northfield.softmix.data.preferences.ThemeMode
import com.northfield.softmix.domain.QuoteFormatter
import com.northfield.softmix.ui.PendingDeleteTarget
import com.northfield.softmix.ui.components.themeModeLabel
import com.northfield.softmix.ui.theme.MonoMetricStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun ProPaywallSheet(
    billing: BillingUiState,
    isPro: Boolean,
    debugPreviewEnabled: Boolean,
    onSelectPlan: (String) -> Unit,
    onRestorePurchases: () -> Unit,
    onToggleDebugPreview: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.WorkspacePremium,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(R.string.paywall_title),
                    style = MaterialTheme.typography.headlineSmall,
                )
            }

            Text(
                text = stringResource(R.string.paywall_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (isPro) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null)
                        Text(
                            text = stringResource(R.string.paywall_active_notice),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            if (billing.hasPendingPurchase) {
                Text(
                    text = stringResource(R.string.paywall_pending_notice),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.tertiary,
                )
            }

            val yearly = billing.plans[BillingUiState.PRODUCT_PRO_YEARLY]
            val monthly = billing.plans[BillingUiState.PRODUCT_PRO_MONTHLY]
            val lifetime = billing.plans[BillingUiState.PRODUCT_PRO_LIFETIME]

            PlanCard(
                title = stringResource(R.string.plan_yearly_title),
                price = "${yearly?.formattedPrice ?: "$24.99"} / yr",
                highlighted = true,
                tag = "btn_plan_yearly",
                onClick = { onSelectPlan(BillingUiState.PRODUCT_PRO_YEARLY) },
            )
            PlanCard(
                title = stringResource(R.string.plan_monthly_title),
                price = "${monthly?.formattedPrice ?: "$3.99"} / mo",
                highlighted = false,
                tag = "btn_plan_monthly",
                onClick = { onSelectPlan(BillingUiState.PRODUCT_PRO_MONTHLY) },
            )
            PlanCard(
                title = stringResource(R.string.plan_lifetime_title),
                price = lifetime?.formattedPrice ?: "$49.99",
                highlighted = false,
                tag = "btn_plan_lifetime",
                onClick = { onSelectPlan(BillingUiState.PRODUCT_PRO_LIFETIME) },
            )

            OutlinedButton(
                onClick = onRestorePurchases,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_restore_purchases"),
            ) {
                Icon(Icons.Filled.Restore, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.btn_restore_purchases))
            }

            if (BuildConfig.DEBUG) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.label_debug_pro_preview),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(
                        checked = debugPreviewEnabled,
                        onCheckedChange = onToggleDebugPreview,
                        modifier = Modifier.testTag("switch_debug_pro_preview"),
                    )
                }
            }

            if (!billing.statusMessage.isNullOrBlank()) {
                Text(
                    text = billing.statusMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun PlanCard(
    title: String,
    price: String,
    highlighted: Boolean,
    tag: String,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (highlighted) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            },
        ),
        border = if (highlighted) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .testTag(tag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = price,
                style = MonoMetricStyle,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsSheet(
    preferences: SoftMixPreferences,
    onUpdateAppearance: (ThemeMode, Boolean) -> Unit,
    onUpdateChemicalPricing: (Double, Double, Double) -> Unit,
    onUpdateCompanyProfile: (String, String) -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onDismiss: () -> Unit,
) {
    var shCostText by remember(preferences.shCostPerGal) {
        mutableStateOf(QuoteFormatter.formatNum(preferences.shCostPerGal))
    }
    var surfCostText by remember(preferences.surfactantCostPerGal) {
        mutableStateOf(QuoteFormatter.formatNum(preferences.surfactantCostPerGal))
    }
    var companyName by remember(preferences.companyName) { mutableStateOf(preferences.companyName) }
    var companyPhone by remember(preferences.companyPhone) { mutableStateOf(preferences.companyPhone) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineSmall,
            )

            Text(
                text = stringResource(R.string.settings_theme),
                style = MaterialTheme.typography.labelLarge,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = preferences.themeMode == mode,
                        onClick = { onUpdateAppearance(mode, preferences.useDynamicColor) },
                        label = { Text(themeModeLabel(mode)) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("chip_theme_${mode.name.lowercase()}"),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.settings_dynamic_color),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = preferences.useDynamicColor,
                    onCheckedChange = { onUpdateAppearance(preferences.themeMode, it) },
                    modifier = Modifier.testTag("switch_dynamic_color"),
                )
            }

            Text(
                text = stringResource(R.string.settings_chem_costs),
                style = MaterialTheme.typography.labelLarge,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = shCostText,
                    onValueChange = { raw ->
                        shCostText = raw
                        raw.toDoubleOrNull()?.let { shCost ->
                            onUpdateChemicalPricing(
                                preferences.sourceShPercent,
                                shCost,
                                preferences.surfactantCostPerGal,
                            )
                        }
                    },
                    label = { Text(stringResource(R.string.label_sh_cost_gal)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_sh_cost_gal"),
                )
                OutlinedTextField(
                    value = surfCostText,
                    onValueChange = { raw ->
                        surfCostText = raw
                        raw.toDoubleOrNull()?.let { surfCost ->
                            onUpdateChemicalPricing(
                                preferences.sourceShPercent,
                                preferences.shCostPerGal,
                                surfCost,
                            )
                        }
                    },
                    label = { Text(stringResource(R.string.label_surf_cost_gal)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_surf_cost_gal"),
                )
            }

            Text(
                text = stringResource(R.string.settings_company_profile),
                style = MaterialTheme.typography.labelLarge,
            )
            OutlinedTextField(
                value = companyName,
                onValueChange = {
                    companyName = it
                    onUpdateCompanyProfile(it, companyPhone)
                },
                label = { Text(stringResource(R.string.label_company_name)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_company_name"),
            )
            OutlinedTextField(
                value = companyPhone,
                onValueChange = {
                    companyPhone = it
                    onUpdateCompanyProfile(companyName, it)
                },
                label = { Text(stringResource(R.string.label_company_phone)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_company_phone"),
            )

            OutlinedButton(
                onClick = onOpenPrivacyPolicy,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_privacy_policy"),
            ) {
                Icon(Icons.Filled.PrivacyTip, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.btn_privacy_policy))
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun SavePresetDialog(
    defaultName: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember(defaultName) { mutableStateOf(defaultName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.dialog_save_preset_title),
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        text = {
            Column(modifier = Modifier.semantics { testTagsAsResourceId = true }) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.label_preset_name)) },
                    placeholder = { Text(stringResource(R.string.hint_preset_name)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_preset_name"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name) },
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("btn_confirm_save_preset"),
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("btn_cancel_save_preset"),
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ConfirmDeleteDialog(
    target: PendingDeleteTarget,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.dialog_confirm_delete_title),
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        text = {
            Text(
                text = stringResource(R.string.dialog_confirm_delete_body, target.label),
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("btn_confirm_delete"),
            ) {
                Text(stringResource(R.string.action_confirm))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("btn_cancel_delete"),
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
