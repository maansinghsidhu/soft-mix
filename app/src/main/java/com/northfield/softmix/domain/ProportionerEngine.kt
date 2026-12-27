package com.northfield.softmix.domain

import kotlin.math.roundToInt

object ProportionerEngine {

    private const val MIN_SOURCE_SH = 5.0
    private const val MAX_SOURCE_SH = 15.0
    private const val DIAL_MAX = 5.0
    private const val OZ_PER_GALLON = 128.0
    private const val DOWNSTREAM_BUCKET_GALLONS = 5.0

    fun calculate(input: ProportionerInput): ProportionerResult {
        val sourceSh = input.sourceShPercent.coerceIn(MIN_SOURCE_SH, MAX_SOURCE_SH)
        val surfOzPerGal = input.surfactantOzPerGal.coerceIn(0.0, 4.0)
        val tankGallons = input.batchTankGallons.coerceIn(1.0, 500.0)
        val gpm = input.systemGpm.coerceIn(1.0, 20.0)
        val waterDial = input.waterDialPosition.coerceIn(0.5, DIAL_MAX)
        val shDial = input.shDialPosition.coerceIn(0.0, DIAL_MAX)

        val maxDownstreamSh = sourceSh / (input.downstreamRatio.waterParts + 1.0)

        val outputShPercent: Double
        val shGallons: Double
        val waterGallons: Double
        val totalMixGallons: Double
        val shGpm: Double
        val waterGpm: Double
        val bucketShGallons: Double
        val bucketWaterGallons: Double

        when (input.deliveryMethod) {
            DeliveryMethod.PROPORTIONER_VALVE -> {
                val totalParts = shDial + waterDial
                val shFraction = if (totalParts > 0.0) shDial / totalParts else 0.0
                outputShPercent = roundTo2(sourceSh * shFraction)
                totalMixGallons = tankGallons
                shGallons = roundTo2(tankGallons * shFraction)
                waterGallons = roundTo2((tankGallons - shGallons).coerceAtLeast(0.0))
                shGpm = roundTo2(gpm * shFraction)
                waterGpm = roundTo2((gpm - shGpm).coerceAtLeast(0.0))
                bucketShGallons = 0.0
                bucketWaterGallons = 0.0
            }

            DeliveryMethod.BATCH_TANK -> {
                val clampedTarget = input.targetShPercent.coerceIn(0.0, sourceSh)
                val shFraction = clampedTarget / sourceSh
                outputShPercent = roundTo2(clampedTarget)
                totalMixGallons = tankGallons
                shGallons = roundTo2(tankGallons * shFraction)
                waterGallons = roundTo2((tankGallons - shGallons).coerceAtLeast(0.0))
                shGpm = roundTo2(gpm * shFraction)
                waterGpm = roundTo2((gpm - shGpm).coerceAtLeast(0.0))
                bucketShGallons = 0.0
                bucketWaterGallons = 0.0
            }

            DeliveryMethod.DOWNSTREAM_INJECTOR -> {
                val clampedTarget = input.targetShPercent.coerceIn(0.0, sourceSh)
                val effectiveOut = clampedTarget.coerceAtMost(maxDownstreamSh)
                outputShPercent = roundTo2(effectiveOut)
                val bucketStrengthNeeded = (effectiveOut * (input.downstreamRatio.waterParts + 1.0))
                    .coerceIn(0.0, sourceSh)
                val bucketShFraction = bucketStrengthNeeded / sourceSh
                bucketShGallons = roundTo2(DOWNSTREAM_BUCKET_GALLONS * bucketShFraction)
                bucketWaterGallons = roundTo2((DOWNSTREAM_BUCKET_GALLONS - bucketShGallons).coerceAtLeast(0.0))
                totalMixGallons = DOWNSTREAM_BUCKET_GALLONS * (input.downstreamRatio.waterParts + 1.0)
                shGallons = bucketShGallons
                waterGallons = bucketWaterGallons
                val streamFraction = effectiveOut / sourceSh
                shGpm = roundTo2(gpm * streamFraction)
                waterGpm = roundTo2((gpm - shGpm).coerceAtLeast(0.0))
            }
        }

        val surfVolumeBasis = if (input.deliveryMethod == DeliveryMethod.DOWNSTREAM_INJECTOR) {
            DOWNSTREAM_BUCKET_GALLONS
        } else {
            totalMixGallons
        }
        val surfactantOunces = roundTo1(surfVolumeBasis * surfOzPerGal)
        val chemicalCostUsd = roundTo2(
            shGallons * input.shPricePerGal.coerceAtLeast(0.0) +
                (surfactantOunces / OZ_PER_GALLON) * input.surfactantPricePerGal.coerceAtLeast(0.0),
        )

        val recommendedDial = solveRecommendedShDial(
            targetShPercent = input.surface.recommendedShPercent,
            sourceShPercent = sourceSh,
            waterDialPosition = waterDial,
        )

        val safetyStatus = evaluateSafety(
            input = input,
            outputShPercent = outputShPercent,
            maxDownstreamSh = maxDownstreamSh,
        )

        return ProportionerResult(
            outputShPercent = outputShPercent,
            shGallons = shGallons,
            waterGallons = waterGallons,
            totalMixGallons = roundTo1(totalMixGallons),
            surfactantOunces = surfactantOunces,
            shGpm = shGpm,
            waterGpm = waterGpm,
            recommendedShDial = recommendedDial,
            maxDownstreamShPercent = roundTo2(maxDownstreamSh),
            bucketShGallons = bucketShGallons,
            bucketWaterGallons = bucketWaterGallons,
            chemicalCostUsd = chemicalCostUsd,
            safetyStatus = safetyStatus,
        )
    }

    fun solveRecommendedShDial(
        targetShPercent: Double,
        sourceShPercent: Double,
        waterDialPosition: Double,
    ): Double {
        val safeSource = sourceShPercent.coerceAtLeast(1.0)
        val clampedTarget = targetShPercent.coerceIn(0.0, safeSource - 0.1)
        val raw = waterDialPosition * clampedTarget / (safeSource - clampedTarget)
        val quarterStep = (raw * 4.0).roundToInt() / 4.0
        return quarterStep.coerceIn(0.0, DIAL_MAX)
    }

    private fun evaluateSafety(
        input: ProportionerInput,
        outputShPercent: Double,
        maxDownstreamSh: Double,
    ): SafetyStatus {
        if (input.deliveryMethod == DeliveryMethod.DOWNSTREAM_INJECTOR &&
            input.targetShPercent > maxDownstreamSh + 0.05
        ) {
            return SafetyStatus.EXCEEDS_DOWNSTREAM_CAP
        }
        return when {
            outputShPercent > input.surface.maxSafeShPercent + 0.05 -> SafetyStatus.CAUTION_HIGH
            outputShPercent + 0.05 < input.surface.minSafeShPercent -> SafetyStatus.UNDER_STRENGTH
            else -> SafetyStatus.SAFE_OPTIMAL
        }
    }

    private fun roundTo1(value: Double): Double = (value * 10.0).roundToInt() / 10.0
    private fun roundTo2(value: Double): Double = (value * 100.0).roundToInt() / 100.0
}
