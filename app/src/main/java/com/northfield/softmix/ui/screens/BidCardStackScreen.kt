package com.northfield.softmix.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.softmix.R
import com.northfield.softmix.data.local.WashQuoteEntity
import com.northfield.softmix.domain.AreaBidInput
import com.northfield.softmix.domain.AreaBidResult
import com.northfield.softmix.domain.BidPackageTier
import com.northfield.softmix.domain.PitchMultiplier
import com.northfield.softmix.domain.QuoteFormatter
import com.northfield.softmix.domain.SurfaceType
import com.northfield.softmix.ui.PendingDeleteTarget
import com.northfield.softmix.ui.components.surfaceLabel
import com.northfield.softmix.ui.components.tierLabel
import com.northfield.softmix.ui.theme.MonoMetricStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BidCardStackScreen(
    input: AreaBidInput,
    result: AreaBidResult,
    savedQuotes: List<WashQuoteEntity>,
    isPro: Boolean,
    onUpdateClientLabel: (String) -> Unit,
    onSelectSurface: (SurfaceType) -> Unit,
    onUpdateLength: (Double) -> Unit,
    onUpdateWidth: (Double) -> Unit,
    onUpdateDirectSqFt: (Double) -> Unit,
    onToggleDirectSqFt: (Boolean) -> Unit,
    onUpdateLinearFt: (Double) -> Unit,
    onSelectPitch: (PitchMultiplier) -> Unit,
    onUpdateRatePerSqFt: (Double) -> Unit,
    onUpdateMinCharge: (Double) -> Unit,
    onSelectPackageTier: (BidPackageTier) -> Unit,
    onSaveQuote: () -> Unit,
    onShareSms: (String, String) -> Unit,
    onExportCsv: () -> Unit,
    onExportPdf: (String) -> Unit,
    onRequestDeleteQuote: (PendingDeleteTarget) -> Unit,
    modifier: Modifier = Modifier,
) {
    var lengthText by remember(input.lengthFt) { mutableStateOf(trimDecimal(input.lengthFt)) }
    var widthText by remember(input.widthFt) { mutableStateOf(trimDecimal(input.widthFt)) }
    var directSqFtText by remember(input.directSqFt) { mutableStateOf(trimDecimal(input.directSqFt)) }
    var linearText by remember(input.linearFt) { mutableStateOf(trimDecimal(input.linearFt)) }
    var rateText by remember(input.ratePerSqFt) { mutableStateOf(QuoteFormatter.formatNum(input.ratePerSqFt)) }
    var minChargeText by remember(input.minimumChargeUsd) { mutableStateOf(trimDecimal(input.minimumChargeUsd)) }

    val activeSurfaceName = surfaceLabel(input.surface)
    val activeTierName = tierLabel(input.selectedTier)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Card 1: Surface Dimensions & Pitch
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(R.string.bid_card_dimensions),
                    style = MaterialTheme.typography.titleLarge,
                )

                OutlinedTextField(
                    value = input.clientLabel,
                    onValueChange = onUpdateClientLabel,
                    label = { Text(stringResource(R.string.label_client_name)) },
                    placeholder = { Text(stringResource(R.string.hint_client_name)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_client_label"),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SurfaceType.entries.forEach { surface ->
                        FilterChip(
                            selected = input.surface == surface,
                            onClick = { onSelectSurface(surface) },
                            label = { Text(surfaceLabel(surface), maxLines = 1) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("bid_surface_${surface.name.lowercase()}"),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.toggle_direct_sqft),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Switch(
                        checked = input.useDirectSqFt,
                        onCheckedChange = onToggleDirectSqFt,
                        modifier = Modifier.testTag("switch_direct_sqft"),
                    )
                }

                if (input.useDirectSqFt) {
                    OutlinedTextField(
                        value = directSqFtText,
                        onValueChange = { raw ->
                            directSqFtText = raw
                            raw.toDoubleOrNull()?.let(onUpdateDirectSqFt)
                        },
                        label = { Text(stringResource(R.string.label_direct_sqft)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_direct_sqft"),
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = lengthText,
                            onValueChange = { raw ->
                                lengthText = raw
                                raw.toDoubleOrNull()?.let(onUpdateLength)
                            },
                            label = { Text(stringResource(R.string.label_length_ft)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_length_ft"),
                        )
                        OutlinedTextField(
                            value = widthText,
                            onValueChange = { raw ->
                                widthText = raw
                                raw.toDoubleOrNull()?.let(onUpdateWidth)
                            },
                            label = { Text(stringResource(R.string.label_width_ft)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_width_ft"),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = linearText,
                        onValueChange = { raw ->
                            linearText = raw
                            raw.toDoubleOrNull()?.let(onUpdateLinearFt)
                        },
                        label = { Text(stringResource(R.string.label_linear_ft)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_linear_ft"),
                    )
                    OutlinedTextField(
                        value = rateText,
                        onValueChange = { raw ->
                            rateText = raw
                            raw.toDoubleOrNull()?.let(onUpdateRatePerSqFt)
                        },
                        label = { Text(stringResource(R.string.label_rate_sqft)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_rate_sqft"),
                    )
                }

                OutlinedTextField(
                    value = minChargeText,
                    onValueChange = { raw ->
                        minChargeText = raw
                        raw.toDoubleOrNull()?.let(onUpdateMinCharge)
                    },
                    label = { Text(stringResource(R.string.label_min_charge)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_min_charge"),
                )

                Text(
                    text = stringResource(R.string.label_pitch_multiplier),
                    style = MaterialTheme.typography.labelLarge,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PitchMultiplier.entries.forEach { pitch ->
                        FilterChip(
                            selected = input.pitchMultiplier == pitch,
                            onClick = { onSelectPitch(pitch) },
                            label = { Text(pitch.label, style = MonoMetricStyle) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("chip_pitch_${pitch.name.lowercase()}"),
                        )
                    }
                }
            }
        }

        // Card 2: Chemical & Margin Telemetry
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.bid_card_chemicals),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MetricBox(
                        label = stringResource(R.string.metric_effective_sqft),
                        value = "${QuoteFormatter.formatNum(result.effectiveSqFt)} sq ft",
                        tag = "txt_effective_sqft",
                        modifier = Modifier.weight(1f),
                    )
                    MetricBox(
                        label = stringResource(R.string.metric_mix_gallons),
                        value = "${QuoteFormatter.formatNum(result.mixGallonsNeeded)} gal",
                        tag = "txt_bid_mix_gallons",
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MetricBox(
                        label = stringResource(R.string.readout_chem_cost),
                        value = QuoteFormatter.formatUsd(result.chemicalCostUsd),
                        tag = "txt_bid_chem_cost",
                        modifier = Modifier.weight(1f),
                    )
                    MetricBox(
                        label = stringResource(R.string.metric_gross_margin),
                        value = "${QuoteFormatter.formatNum(result.grossMarginPercent)}%",
                        tag = "txt_bid_gross_margin",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Card 3: Good / Better / Best Package Stack
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(R.string.bid_card_packages),
                    style = MaterialTheme.typography.titleLarge,
                )

                PackageTierRow(
                    title = stringResource(R.string.tier_good),
                    price = QuoteFormatter.formatUsd(result.goodPriceUsd),
                    selected = input.selectedTier == BidPackageTier.GOOD,
                    tag = "card_tier_good",
                    onClick = { onSelectPackageTier(BidPackageTier.GOOD) },
                )
                PackageTierRow(
                    title = stringResource(R.string.tier_better),
                    price = QuoteFormatter.formatUsd(result.betterPriceUsd),
                    selected = input.selectedTier == BidPackageTier.BETTER,
                    tag = "card_tier_better",
                    onClick = { onSelectPackageTier(BidPackageTier.BETTER) },
                )
                PackageTierRow(
                    title = stringResource(R.string.tier_best),
                    price = QuoteFormatter.formatUsd(result.bestPriceUsd),
                    selected = input.selectedTier == BidPackageTier.BEST,
                    tag = "card_tier_best",
                    onClick = { onSelectPackageTier(BidPackageTier.BEST) },
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = onSaveQuote,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .testTag("btn_save_quote"),
                    ) {
                        Icon(Icons.Filled.Bookmark, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.btn_save_quote),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    OutlinedButton(
                        onClick = { onShareSms(activeSurfaceName, activeTierName) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .testTag("btn_share_sms"),
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.btn_share_sms),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onExportCsv,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_export_csv"),
                    ) {
                        Icon(Icons.Filled.Description, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.btn_export_csv),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    OutlinedButton(
                        onClick = { onExportPdf(activeSurfaceName) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_export_pdf"),
                    ) {
                        Icon(
                            imageVector = if (isPro) Icons.Filled.PictureAsPdf else Icons.Filled.Lock,
                            contentDescription = null,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.btn_export_pdf),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // Saved Quotes History
        Text(
            text = stringResource(R.string.section_saved_quotes),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = 4.dp),
        )

        if (savedQuotes.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("empty_quotes_state"),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.empty_quotes_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = stringResource(R.string.empty_quotes_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            savedQuotes.forEach { quote ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("saved_quote_${quote.id}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = quote.clientLabel,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${QuoteFormatter.formatNum(quote.effectiveSqFt)} sq ft · ${QuoteFormatter.formatNum(quote.targetShPercent)}% SH · ${quote.selectedTierName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = QuoteFormatter.formatUsd(quote.selectedPriceUsd),
                            style = MonoMetricStyle,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        IconButton(
                            onClick = {
                                onRequestDeleteQuote(
                                    PendingDeleteTarget(
                                        id = quote.id,
                                        label = quote.clientLabel,
                                        isQuote = true,
                                    ),
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_delete_quote_${quote.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = stringResource(R.string.action_delete),
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    tag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = MonoMetricStyle,
                modifier = Modifier.testTag(tag),
            )
        }
    }
}

@Composable
private fun PackageTierRow(
    title: String,
    price: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        contentColor = if (selected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .testTag(tag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = price,
                style = MonoMetricStyle,
            )
        }
    }
}

private fun trimDecimal(value: Double): String {
    return if (value % 1.0 == 0.0) {
        value.toInt().toString()
    } else {
        QuoteFormatter.formatNum(value)
    }
}
