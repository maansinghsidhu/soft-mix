package com.northfield.softmix.domain

import java.util.Locale

object QuoteFormatter {

    fun formatSmsSummary(
        companyName: String,
        clientLabel: String,
        surfaceLabel: String,
        tierLabel: String,
        bid: AreaBidResult,
        targetShPercent: Double,
    ): String {
        val header = if (companyName.isNotBlank()) companyName else "SoftMix"
        val clientLine = if (clientLabel.isNotBlank()) "Client: $clientLabel\n" else ""
        return buildString {
            appendLine("$header — Exterior Wash Estimate")
            if (clientLine.isNotEmpty()) append(clientLine)
            appendLine("Surface: $surfaceLabel (${formatNum(bid.effectiveSqFt)} sq ft)")
            appendLine("Package: $tierLabel — ${formatUsd(bid.selectedPriceUsd)}")
            appendLine("Target Mix: ${formatNum(targetShPercent)}% SH (${formatNum(bid.mixGallonsNeeded)} gal mix)")
            val good = formatUsd(bid.goodPriceUsd)
            val better = formatUsd(bid.betterPriceUsd)
            val best = formatUsd(bid.bestPriceUsd)
            appendLine("Good: $good | Better: $better | Best: $best")
        }.trim()
    }

    fun buildCsv(rows: List<List<String>>, header: List<String>): String {
        val sb = StringBuilder()
        sb.appendLine(CsvSanitizer.formatRow(header))
        rows.take(CsvSanitizer.MAX_IMPORT_ROWS).forEach { row ->
            sb.appendLine(CsvSanitizer.formatRow(row))
        }
        return sb.toString()
    }

    fun formatUsd(amount: Double): String = String.format(Locale.US, "$%.2f", amount)

    fun formatNum(value: Double): String = String.format(Locale.US, "%.2f", value)
}
