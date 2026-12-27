package com.northfield.softmix.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.softmix.R
import com.northfield.softmix.domain.DeliveryMethod
import com.northfield.softmix.domain.QuoteFormatter
import com.northfield.softmix.domain.SafetyStatus
import com.northfield.softmix.domain.SurfaceType
import com.northfield.softmix.ui.theme.DialHydroBlue
import com.northfield.softmix.ui.theme.MonoMetricStyle
import com.northfield.softmix.ui.theme.SafetyLimeBright
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun ProportionerDialCanvas(
    surface: SurfaceType,
    deliveryMethod: DeliveryMethod,
    shDialPosition: Double,
    waterDialPosition: Double,
    surfactantOzPerGal: Double,
    outputShPercent: Double,
    safetyStatus: SafetyStatus,
    onDialValueChanged: (Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    var lastDetentStep by remember { mutableIntStateOf(-1) }

    val maxGaugeSh = 6.5f
    val normalizedOutput = (outputShPercent.toFloat() / maxGaugeSh).coerceIn(0f, 1f)
    val animatedSweep by animateFloatAsState(
        targetValue = normalizedOutput * 240f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 360f),
        label = "sh_arc_sweep",
    )

    val surfSweep by animateFloatAsState(
        targetValue = ((surfactantOzPerGal.toFloat() / 3.0f).coerceIn(0f, 1f)) * 200f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 360f),
        label = "surf_arc_sweep",
    )

    val safeStartSweep = ((surface.minSafeShPercent.toFloat() / maxGaugeSh).coerceIn(0f, 1f)) * 240f
    val safeEndSweep = ((surface.maxSafeShPercent.toFloat() / maxGaugeSh).coerceIn(0f, 1f)) * 240f
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val tickColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
    val needleColor = when (safetyStatus) {
        SafetyStatus.CAUTION_HIGH, SafetyStatus.EXCEEDS_DOWNSTREAM_CAP -> MaterialTheme.colorScheme.error
        SafetyStatus.UNDER_STRENGTH -> MaterialTheme.colorScheme.tertiary
        SafetyStatus.SAFE_OPTIMAL -> DialHydroBlue
    }
    val innerRingColor = MaterialTheme.colorScheme.secondary
    val centerDotColor = MaterialTheme.colorScheme.onSurface

    val dialContentDesc = stringResource(R.string.readout_output_sh) + ": ${QuoteFormatter.formatNum(outputShPercent)}%"

    Box(
        modifier = modifier.size(248.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("dial_canvas")
                .semantics { contentDescription = dialContentDesc }
                .pointerInput(deliveryMethod) {
                    detectTapGestures { offset ->
                        val frac = angleFractionFromOffset(
                            offset = offset,
                            center = Offset(size.width / 2f, size.height / 2f),
                        )
                        if (frac != null) {
                            val newVal = if (deliveryMethod == DeliveryMethod.PROPORTIONER_VALVE) {
                                ((frac * 5.0) * 4.0).roundToInt() / 4.0
                            } else {
                                ((frac * 6.0) * 10.0).roundToInt() / 10.0
                            }
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDialValueChanged(newVal)
                        }
                    }
                }
                .pointerInput(deliveryMethod) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        val frac = angleFractionFromOffset(
                            offset = change.position,
                            center = Offset(size.width / 2f, size.height / 2f),
                        )
                        if (frac != null) {
                            val detent = (frac * 20f).roundToInt()
                            if (detent != lastDetentStep) {
                                lastDetentStep = detent
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            val newVal = if (deliveryMethod == DeliveryMethod.PROPORTIONER_VALVE) {
                                ((frac * 5.0) * 4.0).roundToInt() / 4.0
                            } else {
                                ((frac * 6.0) * 10.0).roundToInt() / 10.0
                            }
                            onDialValueChanged(newVal)
                        }
                    }
                },
        ) {
            val strokeOuter = 18.dp.toPx()
            val strokeInner = 10.dp.toPx()
            val pad = strokeOuter / 2f + 12.dp.toPx()
            val arcSize = Size(size.width - pad * 2f, size.height - pad * 2f)
            val topLeft = Offset(pad, pad)

            // Outer track ring (240 deg)
            drawArc(
                color = trackColor,
                startAngle = 150f,
                sweepAngle = 240f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeOuter, cap = StrokeCap.Round),
            )

            // Substrate safe-zone highlight band (Safety Lime)
            drawArc(
                color = SafetyLimeBright.copy(alpha = 0.35f),
                startAngle = 150f + safeStartSweep,
                sweepAngle = (safeEndSweep - safeStartSweep).coerceAtLeast(8f),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeOuter + 4.dp.toPx(), cap = StrokeCap.Butt),
            )

            // Active SH output arc
            drawArc(
                color = needleColor,
                startAngle = 150f,
                sweepAngle = animatedSweep.coerceAtLeast(4f),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeOuter, cap = StrokeCap.Round),
            )

            // Inner surfactant metering ring (200 deg)
            val innerInset = 24.dp.toPx()
            val innerTopLeft = Offset(pad + innerInset, pad + innerInset)
            val innerSize = Size(arcSize.width - innerInset * 2f, arcSize.height - innerInset * 2f)
            drawArc(
                color = trackColor.copy(alpha = 0.6f),
                startAngle = 170f,
                sweepAngle = 200f,
                useCenter = false,
                topLeft = innerTopLeft,
                size = innerSize,
                style = Stroke(width = strokeInner, cap = StrokeCap.Round),
            )
            drawArc(
                color = innerRingColor,
                startAngle = 170f,
                sweepAngle = surfSweep.coerceAtLeast(4f),
                useCenter = false,
                topLeft = innerTopLeft,
                size = innerSize,
                style = Stroke(width = strokeInner, cap = StrokeCap.Round),
            )

            // 21 Calibrated radial ticks (0.0 .. 5.0 quarter-turn detents)
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerRadius = arcSize.width / 2f + strokeOuter / 2f + 2.dp.toPx()
            for (i in 0..20) {
                val angleDeg = 150f + (i / 20f) * 240f
                val rad = angleDeg * (PI / 180.0)
                val isMajor = i % 4 == 0
                val innerR = outerRadius - if (isMajor) 10.dp.toPx() else 5.dp.toPx()
                val startPt = Offset(
                    x = center.x + (innerR * cos(rad)).toFloat(),
                    y = center.y + (innerR * sin(rad)).toFloat(),
                )
                val endPt = Offset(
                    x = center.x + (outerRadius * cos(rad)).toFloat(),
                    y = center.y + (outerRadius * sin(rad)).toFloat(),
                )
                drawLine(
                    color = if (isMajor) centerDotColor.copy(alpha = 0.7f) else tickColor,
                    start = startPt,
                    end = endPt,
                    strokeWidth = if (isMajor) 2.5.dp.toPx() else 1.2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }

            // Interactive dial thumb knob
            val thumbAngleRad = (150f + animatedSweep) * (PI / 180.0)
            val ringRadius = arcSize.width / 2f
            val thumbPos = Offset(
                x = center.x + (ringRadius * cos(thumbAngleRad)).toFloat(),
                y = center.y + (ringRadius * sin(thumbAngleRad)).toFloat(),
            )
            drawCircle(
                color = Color.White,
                radius = 9.dp.toPx(),
                center = thumbPos,
            )
            drawCircle(
                color = needleColor,
                radius = 5.5.dp.toPx(),
                center = thumbPos,
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 24.dp),
        ) {
            Text(
                text = stringResource(R.string.readout_output_sh),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "${QuoteFormatter.formatNum(outputShPercent)}%",
                style = MonoMetricStyle.copy(fontSize = 32.sp, fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("dial_output_sh_pct"),
            )
            Text(
                text = "SH ${QuoteFormatter.formatNum(shDialPosition)} · H2O ${QuoteFormatter.formatNum(waterDialPosition)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

private fun angleFractionFromOffset(offset: Offset, center: Offset): Float? {
    val dx = offset.x - center.x
    val dy = offset.y - center.y
    if (dx * dx + dy * dy < 400f) return null
    var deg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
    if (deg < 0f) deg += 360f
    // Map 150..360 -> 0..210, 0..30 -> 210..240
    val relative = when {
        deg >= 150f -> deg - 150f
        deg <= 30f -> deg + 210f
        deg in 31f..90f -> 240f
        else -> 0f
    }
    return (relative / 240f).coerceIn(0f, 1f)
}
