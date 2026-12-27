package com.northfield.softmix.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BidEstimatorEngineTest {

    @Test
    fun `calculates rectangular plus linear area with pitch multiplier and packages`() {
        val input = AreaBidInput(
            clientLabel = "Maple St",
            surface = SurfaceType.CONCRETE,
            lengthFt = 40.0,
            widthFt = 25.0,
            linearFt = 50.0,
            pitchMultiplier = PitchMultiplier.LOW_PITCH_1_15X,
            ratePerSqFt = 0.25,
            minimumChargeUsd = 150.0,
            sourceShPercent = 12.5,
            targetShPercent = 3.0,
            surfactantOzPerGal = 0.4,
            selectedTier = BidPackageTier.BETTER,
        )
        val result = BidEstimatorEngine.calculate(input)
        // base = 40*25 + 50*4 = 1200; effective = 1200 * 1.15 = 1380.0
        assertEquals(1200.0, result.baseSqFt, 0.1)
        assertEquals(1380.0, result.effectiveSqFt, 0.1)
        // good = 1380 * 0.25 = 345.0; better = 345 * 1.22 = 420.9
        assertEquals(345.0, result.goodPriceUsd, 0.01)
        assertEquals(420.9, result.betterPriceUsd, 0.01)
        assertEquals(420.9, result.selectedPriceUsd, 0.01)
        assertTrue(result.mixGallonsNeeded > 9.0)
        assertTrue(result.grossMarginPercent > 80.0)
    }

    @Test
    fun `enforces minimum job charge on small areas`() {
        val input = AreaBidInput(
            surface = SurfaceType.VINYL_SIDING,
            useDirectSqFt = true,
            directSqFt = 200.0,
            ratePerSqFt = 0.20,
            minimumChargeUsd = 175.0,
            selectedTier = BidPackageTier.GOOD,
        )
        val result = BidEstimatorEngine.calculate(input)
        assertEquals(175.0, result.goodPriceUsd, 0.01)
        assertEquals(175.0, result.selectedPriceUsd, 0.01)
    }

    @Test
    fun `zero square footage yields zero price and zero margin`() {
        val input = AreaBidInput(
            useDirectSqFt = true,
            directSqFt = 0.0,
            linearFt = 0.0,
            minimumChargeUsd = 150.0,
        )
        val result = BidEstimatorEngine.calculate(input)
        assertEquals(0.0, result.selectedPriceUsd, 0.01)
        assertEquals(0.0, result.grossMarginPercent, 0.01)
    }
}
