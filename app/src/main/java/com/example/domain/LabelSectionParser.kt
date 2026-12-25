package com.example.domain

import com.example.domain.model.LabelCategory
import com.example.domain.model.LabelSection
import com.example.domain.model.LabelSectionType
import com.example.domain.model.OcrLineResult
import java.util.Locale

/**
 * Deterministic, hallucination-free label organizer.
 *
 * Groups ONLY verbatim OCR-extracted lines into understandable sections
 * (Product Name, Warnings, Dosage/Usage, Expiry/Storage, Ingredients, Nutrition, Other).
 * Never invents missing words, corrects dosages, or interprets medical advice.
 */
object LabelSectionParser {

    const val LOW_CONFIDENCE_THRESHOLD = 0.65f

    private val explicitHeaderPrefixes = listOf(
        "warning", "caution", "danger", "alert", "precaution",
        "dosage", "dose:", "directions", "how to use", "usage:",
        "expiry", "exp:", "exp.", "best before", "use by", "mfg:", "mfd:",
        "ingredients", "composition", "nutrition", "nutritional",
        "चेतावनी", "सावधानी", "खुराक", "उपयोग", "सामग्री", "पोषण",
    )

    private val warningKeywords = listOf(
        "warning", "caution", "keep out of reach", "do not exceed", "avoid",
        "danger", "alert", "allergy", "allergen", "contains", "may cause",
        "consult", "physician", "doctor", "side effect", "overdose", "not recommended",
        "for external use", "pregnancy", "pregnant", "children", "contraindication",
        "precaution", "चेतावनी", "सावधानी", "बच्चों की पहुंच", "डॉक्टर"
    )

    private val dosageKeywords = listOf(
        "dosage", "dose", "direction", "how to use", "take ", "tablet", "capsule",
        "syrup", "ml ", "mg ", "twice", "once daily", "thrice", "after food",
        "before food", "before meal", "after meal", "shake well", "apply",
        "recommended usage", "serving suggestion", "usage", "adults", " खुराक",
        "उपयोग", "सेवन", "खाने के बाद", "भोजन से पहले"
    )

    private val expiryStorageKeywords = listOf(
        "exp", "expiry", "best before", "use by", "mfg", "mfd", "manufactured",
        "batch", "lot", "mrp", "store in", "cool", "dry place", "protect from light",
        "refrigerate", "temperature", "away from sunlight", "tightly closed",
        "समाप्ति", "निर्माण", "ब्याच", "ठंडी", "सूखी जगह"
    )

    private val ingredientKeywords = listOf(
        "ingredient", "composition", "each tablet contains", "each film coated",
        "each 5ml contains", "active ingredient", "excipient", "contains added",
        "artificial", "flavour", "flavor", "preservative", "colour", "color",
        "सामग्री", "घटक", "मिश्रण"
    )

    private val nutritionKeywords = listOf(
        "nutrition", "nutritional", "energy", "kcal", "calorie", "protein",
        "carbohydrate", "sugar", "total fat", "saturated", "trans fat",
        "sodium", "cholesterol", "fiber", "fibre", "vitamin", "calcium", "iron",
        "per 100g", "per serving", "serving size", "पोषण", "ऊर्जा", "प्रोटीन"
    )

    private val medicineIndicators = listOf(
        "mg", "tablet", "capsule", "syrup", "dosage", "dose", "prescription",
        "rx", "pharmacist", "physician", "paracetamol", "ibuprofen", "amoxicillin",
        "antibiotic", "suspension", "ointment", "drops", "ip ", "bp ", "usp",
        "manufactured by", "schedule h", "external use", "दवा", "गोली", "कैप्सूल", "खुराक"
    )

    private val foodIndicators = listOf(
        "nutrition", "kcal", "calorie", "protein", "carbohydrate", "sugar",
        "ingredients", "veg", "non-veg", "fssai", "best before", "serving size",
        "total fat", "sodium", "snack", "biscuit", "flour", "oil", "spices",
        "gluten", "dairy", "milk", "पोषण", "सामग्री", "खाद्य"
    )

