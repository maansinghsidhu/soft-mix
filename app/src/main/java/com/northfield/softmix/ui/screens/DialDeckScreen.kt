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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.softmix.R
import com.northfield.softmix.domain.DeliveryMethod
import com.northfield.softmix.domain.DownstreamRatio
import com.northfield.softmix.domain.ProportionerInput
import com.northfield.softmix.domain.ProportionerResult
import com.northfield.softmix.domain.QuoteFormatter
import com.northfield.softmix.domain.SafetyStatus
import com.northfield.softmix.domain.SurfaceType
import com.northfield.softmix.ui.components.ProportionerDialCanvas
import com.northfield.softmix.ui.components.deliveryMethodLabel
import com.northfield.softmix.ui.components.surfaceLabel
import com.northfield.softmix.ui.theme.MonoMetricStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DialDeckScreen(
    input: ProportionerInput,
    result: ProportionerResult,
    onSelectSurface: (SurfaceType) -> Unit,
    onSelectDeliveryMethod: (DeliveryMethod) -> Unit,
    onUpdateSourceSh: (Double) -> Unit,
    onUpdateShDial: (Double) -> Unit,
    onUpdateWaterDial: (Double) -> Unit,
    onUpdateTargetSh: (Double) -> Unit,
    onUpdateBatchTank: (Double) -> Unit,
    onUpdateSurfactant: (Double) -> Unit,
    onSelectDownstreamRatio: (DownstreamRatio) -> Unit,
    onSnapRecommendedDial: () -> Unit,
    onOpenSavePreset: () -> Unit,
    onSendToBid: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Horizontal surface presets
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SurfaceType.entries.forEach { surface ->
                FilterChip(
                    selected = input.surface == surface,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectSurface(surface)
                    },
                    label = {
                        Text(
                            text = surfaceLabel(surface),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("chip_surface_${surface.name.lowercase()}"),
                )
            }
        }

        // Delivery Mode Switcher
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            DeliveryMethod.entries.forEachIndexed { index, method ->
                SegmentedButton(
                    selected = input.deliveryMethod == method,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectDeliveryMethod(method)
                    },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = DeliveryMethod.entries.size,
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("mode_${method.name.lowercase()}"),
                ) {
                    Text(
                        text = deliveryMethodLabel(method),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // Main Instrument Dial Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ProportionerDialCanvas(
                    surface = input.surface,
                    deliveryMethod = input.deliveryMethod,
                    shDialPosition = input.shDialPosition,
                    waterDialPosition = input.waterDialPosition,
                    surfactantOzPerGal = input.surfactantOzPerGal,
                    outputShPercent = result.outputShPercent,
                    safetyStatus = result.safetyStatus,
                    onDialValueChanged = { newValue ->
                        if (input.deliveryMethod == DeliveryMethod.PROPORTIONER_VALVE) {
                            onUpdateShDial(newValue)
                        } else {
                            onUpdateTargetSh(newValue)
                        }
                    },
                )

                SafetyStatusBanner(
                    surface = input.surface,
                    result = result,
                    onSnapRecommendedDial = onSnapRecommendedDial,
                )

                // Source SH strength selector
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.label_source_sh),
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.align(Alignment.CenterVertically),
                    )
                    listOf(10.0, 12.5).forEach { src ->
                        FilterChip(
                            selected = kotlin.math.abs(input.sourceShPercent - src) < 0.1,
                            onClick = { onUpdateSourceSh(src) },
                            label = {
                                Text(
                                    text = "${QuoteFormatter.formatNum(src)}%",
                                    style = MonoMetricStyle,
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("chip_source_sh_${src.toInt()}"),
                        )
                    }
                }

                // Mode-specific tactile steppers
                when (input.deliveryMethod) {
                    DeliveryMethod.PROPORTIONER_VALVE -> {
                        ValveStepperRow(
                            label = stringResource(R.string.label_sh_valve),
                            valueText = QuoteFormatter.formatNum(input.shDialPosition),
                            minusTag = "btn_sh_dial_minus",
                            plusTag = "btn_sh_dial_plus",
                            valueTag = "txt_sh_dial_value",
                            onMinus = { onUpdateShDial(input.shDialPosition - 0.25) },
                            onPlus = { onUpdateShDial(input.shDialPosition + 0.25) },
                        )
                        ValveStepperRow(
                            label = stringResource(R.string.label_water_valve),
                            valueText = QuoteFormatter.formatNum(input.waterDialPosition),
                            minusTag = "btn_water_dial_minus",
                            plusTag = "btn_water_dial_plus",
                            valueTag = "txt_water_dial_value",
                            onMinus = { onUpdateWaterDial(input.waterDialPosition - 0.5) },
                            onPlus = { onUpdateWaterDial(input.waterDialPosition + 0.5) },
                        )
                    }

                    DeliveryMethod.BATCH_TANK -> {
                        ValveStepperRow(
                            label = stringResource(R.string.label_target_sh),
                            valueText = "${QuoteFormatter.formatNum(input.targetShPercent)}%",
                            minusTag = "btn_target_sh_minus",
                            plusTag = "btn_target_sh_plus",
                            valueTag = "txt_target_sh_value",
                            onMinus = { onUpdateTargetSh(input.targetShPercent - 0.25) },
                            onPlus = { onUpdateTargetSh(input.targetShPercent + 0.25) },
                        )
                        ValveStepperRow(
                            label = stringResource(R.string.label_tank_gal),
                            valueText = "${input.batchTankGallons.toInt()} gal",
                            minusTag = "btn_tank_minus",
                            plusTag = "btn_tank_plus",
                            valueTag = "txt_tank_value",
                            onMinus = { onUpdateBatchTank(input.batchTankGallons - 10.0) },
                            onPlus = { onUpdateBatchTank(input.batchTankGallons + 10.0) },
                        )
                    }

                    DeliveryMethod.DOWNSTREAM_INJECTOR -> {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.label_injector_ratio),
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.align(Alignment.CenterVertically),
                            )
                            DownstreamRatio.entries.forEach { ratio ->
                                FilterChip(
                                    selected = input.downstreamRatio == ratio,
                                    onClick = { onSelectDownstreamRatio(ratio) },
                                    label = { Text(ratio.label, style = MonoMetricStyle) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("chip_ratio_${ratio.waterParts.toInt()}"),
                                )
                            }
                        }
                        ValveStepperRow(
                            label = stringResource(R.string.label_target_sh),
                            valueText = "${QuoteFormatter.formatNum(input.targetShPercent)}%",
                            minusTag = "btn_target_sh_minus",
                            plusTag = "btn_target_sh_plus",
                            valueTag = "txt_target_sh_value",
                            onMinus = { onUpdateTargetSh(input.targetShPercent - 0.25) },
                            onPlus = { onUpdateTargetSh(input.targetShPercent + 0.25) },
                        )
                    }
                }

                ValveStepperRow(
                    label = stringResource(R.string.label_surfactant_oz),
                    valueText = "${QuoteFormatter.formatNum(input.surfactantOzPerGal)} oz",
                    minusTag = "btn_surf_minus",
                    plusTag = "btn_surf_plus",
                    valueTag = "txt_surf_value",
                    onMinus = { onUpdateSurfactant(input.surfactantOzPerGal - 0.25) },
                    onPlus = { onUpdateSurfactant(input.surfactantOzPerGal + 0.25) },
                )
            }
        }

        // Live Tank / Bucket Output Telemetry Grid
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    TelemetryTile(
                        label = stringResource(R.string.readout_sh_gallons),
                        value = "${QuoteFormatter.formatNum(result.shGallons)} gal",
                        tag = "txt_sh_gallons",
                        modifier = Modifier.weight(1f),
                    )
                    TelemetryTile(
                        label = stringResource(R.string.readout_water_gallons),
                        value = "${QuoteFormatter.formatNum(result.waterGallons)} gal",
                        tag = "txt_water_gallons",
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    TelemetryTile(
                        label = stringResource(R.string.readout_surf_ounces),
                        value = "${QuoteFormatter.formatNum(result.surfactantOunces)} oz",
                        tag = "txt_surf_ounces",
                        modifier = Modifier.weight(1f),
                    )
                    TelemetryTile(
                        label = stringResource(R.string.readout_chem_cost),
                        value = QuoteFormatter.formatUsd(result.chemicalCostUsd),
                        tag = "txt_chem_cost",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Primary & Secondary CTAs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = onOpenSavePreset,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp)
                    .testTag("btn_save_rig_preset"),
            ) {
                Icon(Icons.Filled.BookmarkAdd, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.btn_save_rig_preset),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Button(
                onClick = onSendToBid,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp)
                    .testTag("btn_send_to_bid"),
            ) {
                Icon(Icons.Filled.Calculate, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.btn_send_to_bid),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun SafetyStatusBanner(
    surface: SurfaceType,
    result: ProportionerResult,
    onSnapRecommendedDial: () -> Unit,
) {
    val isWarning = result.safetyStatus == SafetyStatus.CAUTION_HIGH ||
        result.safetyStatus == SafetyStatus.EXCEEDS_DOWNSTREAM_CAP
    val containerColor = if (isWarning) {
        MaterialTheme.colorScheme.errorContainer
    } else if (result.safetyStatus == SafetyStatus.SAFE_OPTIMAL) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }
    val contentColor = if (isWarning) {
        MaterialTheme.colorScheme.onErrorContainer
    } else if (result.safetyStatus == SafetyStatus.SAFE_OPTIMAL) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }

    val message = when (result.safetyStatus) {
        SafetyStatus.SAFE_OPTIMAL -> stringResource(R.string.safety_optimal, surfaceLabel(surface))
        SafetyStatus.UNDER_STRENGTH -> stringResource(R.string.safety_under)
        SafetyStatus.CAUTION_HIGH -> stringResource(R.string.safety_high)
        SafetyStatus.EXCEEDS_DOWNSTREAM_CAP -> stringResource(
            R.string.safety_downstream_cap,
            QuoteFormatter.formatNum(result.maxDownstreamShPercent),
        )
    }

    Surface(
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("banner_safety_status"),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = if (isWarning) Icons.Filled.Warning else Icons.Filled.CheckCircle,
                    contentDescription = null,
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                )
            }
            if (result.safetyStatus != SafetyStatus.SAFE_OPTIMAL) {
                TextButton(
                    onClick = onSnapRecommendedDial,
                    modifier = Modifier.testTag("btn_snap_safe_dial"),
                ) {
                    Icon(Icons.Filled.Tune, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_apply_recommended_dial))
                }
            }
        }
    }
}

@Composable
private fun ValveStepperRow(
    label: String,
    valueText: String,
    minusTag: String,
    plusTag: String,
    valueTag: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = valueText,
                style = MonoMetricStyle,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag(valueTag),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalIconButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onMinus()
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .width(52.dp)
                    .testTag(minusTag),
            ) {
                Icon(Icons.Filled.Remove, contentDescription = "$label -")
            }
            FilledTonalIconButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onPlus()
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .width(52.dp)
                    .testTag(plusTag),
            ) {
                Icon(Icons.Filled.Add, contentDescription = "$label +")
            }
        }
    }
}

@Composable
private fun TelemetryTile(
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
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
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
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag(tag),
            )
        }
    }
}
