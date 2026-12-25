package com.example.ml

import com.example.domain.LabelSectionParser
import com.example.domain.awaitResult
import com.example.domain.model.SupportedLanguage
import com.google.mlkit.nl.languageid.LanguageIdentification
import com.google.mlkit.nl.languageid.LanguageIdentificationOptions

/**
 * On-device ML Kit Language Identification service.
 * Determines whether OCR text is English, Hindi, or Telugu with no network access.
 */
class LanguageIdentifierService {

    private val identifier by lazy {
        LanguageIdentification.getClient(
            LanguageIdentificationOptions.Builder()
                .setConfidenceThreshold(0.45f)
                .build()
        )
    }

    suspend fun identifyLanguageCode(text: String): String {
        val sample = text.trim().take(600)
        if (sample.isEmpty()) return SupportedLanguage.ENGLISH.code

        // Script check handles short packaging labels reliably even when ML Kit returns "und"
        if (LabelSectionParser.containsTeluguScript(sample)) return SupportedLanguage.TELUGU.code
        if (LabelSectionParser.containsDevanagariScript(sample)) return SupportedLanguage.HINDI.code

        return try {
            val code = identifier.identifyLanguage(sample).awaitResult()
            if (code.isBlank() || code == "und") {
                SupportedLanguage.ENGLISH.code
            } else {
                code.lowercase().substringBefore("-")
            }
        } catch (_: Exception) {
            SupportedLanguage.ENGLISH.code
        }
    }

    fun close() {
        runCatching { identifier.close() }
    }
}