    fun parse(lines: List<OcrLineResult>): List<LabelSection> {
        val cleaned = lines
            .map { it.copy(text = it.text.trim()) }
            .filter { it.text.isNotBlank() }

        if (cleaned.isEmpty()) return emptyList()

        val grouped = linkedMapOf<LabelSectionType, MutableList<OcrLineResult>>()
        var currentActiveSection: LabelSectionType? = null

        cleaned.forEachIndexed { index, line ->
            val lower = line.text.lowercase(Locale.ROOT)
            val matchedType = classifyLine(lower)

            val startsWithExplicitHeader = explicitHeaderPrefixes.any { lower.startsWith(it) }
            val targetType = when {
                index == 0 && line.text.length <= 64 && !startsWithExplicitHeader -> {
                    LabelSectionType.TITLE
                }
                matchedType != null -> {
                    currentActiveSection = matchedType
                    matchedType
                }
                currentActiveSection != null && currentActiveSection != LabelSectionType.TITLE -> {
                    currentActiveSection
                }
                else -> LabelSectionType.OTHER
            }

            grouped.getOrPut(targetType) { mutableListOf() }.add(line)
        }

        return grouped.entries
            .sortedBy { it.key.priority }
            .map { (type, sectionLines) ->
                val text = sectionLines.joinToString("\n") { it.text }
                val avgConfidence = if (sectionLines.isNotEmpty()) {
                    sectionLines.map { it.confidence }.average().toFloat()
                } else {
                    1f
                }
                LabelSection(
                    type = type,
                    originalText = text,
                    averageConfidence = avgConfidence,
                    isLowConfidence = avgConfidence < LOW_CONFIDENCE_THRESHOLD,
                )
            }
    }

    fun detectCategory(fullText: String): LabelCategory {
        val lower = fullText.lowercase(Locale.ROOT)
        val medScore = medicineIndicators.count { lower.contains(it) }
        val foodScore = foodIndicators.count { lower.contains(it) }

        return when {
            medScore >= 2 && medScore >= foodScore -> LabelCategory.MEDICINE
            foodScore >= 2 -> LabelCategory.FOOD
            medScore == 1 && foodScore == 0 -> LabelCategory.MEDICINE
            foodScore == 1 && medScore == 0 -> LabelCategory.FOOD
            else -> LabelCategory.GENERAL
        }
    }

    fun extractTitle(sections: List<LabelSection>, fallbackText: String): String {
        val titleSection = sections.firstOrNull { it.type == LabelSectionType.TITLE }
        val candidate = (titleSection?.originalText ?: fallbackText)
            .lineSequence()
            .map { it.trim() }
            .firstOrNull { it.isNotEmpty() }
            ?: "Scanned Label"
        return if (candidate.length > 52) candidate.take(49).trimEnd() + "..." else candidate
    }

    fun containsTeluguScript(text: String): Boolean =
        text.any { it in '\u0C00'..'\u0C7F' }

    fun containsDevanagariScript(text: String): Boolean =
        text.any { it in '\u0900'..'\u097F' }

    private fun classifyLine(lower: String): LabelSectionType? {
        // Explicit section headings take priority over incidental words inside the line
        // (e.g., "Composition: Each tablet contains..." belongs in INGREDIENTS, not DOSAGE/WARNINGS).
        when {
            listOf("warning", "caution", "danger", "alert", "precaution", "चेतावनी", "सावधानी")
                .any { lower.startsWith(it) } -> return LabelSectionType.WARNINGS
            listOf("dosage", "dose:", "directions", "how to use", "usage:", "खुराक", "उपयोग")
                .any { lower.startsWith(it) } -> return LabelSectionType.DOSAGE
            listOf("expiry", "exp:", "exp.", "best before", "use by", "mfg:", "mfd:", "समाप्ति")
                .any { lower.startsWith(it) } -> return LabelSectionType.EXPIRY_STORAGE
            listOf("ingredients", "ingredient:", "composition", "सामग्री")
                .any { lower.startsWith(it) } -> return LabelSectionType.INGREDIENTS
            listOf("nutrition", "nutritional", "पोषण")
                .any { lower.startsWith(it) } -> return LabelSectionType.NUTRITION
        }
        return when {
            warningKeywords.any { lower.contains(it) } -> LabelSectionType.WARNINGS
            dosageKeywords.any { lower.contains(it) } -> LabelSectionType.DOSAGE
            expiryStorageKeywords.any { lower.contains(it) } -> LabelSectionType.EXPIRY_STORAGE
            ingredientKeywords.any { lower.contains(it) } -> LabelSectionType.INGREDIENTS
            nutritionKeywords.any { lower.contains(it) } -> LabelSectionType.NUTRITION
            else -> null
        }
    }
}
