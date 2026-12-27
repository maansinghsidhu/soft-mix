package com.northfield.softmix.data.export

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.northfield.softmix.data.local.RigPresetEntity
import com.northfield.softmix.data.local.WashQuoteEntity
import com.northfield.softmix.domain.AreaBidResult
import com.northfield.softmix.domain.CsvSanitizer
import com.northfield.softmix.domain.QuoteFormatter
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class SoftMixBackupBundle(
    val version: Int = 1,
    val exportedAtEpochMs: Long = System.currentTimeMillis(),
    val presets: List<RigPresetEntity> = emptyList(),
    val quotes: List<WashQuoteEntity> = emptyList(),
)

private class PdfPaints {
    val headerBg = Paint().apply { color = Color.rgb(11, 21, 30) }
    val accent = Paint().apply { color = Color.rgb(2, 132, 199) }
    val lime = Paint().apply { color = Color.rgb(132, 204, 22) }
    val title = Paint().apply {
        color = Color.WHITE
        textSize = 22f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
    }
    val subtitle = Paint().apply {
        color = Color.rgb(203, 231, 249)
        textSize = 11f
        isAntiAlias = true
    }
    val section = Paint().apply {
        color = Color.rgb(3, 105, 161)
        textSize = 14f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
    }
    val body = Paint().apply {
        color = Color.rgb(11, 21, 30)
        textSize = 12f
        isAntiAlias = true
    }
    val mono = Paint().apply {
        color = Color.rgb(11, 21, 30)
        textSize = 12f
        typeface = Typeface.MONOSPACE
        isAntiAlias = true
    }
}

