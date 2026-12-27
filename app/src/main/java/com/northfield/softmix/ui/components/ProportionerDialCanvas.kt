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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedback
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

private data class DialColors(
    val track: Color,
    val tick: Color,
    val needle: Color,
    val innerRing: Color,
    val majorTick: Color,
)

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
    val animatedSweep by animateFloatAsState(
        targetValue = (outputShPercent.toFloat() / maxGaugeSh).coerceIn(0f, 1f) * 240f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 360f),
        label = "sh_arc_sweep",
    )
    val surfSweep by animateFloatAsState(
        targetValue = (surfactantOzPerGal.toFloat() / 3.0f).coerceIn(0f, 1f) * 200f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 360f),
        label = "surf_arc_sweep",
    )
    val colors = DialColors(
        track = MaterialTheme.colorScheme.surfaceVariant,
        tick = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
        needle = when (safetyStatus) {
            SafetyStatus.CAUTION_HIGH, SafetyStatus.EXCEEDS_DOWNSTREAM_CAP -> MaterialTheme.colorScheme.error
            SafetyStatus.UNDER_STRENGTH -> MaterialTheme.colorScheme.tertiary
            SafetyStatus.SAFE_OPTIMAL -> DialHydroBlue
        },
        innerRing = MaterialTheme.colorScheme.secondary,
        majorTick = MaterialTheme.colorScheme.onSurface,
    )
    val safeStartSweep = (surface.minSafeShPercent.toFloat() / maxGaugeSh).coerceIn(0f, 1f) * 240f
    val safeEndSweep = (surface.maxSafeShPercent.toFloat() / maxGaugeSh).coerceIn(0f, 1f) * 240f
    val dialDesc = "${stringResource(R.string.readout_output_sh)}: " +
        "${QuoteFormatter.formatNum(outputShPercent)}%"

    Box(
        modifier = modifier.size(236.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("dial_canvas")
                .semantics { contentDescription = dialDesc }
                .dialGestureModifier(
                    deliveryMethod = deliveryMethod,
                    haptic = haptic,
                    lastDetentStep = { lastDetentStep },
                    onUpdateDetent = { lastDetentStep = it },
                    onDialValueChanged = onDialValueChanged,
                ),
        ) {
            drawProportionerGauge(
                colors = colors,
                safeStartSweep = safeStartSweep,
                safeEndSweep = safeEndSweep,
                animatedSweep = animatedSweep,
                surfSweep = surfSweep,
            )
        }
        DialCenterReadout(
            outputShPercent = outputShPercent,
            shDialPosition = shDialPosition,
            waterDialPosition = waterDialPosition,
        )
    }
}

