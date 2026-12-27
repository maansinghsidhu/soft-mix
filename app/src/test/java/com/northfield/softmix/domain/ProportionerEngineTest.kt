package com.northfield.softmix.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProportionerEngineTest {

    @Test
    fun `proportioner valve calculates sh water surfactant and safety for vinyl`() {
        val input = ProportionerInput(
            surface = SurfaceType.VINYL_SIDING,
            deliveryMethod = DeliveryMethod.PROPORTIONER_VALVE,
            sourceShPercent = 12.5,
            shDialPosition = 0.5,
            waterDialPosition = 5.0,
            surfactantOzPerGal = 0.5,
            batchTankGallons = 55.0,
            systemGpm = 5.5,
            shPricePerGal = 4.0,
            surfactantPricePerGal = 32.0,
        )
        val result = ProportionerEngine.calculate(input)
        // 0.5 / 5.5 = 0.090909 -> 12.5 * 0.090909 = 1.14%
        assertEquals(1.14, result.outputShPercent, 0.01)
        assertEquals(5.0, result.shGallons, 0.05)
        assertEquals(50.0, result.waterGallons, 0.05)
        assertEquals(27.5, result.surfactantOunces, 0.1)
        assertEquals(SafetyStatus.SAFE_OPTIMAL, result.safetyStatus)
        assertTrue(result.chemicalCostUsd > 20.0)
    }

    @Test
    fun `batch tank calculates exact 4 percent shingle roof mix`() {
        val input = ProportionerInput(
            surface = SurfaceType.SHINGLE_ROOF,
            deliveryMethod = DeliveryMethod.BATCH_TANK,
            sourceShPercent = 12.5,
            targetShPercent = 4.0,
            batchTankGallons = 100.0,
            surfactantOzPerGal = 1.2,
        )
        val result = ProportionerEngine.calculate(input)
        assertEquals(4.0, result.outputShPercent, 0.01)
        assertEquals(32.0, result.shGallons, 0.01)
        assertEquals(68.0, result.waterGallons, 0.01)
        assertEquals(120.0, result.surfactantOunces, 0.1)
        assertEquals(SafetyStatus.SAFE_OPTIMAL, result.safetyStatus)
    }

    @Test
    fun `downstream injector flags exceeds cap when roof strength requested`() {
        val input = ProportionerInput(
            surface = SurfaceType.SHINGLE_ROOF,
            deliveryMethod = DeliveryMethod.DOWNSTREAM_INJECTOR,
            sourceShPercent = 12.5,
            targetShPercent = 4.0,
            downstreamRatio = DownstreamRatio.RATIO_10_1,
        )
        val result = ProportionerEngine.calculate(input)
        assertEquals(1.14, result.maxDownstreamShPercent, 0.02)
        assertEquals(1.14, result.outputShPercent, 0.02)
        assertEquals(SafetyStatus.EXCEEDS_DOWNSTREAM_CAP, result.safetyStatus)
        assertEquals(5.0, result.bucketShGallons, 0.01)
        assertEquals(0.0, result.bucketWaterGallons, 0.01)
    }

    @Test
    fun `recommended sh dial snaps cleanly to quarter steps`() {
        val dial = ProportionerEngine.solveRecommendedShDial(
            targetShPercent = 4.0,
            sourceShPercent = 12.5,
            waterDialPosition = 5.0,
        )
        // 5 * 4 / 8.5 = 2.3529 -> nearest 0.25 is 2.25
        assertEquals(2.25, dial, 0.01)
    }

    @Test
    fun `high sh on wood deck triggers caution status`() {
        val input = ProportionerInput(
            surface = SurfaceType.WOOD_DECK,
            deliveryMethod = DeliveryMethod.BATCH_TANK,
            sourceShPercent = 12.5,
            targetShPercent = 3.0,
        )
        val result = ProportionerEngine.calculate(input)
        assertEquals(SafetyStatus.CAUTION_HIGH, result.safetyStatus)
    }
}
