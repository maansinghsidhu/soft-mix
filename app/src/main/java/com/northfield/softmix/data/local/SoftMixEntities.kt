package com.northfield.softmix.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "rig_presets")
data class RigPresetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val surfaceName: String,
    val deliveryMethodName: String,
    val sourceShPercent: Double,
    val targetShPercent: Double,
    val shDialPosition: Double,
    val waterDialPosition: Double,
    val surfactantOzPerGal: Double,
    val batchTankGallons: Double,
    val systemGpm: Double,
    val downstreamRatioName: String,
    val isPinnedToWidget: Boolean,
    val updatedAtEpochMs: Long,
)

@Serializable
@Entity(tableName = "wash_quotes")
data class WashQuoteEntity(
    @PrimaryKey val id: String,
    val clientLabel: String,
    val surfaceName: String,
    val baseSqFt: Double,
    val effectiveSqFt: Double,
    val pitchLabel: String,
    val targetShPercent: Double,
    val mixGallonsNeeded: Double,
    val shGallonsNeeded: Double,
    val surfactantOzNeeded: Double,
    val chemicalCostUsd: Double,
    val selectedTierName: String,
    val goodPriceUsd: Double,
    val betterPriceUsd: Double,
    val bestPriceUsd: Double,
    val selectedPriceUsd: Double,
    val grossMarginPercent: Double,
    val createdAtEpochMs: Long,
)

@Serializable
@Entity(tableName = "ai_advisories")
data class AiAdvisoryEntity(
    @PrimaryKey val id: String,
    val sourceLabel: String,
    val stainCategory: String,
    val detectedSubstrate: String,
    val delicateSurfaceFlags: String,
    val safeShRangeLabel: String,
    val recommendedShPercent: Double,
    val checklistSummary: String,
    val isLiveAi: Boolean,
    val createdAtEpochMs: Long,
)