private fun Modifier.dialGestureModifier(
    deliveryMethod: DeliveryMethod,
    haptic: HapticFeedback,
    lastDetentStep: () -> Int,
    onUpdateDetent: (Int) -> Unit,
    onDialValueChanged: (Double) -> Unit,
): Modifier = this
    .pointerInput(deliveryMethod) {
        detectTapGestures { offset ->
            val center = Offset(size.width / 2f, size.height / 2f)
            angleFractionFromOffset(offset, center)?.let { frac ->
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onDialValueChanged(mapFractionToValue(frac, deliveryMethod))
            }
        }
    }
    .pointerInput(deliveryMethod) {
        detectDragGestures { change, _ ->
            change.consume()
            val center = Offset(size.width / 2f, size.height / 2f)
            angleFractionFromOffset(change.position, center)?.let { frac ->
                val detent = (frac * 20f).roundToInt()
                if (detent != lastDetentStep()) {
                    onUpdateDetent(detent)
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onDialValueChanged(mapFractionToValue(frac, deliveryMethod))
            }
        }
    }

private fun mapFractionToValue(frac: Float, deliveryMethod: DeliveryMethod): Double =
    if (deliveryMethod == DeliveryMethod.PROPORTIONER_VALVE) {
        ((frac * 5.0) * 4.0).roundToInt() / 4.0
    } else {
        ((frac * 6.0) * 10.0).roundToInt() / 10.0
    }

private fun DrawScope.drawProportionerGauge(
    colors: DialColors,
    safeStartSweep: Float,
    safeEndSweep: Float,
    animatedSweep: Float,
    surfSweep: Float,
) {
    val strokeOuter = 18.dp.toPx()
    val strokeInner = 10.dp.toPx()
    val pad = strokeOuter / 2f + 12.dp.toPx()
    val arcSize = Size(size.width - pad * 2f, size.height - pad * 2f)
    val topLeft = Offset(pad, pad)

    drawArc(
        color = colors.track,
        startAngle = 150f,
        sweepAngle = 240f,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokeOuter, cap = StrokeCap.Round),
    )
    drawArc(
        color = SafetyLimeBright.copy(alpha = 0.35f),
        startAngle = 150f + safeStartSweep,
        sweepAngle = (safeEndSweep - safeStartSweep).coerceAtLeast(8f),
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokeOuter + 4.dp.toPx(), cap = StrokeCap.Butt),
    )
    drawArc(
        color = colors.needle,
        startAngle = 150f,
        sweepAngle = animatedSweep.coerceAtLeast(4f),
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokeOuter, cap = StrokeCap.Round),
    )

    val innerInset = 18.dp.toPx()
    val innerTopLeft = Offset(pad + innerInset, pad + innerInset)
    val innerSize = Size(arcSize.width - innerInset * 2f, arcSize.height - innerInset * 2f)
    drawArc(
        color = colors.track.copy(alpha = 0.6f),
        startAngle = 170f,
        sweepAngle = 200f,
        useCenter = false,
        topLeft = innerTopLeft,
        size = innerSize,
        style = Stroke(width = strokeInner, cap = StrokeCap.Round),
    )
    drawArc(
        color = colors.innerRing,
        startAngle = 170f,
        sweepAngle = surfSweep.coerceAtLeast(4f),
        useCenter = false,
        topLeft = innerTopLeft,
        size = innerSize,
        style = Stroke(width = strokeInner, cap = StrokeCap.Round),
    )

    drawTicksAndKnob(
        colors = colors,
        arcSize = arcSize,
        strokeOuter = strokeOuter,
        animatedSweep = animatedSweep,
    )
}

private fun DrawScope.drawTicksAndKnob(
    colors: DialColors,
    arcSize: Size,
    strokeOuter: Float,
    animatedSweep: Float,
) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val outerRadius = arcSize.width / 2f + strokeOuter / 2f + 2.dp.toPx()
    for (i in 0..20) {
        val rad = (150f + (i / 20f) * 240f) * (PI / 180.0)
        val isMajor = i % 4 == 0
        val innerR = outerRadius - if (isMajor) 10.dp.toPx() else 5.dp.toPx()
        drawLine(
            color = if (isMajor) colors.majorTick.copy(alpha = 0.7f) else colors.tick,
            start = Offset(center.x + (innerR * cos(rad)).toFloat(), center.y + (innerR * sin(rad)).toFloat()),
            end = Offset(
                center.x + (outerRadius * cos(rad)).toFloat(),
                center.y + (outerRadius * sin(rad)).toFloat(),
            ),
            strokeWidth = if (isMajor) 2.5.dp.toPx() else 1.2.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }

    val thumbRad = (150f + animatedSweep) * (PI / 180.0)
    val ringRadius = arcSize.width / 2f
    val thumbPos = Offset(
        x = center.x + (ringRadius * cos(thumbRad)).toFloat(),
        y = center.y + (ringRadius * sin(thumbRad)).toFloat(),
    )
    drawCircle(color = Color.White, radius = 9.dp.toPx(), center = thumbPos)
    drawCircle(color = colors.needle, radius = 5.5.dp.toPx(), center = thumbPos)
}

@Composable
private fun DialCenterReadout(
    outputShPercent: Double,
    shDialPosition: Double,
    waterDialPosition: Double,
) {
    val dialSummary = "SH ${QuoteFormatter.formatNum(shDialPosition)} · " +
        "H2O ${QuoteFormatter.formatNum(waterDialPosition)}"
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
            style = MonoMetricStyle.copy(fontSize = 26.sp, fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            modifier = Modifier.testTag("dial_output_sh_pct"),
        )
        Text(
            text = dialSummary,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

private fun angleFractionFromOffset(offset: Offset, center: Offset): Float? {
    val dx = offset.x - center.x
    val dy = offset.y - center.y
    if (dx * dx + dy * dy < 400f) return null
    var deg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
    if (deg < 0f) deg += 360f
    val relative = when {
        deg >= 150f -> deg - 150f
        deg <= 30f -> deg + 210f
        deg in 31f..90f -> 240f
        else -> 0f
    }
    return (relative / 240f).coerceIn(0f, 1f)
}
