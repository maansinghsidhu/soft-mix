package com.northfield.softmix.domain

import kotlin.math.max
import kotlin.math.roundToInt

object BidEstimatorEngine {

    private const val LINEAR_EQUIV_WIDTH_FT = 4.0
    private const val OZ_PER_GALLON = 128.0

    fun calculate(input: AreaBidInput): AreaBidResult {
        val rectangularSqFt = if (input.useDirectSqFt) {
            input.directSqFt.coerceAtLeast(0.0)
        } else {
            input.lengthFt.coerceAtLeast(0.0) * input.widthFt.coerceAtLeast(0.0)
        }
        val linearSqFt = input.linearFt.coerceAtLeast(0.0) * LINEAR_EQUIV_WIDTH_FT
        val baseSqFt = roundTo1(rectangularSqFt + linearSqFt)
        val effectiveSqFt = roundTo1(baseSqFt * input.pitchMultiplier.factor)

        val mixGallonsNeeded = roundTo2(effectiveSqFt / input.surface.sqFtPerGalMix)
        val sourceSh = input.sourceShPercent.coerceIn(5.0, 15.0)
        val targetSh = input.targetShPercent.coerceIn(0.0, sourceSh)
        val shGallonsNeeded = roundTo2(mixGallonsNeeded * (targetSh / sourceSh))
        val waterGallonsNeeded = roundTo2((mixGallonsNeeded - shGallonsNeeded).coerceAtLeast(0.0))
        val surfactantOzNeeded = roundTo1(mixGallonsNeeded * input.surfactantOzPerGal.coerceIn(0.0, 4.0))

        val chemicalCostUsd = roundTo2(
            shGallonsNeeded * input.shPricePerGal.coerceAtLeast(0.0) +
                (surfactantOzNeeded / OZ_PER_GALLON) * input.surfactantPricePerGal.coerceAtLeast(0.0),
        )

        val rate = input.ratePerSqFt.coerceAtLeast(0.0)
        val minCharge = input.minimumChargeUsd.coerceAtLeast(0.0)
        val goodPrice = if (effectiveSqFt <= 0.0) {
            0.0
        } else {
            roundTo2(max(minCharge, effectiveSqFt * rate))
        }
        val betterPrice = roundTo2(goodPrice * BidPackageTier.BETTER.multiplier)
        val bestPrice = roundTo2(goodPrice * BidPackageTier.BEST.multiplier)

        val selectedPrice = when (input.selectedTier) {
            BidPackageTier.GOOD -> goodPrice
            BidPackageTier.BETTER -> betterPrice
            BidPackageTier.BEST -> bestPrice
        }

        val grossMarginPercent = if (selectedPrice > 0.0) {
            roundTo1(((selectedPrice - chemicalCostUsd) / selectedPrice) * 100.0)
        } else {
            0.0
        }

        return AreaBidResult(
            baseSqFt = baseSqFt,
            effectiveSqFt = effectiveSqFt,
            mixGallonsNeeded = mixGallonsNeeded,
            shGallonsNeeded = shGallonsNeeded,
            waterGallonsNeeded = waterGallonsNeeded,
            surfactantOuncesNeeded = surfactantOzNeeded,
            chemicalCostUsd = chemicalCostUsd,
            goodPriceUsd = goodPrice,
            betterPriceUsd = betterPrice,
            bestPriceUsd = bestPrice,
            selectedPriceUsd = selectedPrice,
            grossMarginPercent = grossMarginPercent,
        )
    }

    private fun roundTo1(value: Double): Double = (value * 10.0).roundToInt() / 10.0
    private fun roundTo2(value: Double): Double = (value * 100.0).roundToInt() / 100.0
}
