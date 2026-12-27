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

@Composable
fun BidCardStackScreen(
    input: AreaBidInput,
    result: AreaBidResult,
    savedQuotes: List<WashQuoteEntity>,
    isPro: Boolean,
    onUpdateInput: ((AreaBidInput) -> AreaBidInput) -> Unit,
    onSaveQuote: () -> Unit,
    onShareSms: (String, String) -> Unit,
    onExportCsv: () -> Unit,
    onExportPdf: (String) -> Unit,
    onRequestDeleteQuote: (PendingDeleteTarget) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeSurfaceName = surfaceLabel(input.surface)
    val activeTierName = tierLabel(input.selectedTier)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        DimensionsInputCard(input = input, onUpdateInput = onUpdateInput)
        BidTelemetryCard(result = result)
        PackageStackCard(
            selectedTier = input.selectedTier,
            result = result,
            isPro = isPro,
            onSelectTier = { tier -> onUpdateInput { it.copy(selectedTier = tier) } },
            onSaveQuote = onSaveQuote,
            onShareSms = { onShareSms(activeSurfaceName, activeTierName) },
            onExportCsv = onExportCsv,
            onExportPdf = { onExportPdf(activeSurfaceName) },
        )
        SavedQuotesSection(
            savedQuotes = savedQuotes,
            onRequestDeleteQuote = onRequestDeleteQuote,
        )
        Spacer(Modifier.height(16.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DimensionsInputCard(
    input: AreaBidInput,
    onUpdateInput: ((AreaBidInput) -> AreaBidInput) -> Unit,
) {
    var lengthText by remember(input.lengthFt) { mutableStateOf(trimDecimal(input.lengthFt)) }
    var widthText by remember(input.widthFt) { mutableStateOf(trimDecimal(input.widthFt)) }
    var directSqFtText by remember(input.directSqFt) { mutableStateOf(trimDecimal(input.directSqFt)) }
    var linearText by remember(input.linearFt) { mutableStateOf(trimDecimal(input.linearFt)) }
    var rateText by remember(input.ratePerSqFt) { mutableStateOf(QuoteFormatter.formatNum(input.ratePerSqFt)) }
    var minText by remember(input.minimumChargeUsd) { mutableStateOf(trimDecimal(input.minimumChargeUsd)) }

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
            Text(stringResource(R.string.bid_card_dimensions), style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = input.clientLabel,
                onValueChange = { label -> onUpdateInput { it.copy(clientLabel = label.take(80)) } },
                label = { Text(stringResource(R.string.label_client_name)) },
                placeholder = { Text(stringResource(R.string.hint_client_name)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_client_label"),
            )
            BidSurfaceSelector(
                selected = input.surface,
                onSelect = { surface ->
                    onUpdateInput {
                        it.copy(
                            surface = surface,
                            targetShPercent = surface.recommendedShPercent,
                            surfactantOzPerGal = surface.defaultSurfactantOzPerGal,
                            ratePerSqFt = surface.defaultRatePerSqFt,
                        )
                    }
                },
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(stringResource(R.string.toggle_direct_sqft), style = MaterialTheme.typography.bodyMedium)
                Switch(
                    checked = input.useDirectSqFt,
                    onCheckedChange = { useDirect -> onUpdateInput { it.copy(useDirectSqFt = useDirect) } },
                    modifier = Modifier.testTag("switch_direct_sqft"),
                )
            }
            if (input.useDirectSqFt) {
                DecimalField(
                    value = directSqFtText,
                    label = stringResource(R.string.label_direct_sqft),
                    tag = "input_direct_sqft",
                    onValueChange = { raw ->
                        directSqFtText = raw
                        raw.toDoubleOrNull()?.let { v ->
                            onUpdateInput { it.copy(directSqFt = v.coerceAtLeast(0.0)) }
                        }
                    },
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    DecimalField(
                        value = lengthText,
                        label = stringResource(R.string.label_length_ft),
                        tag = "input_length_ft",
                        modifier = Modifier.weight(1f),
                        onValueChange = { raw ->
                            lengthText = raw
                            raw.toDoubleOrNull()?.let { v ->
                                onUpdateInput { it.copy(lengthFt = v.coerceAtLeast(0.0)) }
                            }
                        },
                    )
                    DecimalField(
                        value = widthText,
                        label = stringResource(R.string.label_width_ft),
                        tag = "input_width_ft",
                        modifier = Modifier.weight(1f),
                        onValueChange = { raw ->
                            widthText = raw
                            raw.toDoubleOrNull()?.let { v ->
                                onUpdateInput { it.copy(widthFt = v.coerceAtLeast(0.0)) }
                            }
                        },
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                DecimalField(
                    value = linearText,
                    label = stringResource(R.string.label_linear_ft),
                    tag = "input_linear_ft",
                    modifier = Modifier.weight(1f),
                    onValueChange = { raw ->
                        linearText = raw
                        raw.toDoubleOrNull()?.let { v ->
                            onUpdateInput { it.copy(linearFt = v.coerceAtLeast(0.0)) }
                        }
                    },
                )
                DecimalField(
                    value = rateText,
                    label = stringResource(R.string.label_rate_sqft),
                    tag = "input_rate_sqft",
                    modifier = Modifier.weight(1f),
                    onValueChange = { raw ->
                        rateText = raw
                        raw.toDoubleOrNull()?.let { v ->
                            onUpdateInput { it.copy(ratePerSqFt = v.coerceAtLeast(0.0)) }
                        }
                    },
                )
            }
            DecimalField(
                value = minText,
                label = stringResource(R.string.label_min_charge),
                tag = "input_min_charge",
                onValueChange = { raw ->
                    minText = raw
                    raw.toDoubleOrNull()?.let { v ->
                        onUpdateInput { it.copy(minimumChargeUsd = v.coerceAtLeast(0.0)) }
                    }
                },
            )
            Text(stringResource(R.string.label_pitch_multiplier), style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PitchMultiplier.entries.forEach { pitch ->
                    FilterChip(
                        selected = input.pitchMultiplier == pitch,
                        onClick = { onUpdateInput { it.copy(pitchMultiplier = pitch) } },
                        label = { Text(pitch.label, style = MonoMetricStyle) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("chip_pitch_${pitch.name.lowercase()}"),
                    )
                }
            }
        }
    }
}

@Composable
private fun BidSurfaceSelector(
    selected: SurfaceType,
    onSelect: (SurfaceType) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SurfaceType.entries.forEach { surface ->
            FilterChip(
                selected = selected == surface,
                onClick = { onSelect(surface) },
                label = { Text(surfaceLabel(surface), maxLines = 1) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("bid_surface_${surface.name.lowercase()}"),
            )
        }
    }
}

@Composable
private fun DecimalField(
    value: String,
    label: String,
    tag: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = modifier.testTag(tag),
    )
}

@Composable
private fun BidTelemetryCard(result: AreaBidResult) {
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
}

@Composable
private fun PackageStackCard(
    selectedTier: BidPackageTier,
    result: AreaBidResult,
    isPro: Boolean,
    onSelectTier: (BidPackageTier) -> Unit,
    onSaveQuote: () -> Unit,
    onShareSms: () -> Unit,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
) {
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
            Text(stringResource(R.string.bid_card_packages), style = MaterialTheme.typography.titleLarge)
            PackageTierRow(
                title = stringResource(R.string.tier_good),
                price = QuoteFormatter.formatUsd(result.goodPriceUsd),
                selected = selectedTier == BidPackageTier.GOOD,
                tag = "card_tier_good",
                onClick = { onSelectTier(BidPackageTier.GOOD) },
            )
            PackageTierRow(
                title = stringResource(R.string.tier_better),
                price = QuoteFormatter.formatUsd(result.betterPriceUsd),
                selected = selectedTier == BidPackageTier.BETTER,
                tag = "card_tier_better",
                onClick = { onSelectTier(BidPackageTier.BETTER) },
            )
            PackageTierRow(
                title = stringResource(R.string.tier_best),
                price = QuoteFormatter.formatUsd(result.bestPriceUsd),
                selected = selectedTier == BidPackageTier.BEST,
                tag = "card_tier_best",
                onClick = { onSelectTier(BidPackageTier.BEST) },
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
                    Text(stringResource(R.string.btn_save_quote), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onShareSms,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .testTag("btn_share_sms"),
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_share_sms), maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                    Text(stringResource(R.string.btn_export_csv), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onExportPdf,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_export_pdf"),
                ) {
                    Icon(if (isPro) Icons.Filled.PictureAsPdf else Icons.Filled.Lock, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_export_pdf), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun SavedQuotesSection(
    savedQuotes: List<WashQuoteEntity>,
    onRequestDeleteQuote: (PendingDeleteTarget) -> Unit,
) {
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
        return
    }
    savedQuotes.forEach { quote ->
        val subtitle = "${QuoteFormatter.formatNum(quote.effectiveSqFt)} sq ft · " +
            "${QuoteFormatter.formatNum(quote.targetShPercent)}% SH · ${quote.selectedTierName}"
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
                        text = subtitle,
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
                        onRequestDeleteQuote(PendingDeleteTarget(quote.id, quote.clientLabel, true))
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_delete_quote_${quote.id}"),
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.action_delete))
                }
            }
        }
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
            Text(text = price, style = MonoMetricStyle)
        }
    }
}

private fun trimDecimal(value: Double): String {
    return if (value % 1.0 == 0.0) value.toInt().toString() else QuoteFormatter.formatNum(value)
}
