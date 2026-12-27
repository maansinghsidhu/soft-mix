package com.northfield.softmix.domain

import kotlinx.serialization.Serializable

enum class SurfaceType(
    val minSafeShPercent: Double,
    val maxSafeShPercent: Double,
    val recommendedShPercent: Double,
    val defaultSurfactantOzPerGal: Double,
    val sqFtPerGalMix: Double,
    val defaultRatePerSqFt: Double,
) {
    VINYL_SIDING(
        minSafeShPercent = 0.8,
        maxSafeShPercent = 1.5,
        recommendedShPercent = 1.2,
        defaultSurfactantOzPerGal = 0.5,
        sqFtPerGalMix = 160.0,
        defaultRatePerSqFt = 0.22,
    ),
    STUCCO(
        minSafeShPercent = 1.5,
        maxSafeShPercent = 3.0,
        recommendedShPercent = 2.0,
        defaultSurfactantOzPerGal = 0.8,
        sqFtPerGalMix = 120.0,
        defaultRatePerSqFt = 0.30,
    ),
    SHINGLE_ROOF(
        minSafeShPercent = 3.0,
        maxSafeShPercent = 5.0,
        recommendedShPercent = 4.0,
        defaultSurfactantOzPerGal = 1.2,
        sqFtPerGalMix = 90.0,
        defaultRatePerSqFt = 0.42,
    ),
    CONCRETE(
        minSafeShPercent = 2.0,
        maxSafeShPercent = 4.0,
        recommendedShPercent = 3.0,
        defaultSurfactantOzPerGal = 0.4,
        sqFtPerGalMix = 135.0,
        defaultRatePerSqFt = 0.25,
    ),
    WOOD_DECK(
        minSafeShPercent = 0.5,
        maxSafeShPercent = 1.2,
        recommendedShPercent = 0.8,
        defaultSurfactantOzPerGal = 0.6,
        sqFtPerGalMix = 140.0,
        defaultRatePerSqFt = 0.38,
    ),
    BRICK_MASONRY(
        minSafeShPercent = 2.0,
        maxSafeShPercent = 3.5,
        recommendedShPercent = 2.5,
        defaultSurfactantOzPerGal = 0.8,
        sqFtPerGalMix = 110.0,
        defaultRatePerSqFt = 0.32,
    ),
}

enum class DeliveryMethod {
    PROPORTIONER_VALVE,
    BATCH_TANK,
    DOWNSTREAM_INJECTOR,
}

enum class DownstreamRatio(
    val waterParts: Double,
    val label: String,
) {
    RATIO_10_1(waterParts = 10.0, label = "10:1"),
    RATIO_15_1(waterParts = 15.0, label = "15:1"),
    RATIO_20_1(waterParts = 20.0, label = "20:1"),
}

enum class PitchMultiplier(
    val factor: Double,
    val label: String,
) {
    FLAT_1X(factor = 1.00, label = "1.00x"),
    LOW_PITCH_1_15X(factor = 1.15, label = "1.15x"),
    TWO_STORY_1_25X(factor = 1.25, label = "1.25x"),
    STEEP_ROOF_1_35X(factor = 1.35, label = "1.35x"),
    THREE_STORY_1_55X(factor = 1.55, label = "1.55x"),
}

enum class BidPackageTier(val multiplier: Double) {
    GOOD(1.00),
    BETTER(1.22),
    BEST(1.48),
}

enum class SafetyStatus {
    UNDER_STRENGTH,
    SAFE_OPTIMAL,
    CAUTION_HIGH,
    EXCEEDS_DOWNSTREAM_CAP,
}

@Serializable
data class ProportionerInput(
    val surface: SurfaceType = SurfaceType.VINYL_SIDING,
    val deliveryMethod: DeliveryMethod = DeliveryMethod.PROPORTIONER_VALVE,
    val sourceShPercent: Double = 12.5,
    val targetShPercent: Double = 1.2,
    val shDialPosition: Double = 0.5,
    val waterDialPosition: Double = 5.0,
    val surfactantOzPerGal: Double = 0.5,
    val batchTankGallons: Double = 50.0,
    val systemGpm: Double = 5.5,
    val downstreamRatio: DownstreamRatio = DownstreamRatio.RATIO_10_1,
    val shPricePerGal: Double = 4.25,
    val surfactantPricePerGal: Double = 32.0,
)

@Serializable
data class ProportionerResult(
    val outputShPercent: Double,
    val shGallons: Double,
    val waterGallons: Double,
    val totalMixGallons: Double,
    val surfactantOunces: Double,
    val shGpm: Double,
    val waterGpm: Double,
    val recommendedShDial: Double,
    val maxDownstreamShPercent: Double,
    val bucketShGallons: Double,
    val bucketWaterGallons: Double,
    val chemicalCostUsd: Double,
    val safetyStatus: SafetyStatus,
)

@Serializable
data class AreaBidInput(
    val clientLabel: String = "",
    val surface: SurfaceType = SurfaceType.CONCRETE,
    val lengthFt: Double = 40.0,
    val widthFt: Double = 24.0,
    val directSqFt: Double = 960.0,
    val useDirectSqFt: Boolean = false,
    val linearFt: Double = 0.0,
    val pitchMultiplier: PitchMultiplier = PitchMultiplier.FLAT_1X,
    val ratePerSqFt: Double = 0.25,
    val minimumChargeUsd: Double = 150.0,
    val sourceShPercent: Double = 12.5,
    val targetShPercent: Double = 3.0,
    val surfactantOzPerGal: Double = 0.4,
    val shPricePerGal: Double = 4.25,
    val surfactantPricePerGal: Double = 32.0,
    val selectedTier: BidPackageTier = BidPackageTier.GOOD,
)

@Serializable
data class AreaBidResult(
    val baseSqFt: Double,
    val effectiveSqFt: Double,
    val mixGallonsNeeded: Double,
    val shGallonsNeeded: Double,
    val waterGallonsNeeded: Double,
    val surfactantOuncesNeeded: Double,
    val chemicalCostUsd: Double,
    val goodPriceUsd: Double,
    val betterPriceUsd: Double,
    val bestPriceUsd: Double,
    val selectedPriceUsd: Double,
    val grossMarginPercent: Double,
)