class QuotePdfExporter(
    private val context: Context,
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    suspend fun generateQuotePdf(
        companyName: String,
        companyPhone: String,
        clientLabel: String,
        surfaceLabel: String,
        pitchLabel: String,
        targetShPercent: Double,
        bid: AreaBidResult,
    ): File = withContext(Dispatchers.IO) {
        val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportsDir, "softmix_quote_${System.currentTimeMillis()}.pdf")
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(612, 792, 1).create()
        val page = document.startPage(pageInfo)
        val paints = PdfPaints()

        drawHeader(page.canvas, paints, companyName, companyPhone)
        drawScopeAndTiers(
            canvas = page.canvas,
            paints = paints,
            clientLabel = clientLabel,
            surfaceLabel = surfaceLabel,
            pitchLabel = pitchLabel,
            targetShPercent = targetShPercent,
            bid = bid,
        )

        document.finishPage(page)
        FileOutputStream(file).use { out -> document.writeTo(out) }
        document.close()
        file
    }

    private fun drawHeader(
        canvas: Canvas,
        paints: PdfPaints,
        companyName: String,
        companyPhone: String,
    ) {
        canvas.drawRect(0f, 0f, 612f, 96f, paints.headerBg)
        canvas.drawRect(0f, 92f, 612f, 96f, paints.lime)
        val safeCompany = companyName.ifBlank { "SoftMix Exterior Wash" }
        canvas.drawText(safeCompany, 40f, 44f, paints.title)
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val contactLine = listOfNotNull(
            companyPhone.takeIf { it.isNotBlank() },
            "Estimate Date: $dateStr",
        ).joinToString("  |  ")
        canvas.drawText(contactLine, 40f, 68f, paints.subtitle)
    }

    private fun drawScopeAndTiers(
        canvas: Canvas,
        paints: PdfPaints,
        clientLabel: String,
        surfaceLabel: String,
        pitchLabel: String,
        targetShPercent: Double,
        bid: AreaBidResult,
    ) {
        var y = 132f
        canvas.drawText("PROPERTY & SURFACE SCOPE", 40f, y, paints.section)
        y += 22f
        val safeClient = clientLabel.ifBlank { "Residential Exterior" }
        canvas.drawText("Client / Property: $safeClient", 40f, y, paints.body)
        y += 18f
        canvas.drawText("Surface: $surfaceLabel ($pitchLabel pitch/elevation)", 40f, y, paints.body)
        y += 18f
        val areaTxt = QuoteFormatter.formatNum(bid.effectiveSqFt)
        val shTxt = QuoteFormatter.formatNum(targetShPercent)
        canvas.drawText("Effective Area: $areaTxt sq ft  |  Mix Target: $shTxt% SH", 40f, y, paints.mono)

        y += 36f
        canvas.drawText("GOOD / BETTER / BEST PACKAGES", 40f, y, paints.section)
        y += 20f
        drawTierRow(
            canvas,
            y,
            "GOOD — Standard Soft-Wash & Rinse",
            QuoteFormatter.formatUsd(bid.goodPriceUsd),
            paints,
            false,
        )
        y += 54f
        drawTierRow(
            canvas,
            y,
            "BETTER — Wash + Post-Treat & Glass Rinse",
            QuoteFormatter.formatUsd(bid.betterPriceUsd),
            paints,
            false,
        )
        y += 54f
        drawTierRow(
            canvas,
            y,
            "BEST — Full Restore + Rust/Oil Spot & Seal Prep",
            QuoteFormatter.formatUsd(bid.bestPriceUsd),
            paints,
            true,
        )

        y += 72f
        canvas.drawText("TERMS & LANDSCAPE PROTECTION", 40f, y, paints.section)
        y += 20f
        canvas.drawText("1. Surrounding plants are pre-watered and post-rinsed for safety.", 40f, y, paints.body)
        y += 18f
        canvas.drawText(
            "2. Estimate valid for 30 days. Water spigot access required on site.",
            40f,
            y,
            paints.body,
        )
    }

    private fun drawTierRow(
        canvas: Canvas,
        y: Float,
        label: String,
        price: String,
        paints: PdfPaints,
        highlight: Boolean,
    ) {
        val bar = if (highlight) paints.lime else paints.accent
        canvas.drawRect(40f, y, 46f, y + 36f, bar)
        canvas.drawText(label, 56f, y + 16f, paints.body)
        canvas.drawText(price, 56f, y + 34f, paints.mono)
    }

    suspend fun writeCsvExport(quotes: List<WashQuoteEntity>): File = withContext(Dispatchers.IO) {
        val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportsDir, "softmix_quotes_${System.currentTimeMillis()}.csv")
        val header = listOf(
            "Client",
            "Surface",
            "SqFt",
            "TargetSH%",
            "Package",
            "PriceUSD",
            "ChemCostUSD",
            "Margin%",
        )
        val rows = quotes.take(CsvSanitizer.MAX_IMPORT_ROWS).map { q ->
            listOf(
                q.clientLabel.ifBlank { "Unnamed" },
                q.surfaceName,
                QuoteFormatter.formatNum(q.effectiveSqFt),
                QuoteFormatter.formatNum(q.targetShPercent),
                q.selectedTierName,
                QuoteFormatter.formatNum(q.selectedPriceUsd),
                QuoteFormatter.formatNum(q.chemicalCostUsd),
                QuoteFormatter.formatNum(q.grossMarginPercent),
            )
        }
        file.writeText(QuoteFormatter.buildCsv(rows, header), Charsets.UTF_8)
        file
    }

    suspend fun writeJsonBackup(
        presets: List<RigPresetEntity>,
        quotes: List<WashQuoteEntity>,
    ): File = withContext(Dispatchers.IO) {
        val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportsDir, "softmix_backup_${System.currentTimeMillis()}.json")
        val bundle = SoftMixBackupBundle(
            presets = presets.take(CsvSanitizer.MAX_IMPORT_ROWS),
            quotes = quotes.take(CsvSanitizer.MAX_IMPORT_ROWS),
        )
        file.writeText(json.encodeToString(bundle), Charsets.UTF_8)
        file
    }

    suspend fun parseJsonBackup(uri: Uri): Result<SoftMixBackupBundle> = withContext(Dispatchers.IO) {
        runCatching {
            val bytes = context.contentResolver.openInputStream(uri)?.use { stream ->
                stream.readBytes()
            } ?: error("Unable to open selected backup file.")
            require(bytes.size <= CsvSanitizer.MAX_IMPORT_BYTES) {
                "Backup exceeds maximum allowed size (${CsvSanitizer.MAX_IMPORT_BYTES} bytes)."
            }
            val parsed = json.decodeFromString<SoftMixBackupBundle>(bytes.toString(Charsets.UTF_8))
            parsed.copy(
                presets = parsed.presets.take(CsvSanitizer.MAX_IMPORT_ROWS),
                quotes = parsed.quotes.take(CsvSanitizer.MAX_IMPORT_ROWS),
            )
        }
    }

    fun shareFileIntent(file: File, mimeType: String, title: String): Intent {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun shareTextIntent(text: String, subject: String): Intent {
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
    }
}
