package com.example

import com.example.domain.LabelSectionParser
import com.example.domain.model.LabelCategory
import com.example.domain.model.LabelSectionType
import com.example.domain.model.OcrLineResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LabelSectionParserTest {

    @Test
    fun `parses medicine label into structured verbatim sections`() {
        val lines = listOf(
            OcrLineResult("Paracetamol Tablets IP 500mg", 0.94f, "en"),
            OcrLineResult("Dosage: Take 1 tablet twice daily after food", 0.91f, "en"),
            OcrLineResult("Warning: Keep out of reach of children", 0.88f, "en"),
            OcrLineResult("Do not exceed stated dose", 0.86f, "en"),
            OcrLineResult("Expiry: 11/2028 Store in a cool dry place", 0.92f, "en"),
            OcrLineResult("Composition: Each tablet contains Paracetamol 500mg", 0.90f, "en"),
        )

        val sections = LabelSectionParser.parse(lines)

        assertEquals(LabelSectionType.TITLE, sections[0].type)
        assertTrue(sections[0].originalText.contains("Paracetamol"))

        val warnings = sections.first { it.type == LabelSectionType.WARNINGS }
        assertTrue(warnings.originalText.contains("Keep out of reach of children"))
        assertTrue(warnings.originalText.contains("Do not exceed stated dose"))
        assertFalse(warnings.isLowConfidence)

        val dosage = sections.first { it.type == LabelSectionType.DOSAGE }
        assertTrue(dosage.originalText.contains("twice daily after food"))

        val expiry = sections.first { it.type == LabelSectionType.EXPIRY_STORAGE }
        assertTrue(expiry.originalText.contains("11/2028"))

        val ingredients = sections.first { it.type == LabelSectionType.INGREDIENTS }
        assertTrue(ingredients.originalText.contains("500mg"))
    }

    @Test
    fun `flags low confidence section honestly`() {
        val lines = listOf(
            OcrLineResult("Dosage: Take 2* ml", 0.42f, "en"),
        )

        val sections = LabelSectionParser.parse(lines)
        assertEquals(1, sections.size)
        assertTrue(sections.first().isLowConfidence)
        assertEquals("Dosage: Take 2* ml", sections.first().originalText)
    }

    @Test
    fun `detects medicine and food categories accurately`() {
        assertEquals(
            LabelCategory.MEDICINE,
            LabelSectionParser.detectCategory("Paracetamol 500mg Tablet IP Dosage: twice daily")
        )
        assertEquals(
            LabelCategory.FOOD,
            LabelSectionParser.detectCategory("Nutrition Facts Energy 420 kcal Protein 8g Ingredients: Wheat flour")
        )
        assertEquals(
            LabelCategory.GENERAL,
            LabelSectionParser.detectCategory("Thank you for visiting our store")
        )
    }

    @Test
    fun `detects Telugu and Devanagari scripts`() {
        assertTrue(LabelSectionParser.containsTeluguScript("మందుల లేబుల్"))
        assertFalse(LabelSectionParser.containsTeluguScript("Paracetamol 500mg"))
        assertTrue(LabelSectionParser.containsDevanagariScript("सावधानी: बच्चों से दूर रखें"))
        assertFalse(LabelSectionParser.containsDevanagariScript("Keep cool"))
    }

    @Test
    fun `returns empty list for blank input`() {
        assertTrue(LabelSectionParser.parse(emptyList()).isEmpty())
        assertTrue(
            LabelSectionParser.parse(
                listOf(OcrLineResult("   ", 0.9f, "en"))
            ).isEmpty()
        )
    }
}
