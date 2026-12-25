package com.example.domain.model

import java.util.Locale

enum class SupportedLanguage(
    val code: String,
    val displayName: String,
    val nativeName: String,
    val ttsLocale: Locale,
    val approxModelSizeMb: Int,
) {
    ENGLISH(
        code = "en",
        displayName = "English",
        nativeName = "English",
        ttsLocale = Locale.forLanguageTag("en-IN"),
        approxModelSizeMb = 30,
    ),
    TELUGU(
        code = "te",
        displayName = "Telugu",
        nativeName = "తెలుగు",
        ttsLocale = Locale.forLanguageTag("te-IN"),
        approxModelSizeMb = 32,
    ),
    HINDI(
        code = "hi",
        displayName = "Hindi",
        nativeName = "हिन्दी",
        ttsLocale = Locale.forLanguageTag("hi-IN"),
        approxModelSizeMb = 30,
    );

    companion object {
        fun fromCode(code: String?): SupportedLanguage {
            val normalized = code?.lowercase(Locale.ROOT)?.substringBefore("-")
            return entries.firstOrNull { it.code == normalized } ?: ENGLISH
        }
    }
}

enum class TargetLanguage(val language: SupportedLanguage) {
    TELUGU(SupportedLanguage.TELUGU),
    HINDI(SupportedLanguage.HINDI);

    companion object {
        fun fromCode(code: String): TargetLanguage =
            entries.firstOrNull { it.language.code == code } ?: TELUGU
    }
}

enum class UiLanguage(val code: String, val nativeLabel: String, val englishLabel: String) {
    ENGLISH("en", "English", "English"),
    TELUGU("te", "తెలుగు", "Telugu"),
    HINDI("hi", "हिन्दी", "Hindi");

    companion object {
        fun fromCode(code: String): UiLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

enum class OcrScript(val id: String, val shortLabel: String, val description: String) {
    AUTO("auto", "Auto", "English first, Hindi fallback"),
    LATIN("latin", "English", "Latin script OCR"),
    DEVANAGARI("devanagari", "हिन्दी", "Devanagari script OCR");

    companion object {
        fun fromId(id: String): OcrScript =
            entries.firstOrNull { it.id == id } ?: AUTO
    }
}

enum class LabelCategory(val id: String, val label: String) {
    MEDICINE("medicine", "Medicine"),
    FOOD("food", "Food"),
    GENERAL("general", "General");

    companion object {
        fun fromId(id: String): LabelCategory =
            entries.firstOrNull { it.id == id } ?: GENERAL
    }
}

enum class LabelSectionType(val id: String, val priority: Int) {
    TITLE("title", 0),
    WARNINGS("warnings", 1),
    DOSAGE("dosage", 2),
    EXPIRY_STORAGE("expiry_storage", 3),
    INGREDIENTS("ingredients", 4),
    NUTRITION("nutrition", 5),
    OTHER("other", 6);

    companion object {
        fun fromId(id: String): LabelSectionType =
            entries.firstOrNull { it.id == id } ?: OTHER
    }
}

data class LabelSection(
    val type: LabelSectionType,
    val originalText: String,
    val translatedText: String = "",
    val averageConfidence: Float = 1f,
    val isLowConfidence: Boolean = false,
)

enum class ImageIssue {
    LOW_LIGHT,
    HIGH_GLARE,
    BLURRY,
}

data class ImageQualityReport(
    val brightness: Float,
    val glareRatio: Float,
    val sharpnessScore: Float,
    val issues: List<ImageIssue>,
) {
    val isUsable: Boolean get() = issues.isEmpty()
}

data class OcrLineResult(
    val text: String,
    val confidence: Float,
    val recognizedLanguage: String,
)

data class OcrExtractionResult(
    val fullText: String,
    val lines: List<OcrLineResult>,
    val averageConfidence: Float,
    val scriptUsed: OcrScript,
    val processingTimeMs: Long,
    val hasLowConfidenceLines: Boolean,
    val containsTeluguCharacters: Boolean = false,
)

enum class ModelPackState {
    UNKNOWN,
    NOT_DOWNLOADED,
    DOWNLOADING,
    READY,
    ERROR,
}

data class ModelPackInfo(
    val language: SupportedLanguage,
    val state: ModelPackState,
    val errorMessage: String? = null,
)

enum class TtsAvailability {
    CHECKING,
    AVAILABLE,
    MISSING_VOICE_DATA,
    NOT_SUPPORTED,
    ENGINE_ERROR,
}

data class TtsLanguageStatus(
    val language: SupportedLanguage,
    val availability: TtsAvailability,
)

sealed interface TranslationOutcome {
    data class Success(
        val translatedFullText: String,
        val translatedSections: List<LabelSection>,
        val durationMs: Long,
    ) : TranslationOutcome

    data class ModelMissing(
        val requiredLanguages: List<SupportedLanguage>,
    ) : TranslationOutcome

    data class SameLanguage(
        val language: SupportedLanguage,
    ) : TranslationOutcome

    data class Error(
        val message: String,
    ) : TranslationOutcome
}

data class ScanRecord(
    val id: Long = 0,
    val title: String,
    val originalText: String,
    val translatedText: String,
    val detectedLanguageCode: String,
    val targetLanguageCode: String,
    val category: LabelCategory,
    val sections: List<LabelSection>,
    val averageConfidence: Float,
    val isLowConfidence: Boolean,
    val isBookmarked: Boolean,
    val timestampMs: Long,
    val translationAvailable: Boolean,
)

enum class ScanPipelinePhase {
    IDLE,
    ANALYZING_IMAGE,
    RUNNING_OCR,
    IDENTIFYING_LANGUAGE,
    TRANSLATING,
}
