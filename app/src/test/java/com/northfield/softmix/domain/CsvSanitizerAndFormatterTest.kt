package com.northfield.softmix.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CsvSanitizerAndFormatterTest {

    @Test
    fun `escapes spreadsheet formula injection prefixes`() {
        assertEquals("'=CMD()", CsvSanitizer.escapeCell("=CMD()"))
        assertEquals("'+123", CsvSanitizer.escapeCell("+123"))
        assertEquals("'-99", CsvSanitizer.escapeCell("-99"))
        assertEquals("'@SUM(A1)", CsvSanitizer.escapeCell("@SUM(A1)"))
        assertTrue(CsvSanitizer.escapeCell("\t=1+1").startsWith("'"))
        assertTrue(CsvSanitizer.escapeCell(" =1+1").startsWith("'"))
    }

    @Test
    fun `quotes cells with commas and embedded quotes`() {
        val escaped = CsvSanitizer.escapeCell("Oakridge, \"North\" Lot")
        assertEquals("\"Oakridge, \"\"North\"\" Lot\"", escaped)
    }

    @Test
    fun `formats sms summary with three tiers`() {
        val bid = BidEstimatorEngine.calculate(AreaBidInput(clientLabel = "42 Elm Ave"))
        val sms = QuoteFormatter.formatSmsSummary(
            companyName = "Northfield Wash",
            clientLabel = "42 Elm Ave",
            surfaceLabel = "Concrete",
            tierLabel = "Good",
            bid = bid,
            targetShPercent = 3.0,
        )
        assertTrue(sms.contains("Northfield Wash"))
        assertTrue(sms.contains("42 Elm Ave"))
        assertTrue(sms.contains("Good:"))
        assertTrue(sms.contains("Better:"))
        assertTrue(sms.contains("Best:"))
    }
}
