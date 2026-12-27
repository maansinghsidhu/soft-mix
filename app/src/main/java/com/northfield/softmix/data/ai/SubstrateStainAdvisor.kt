package com.northfield.softmix.data.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.northfield.softmix.domain.SurfaceType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class StainSafetyReport(
    val stainCategory: String = "Organic Algae & Mildew",
    val detectedSubstrate: String = "Vinyl Siding",
    val delicateSurfaceFlags: List<String> = emptyList(),
    val safeShRangeLabel: String = "0.8% - 1.5% SH",
    val recommendedShPercent: Double = 1.2,
    val surfactantPrepChecklist: List<String> = emptyList(),
    val safetyWarnings: String = "",
    val isLiveAi: Boolean = false,
)

class SubstrateStainAdvisor(
    context: Context,
) {
    private val appContext = context.applicationContext
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun analyzePhoto(
        imageUri: Uri?,
        selectedSurface: SurfaceType,
    ): StainSafetyReport = withContext(Dispatchers.IO) {
        val bitmap = imageUri?.let { loadScaledBitmap(it) }
        val hasFirebase = runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }
            .getOrDefault(false)

        if (hasFirebase && bitmap != null) {
            val liveResult = runCatching { queryGeminiVision(bitmap, selectedSurface) }.getOrNull()
            if (liveResult != null) {
                return@withContext liveResult.copy(isLiveAi = true)
            }
        }
        offlineHeuristicFallback(selectedSurface, bitmap)
    }

    private suspend fun queryGeminiVision(
        bitmap: Bitmap,
        selectedSurface: SurfaceType,
    ): StainSafetyReport? {
        val model = Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel(modelName = MODEL_NAME)

        val promptText = buildString {
            appendLine("You are an expert exterior soft-wash chemical advisor.")
            appendLine(
                "Inspect this exterior property photo (hint: ${selectedSurface.name}).",
            )
            appendLine(
                "Classify organic stains (algae, moss, lichen) vs " +
                    "inorganic stains (rust, battery acid, efflorescence).",
            )
            appendLine(
                "Flag delicate substrates (oxidized siding, cedar, " +
                    "limestone, painted trim, solar panels).",
            )
            appendLine("Return ONLY valid JSON with these keys:")
            appendLine(
                "{\"stainCategory\":\"...\"," +
                    "\"detectedSubstrate\":\"...\"," +
                    "\"delicateSurfaceFlags\":[\"...\"]," +
                    "\"safeShRangeLabel\":\"...\"," +
                    "\"recommendedShPercent\":1.2," +
                    "\"surfactantPrepChecklist\":[\"...\"]," +
                    "\"safetyWarnings\":\"...\"}",
            )
        }

        val response = model.generateContent(
            content {
                image(bitmap)
                text(promptText)
            },
        )
        val raw = response.text?.trim().orEmpty()
        val cleaned = extractJsonObject(raw) ?: return null
        return json.decodeFromString<StainSafetyReport>(cleaned)
    }

    private fun offlineHeuristicFallback(
        surface: SurfaceType,
        bitmap: Bitmap?,
    ): StainSafetyReport {
        val warmRustHint = bitmap?.let { detectWarmRustTint(it) } ?: false
        return when (surface) {
            SurfaceType.VINYL_SIDING -> StainSafetyReport(
                stainCategory = if (warmRustHint) {
                    "Oxidation + Possible Iron/Rust Drip"
                } else {
                    "Organic Green Algae & Spider Cobwebs"
                },
                detectedSubstrate = "Vinyl Siding",
                delicateSurfaceFlags = listOf("Check for chalky UV oxidation", "Avoid window seal high pressure"),
                safeShRangeLabel = "0.8% - 1.5% SH",
                recommendedShPercent = 1.2,
                surfactantPrepChecklist = listOf(
                    "Pre-wet surrounding shrubs and window glass thoroughly",
                    "Add 0.5 oz/gal cling surfactant for dwell",
                    "Do not apply SH if rust-only; use oxalic spot treatment",
                ),
                safetyWarnings = "Keep pressure under 400 PSI; rinse oxidized chalk gently.",
                isLiveAi = false,
            )
            SurfaceType.SHINGLE_ROOF -> StainSafetyReport(
                stainCategory = "Gloeocapsa Magma Black Streaks & Moss",
                detectedSubstrate = "Asphalt Shingle Roof",
                delicateSurfaceFlags = listOf("Granule loss risk under pressure", "Gutter runoff containment"),
                safeShRangeLabel = "3.0% - 5.0% SH",
                recommendedShPercent = 4.0,
                surfactantPrepChecklist = listOf(
                    "Bag downspouts or divert runoff before spraying",
                    "Use 1.2 oz/gal high-cling roof surfactant",
                    "Apply bottom-up on steep pitch to avoid streaking",
                ),
                safetyWarnings = "Zero high-pressure tips on asphalt shingles; allow moss to release naturally.",
                isLiveAi = false,
            )
            SurfaceType.CONCRETE -> StainSafetyReport(
                stainCategory = if (warmRustHint) {
                    "Inorganic Rust / Fertilizer Staining"
                } else {
                    "Embedded Organic Tire & Algae Biofilm"
                },
                detectedSubstrate = "Broom-Finish Concrete Driveway",
                delicateSurfaceFlags = listOf("Verify concrete is cured > 12 months before surface cleaner"),
                safeShRangeLabel = "2.0% - 4.0% SH",
                recommendedShPercent = 3.0,
                surfactantPrepChecklist = listOf(
                    "Pre-treat heavy black algae with 3.0% SH + 0.4 oz/gal surfactant",
                    "Post-treat after surface cleaning to brighten aggregate",
                    "Spot-treat orange rust stains separately with acid-based neutralizer",
                ),
                safetyWarnings = "Never mix acid rust removers directly with sodium hypochlorite.",
                isLiveAi = false,
            )
            SurfaceType.WOOD_DECK -> StainSafetyReport(
                stainCategory = "Gray UV Lignin + Mildew Spores",
                detectedSubstrate = "Pressure-Treated / Cedar Decking",
                delicateSurfaceFlags = listOf("Cedar furring risk", "SH darkens tannins if over-concentrated"),
                safeShRangeLabel = "0.5% - 1.0% SH",
                recommendedShPercent = 0.8,
                surfactantPrepChecklist = listOf(
                    "Pre-wet wood fibers to saturation before chemical pass",
                    "Keep SH <= 1.0% with 0.6 oz/gal gentle surfactant",
                    "Follow with oxalic acid brightener to restore natural pH",
                ),
                safetyWarnings = "Never exceed 1.2% SH on cedar or redwood; fan rinse with grain.",
                isLiveAi = false,
            )
            SurfaceType.STUCCO -> StainSafetyReport(
                stainCategory = "Organic Mold & Atmospheric Soiling",
                detectedSubstrate = "EIFS / Textured Stucco",
                delicateSurfaceFlags = listOf("Foam-backed EIFS cracks easily under pressure"),
                safeShRangeLabel = "1.5% - 3.0% SH",
                recommendedShPercent = 2.0,
                surfactantPrepChecklist = listOf(
                    "Pre-wet painted trim and landscaping",
                    "Apply 2.0% SH with 0.8 oz/gal vertical cling",
                    "Allow 10-minute dwell before low-pressure rinse",
                ),
                safetyWarnings = "Use soft-wash nozzles only; never force water behind stucco seams.",
                isLiveAi = false,
            )
            SurfaceType.BRICK_MASONRY -> StainSafetyReport(
                stainCategory = if (warmRustHint) {
                    "Efflorescence & Mortar Mineral Haze"
                } else {
                    "Organic Moss & Mortar Mildew"
                },
                detectedSubstrate = "Clay Brick & Lime Mortar",
                delicateSurfaceFlags = listOf(
                    "Historic soft mortar joints",
                    "Limestone cap sensitivity",
                ),
                safeShRangeLabel = "2.0% - 3.5% SH",
                recommendedShPercent = 2.5,
                surfactantPrepChecklist = listOf(
                    "Saturate dry brick completely before applying SH",
                    "Use 2.5% SH for dark mortar mildew",
                    "Rinse limestone sills immediately after dwell",
                ),
                safetyWarnings = "Avoid blasting weathered mortar; " +
                    "SH will not remove white salt efflorescence.",
                isLiveAi = false,
            )
        }
    }

    private fun loadScaledBitmap(uri: Uri): Bitmap? = runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        appContext.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        }
        var sampleSize = 1
        while (
            bounds.outWidth / sampleSize > MAX_BITMAP_DIM ||
            bounds.outHeight / sampleSize > MAX_BITMAP_DIM
        ) {
            sampleSize *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        appContext.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, opts)
        }
    }.getOrNull()

    private fun detectWarmRustTint(bitmap: Bitmap): Boolean {
        val stepX = (bitmap.width / 8).coerceAtLeast(1)
        val stepY = (bitmap.height / 8).coerceAtLeast(1)
        var warmSamples = 0
        var totalSamples = 0
        var y = 0
        while (y < bitmap.height) {
            var x = 0
            while (x < bitmap.width) {
                val pixel = bitmap.getPixel(x, y)
                val r = (pixel shr 16) and 0xFF
                val g = (pixel shr 8) and 0xFF
                val b = pixel and 0xFF
                if (r > g + 35 && r > b + 50) {
                    warmSamples++
                }
                totalSamples++
                x += stepX
            }
            y += stepY
        }
        return totalSamples > 0 && warmSamples > totalSamples * 0.18
    }

    private fun extractJsonObject(raw: String): String? {
        val start = raw.indexOf('{')
        val end = raw.lastIndexOf('}')
        if (start < 0 || end <= start) return null
        return raw.substring(start, end + 1)
    }

    private companion object {
        const val MODEL_NAME = "gemini-2.5-flash"
        const val MAX_BITMAP_DIM = 1024
    }
}
