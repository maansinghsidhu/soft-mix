package com.northfield.softmix.domain

object CsvSanitizer {

    const val MAX_IMPORT_BYTES: Int = 512_000
    const val MAX_IMPORT_ROWS: Int = 500

    private val DANGEROUS_PREFIXES = setOf('=', '+', '-', '@', '\t', '\r')

    fun escapeCell(raw: String): String {
        val trimmedStart = raw.trimStart()
        val firstChar: Char? = trimmedStart.firstOrNull()
        val neutralized = if (firstChar != null && firstChar in DANGEROUS_PREFIXES) {
            "'$raw"
        } else if (raw.firstOrNull() in DANGEROUS_PREFIXES) {
            "'$raw"
        } else {
            raw
        }
        val needsQuoting = neutralized.contains(',') ||
            neutralized.contains('"') ||
            neutralized.contains('\n') ||
            neutralized.contains('\r')
        return if (needsQuoting) {
            "\"${neutralized.replace("\"", "\"\"")}\""
        } else {
            neutralized
        }
    }

    fun formatRow(cells: List<String>): String = cells.joinToString(",") { escapeCell(it) }
}
