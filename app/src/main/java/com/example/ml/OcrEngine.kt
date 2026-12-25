package com.example.ml

import android.graphics.Bitmap
import android.os.SystemClock
import com.example.domain.LabelSectionParser
import com.example.domain.awaitResult
import com.example.domain.model.OcrExtractionResult
import com.example.domain.model.OcrLineResult
import com.example.domain.model.OcrScript
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * On-device ML Kit Text Recognition v2 engine supporting Latin (English)
 * and Devanagari (Hindi) scripts completely offline.
 *
 * Telugu script OCR is transparently noted as a future Tesseract fallback
 * because ML Kit v2 does not currently ship a Telugu script recognizer.
 */
class OcrEngine {

    private val latinRecognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    private val devanagariRecognizer by lazy {
        TextRecognition.getClient(DevanagariTextRecognizerOptions.Builder().build())
    }

    suspend fun recognize(
        bitmap: Bitmap,
        requestedScript: OcrScript = OcrScript.AUTO,
    ): OcrExtractionResult = withContext(Dispatchers.Default) {
        val startMs = SystemClock.elapsedRealtime()
        val inputImage = InputImage.fromBitmap(bitmap, 0)

        when (requestedScript) {
            OcrScript.LATIN -> {
                val result = latinRecognizer.process(inputImage).awaitResult()
                buildExtraction(result, OcrScript.LATIN, SystemClock.elapsedRealtime() - startMs)
            }

            OcrScript.DEVANAGARI -> {
                val result = devanagariRecognizer.process(inputImage).awaitResult()
                buildExtraction(result, OcrScript.DEVANAGARI, SystemClock.elapsedRealtime() - startMs)
            }

            OcrScript.AUTO -> {
                val latinResult = latinRecognizer.process(inputImage).awaitResult()
                val latinExtraction = buildExtraction(
                    latinResult,
                    OcrScript.LATIN,
                    SystemClock.elapsedRealtime() - startMs,
                )

                // If Latin OCR found very little text or weak confidence, try Devanagari as fallback
                val shouldTryDevanagari = latinExtraction.fullText.trim().length < 16 ||
                    latinExtraction.averageConfidence < 0.55f

                if (!shouldTryDevanagari) {
                    return@withContext latinExtraction
                }

                val devanagariResult = devanagariRecognizer.process(inputImage).awaitResult()
                val devanagariExtraction = buildExtraction(
                    devanagariResult,
                    OcrScript.DEVANAGARI,
                    SystemClock.elapsedRealtime() - startMs,
                )

                val devanagariHasHindi = LabelSectionParser.containsDevanagariScript(devanagariExtraction.fullText)
                if (devanagariHasHindi && devanagariExtraction.fullText.length >= latinExtraction.fullText.length * 0.6f) {
                    devanagariExtraction
                } else if (devanagariExtraction.fullText.length > latinExtraction.fullText.length + 12) {
                    devanagariExtraction
                } else {
                    latinExtraction.copy(processingTimeMs = SystemClock.elapsedRealtime() - startMs)
                }
            }
        }
    }

    private fun buildExtraction(
        visionText: Text,
        scriptUsed: OcrScript,
        elapsedMs: Long,
    ): OcrExtractionResult {
        val lines = mutableListOf<OcrLineResult>()
        for (block in visionText.textBlocks) {
            for (line in block.lines) {
                val rawText = line.text.trim()
                if (rawText.isEmpty()) continue
                val lineConfidence = line.confidence
                    ?: line.elements
                        .mapNotNull { it.confidence }
                        .takeIf { it.isNotEmpty() }
                        ?.average()
                        ?.toFloat()
                    ?: 0.78f
                lines.add(
                    OcrLineResult(
                        text = rawText,
                        confidence = lineConfidence.coerceIn(0f, 1f),
                        recognizedLanguage = line.recognizedLanguage,
                    )
                )
            }
        }

        val fullText = lines.joinToString("\n") { it.text }.ifBlank { visionText.text.trim() }
        val averageConfidence = if (lines.isNotEmpty()) {
            lines.map { it.confidence }.average().toFloat()
        } else {
            0f
        }
        val hasLowConfidence = lines.any { it.confidence < LabelSectionParser.LOW_CONFIDENCE_THRESHOLD }

        return OcrExtractionResult(
            fullText = fullText,
            lines = lines,
            averageConfidence = averageConfidence,
            scriptUsed = scriptUsed,
            processingTimeMs = elapsedMs,
            hasLowConfidenceLines = hasLowConfidence,
            containsTeluguCharacters = LabelSectionParser.containsTeluguScript(fullText),
        )
    }

    fun close() {
        runCatching { latinRecognizer.close() }
        runCatching { devanagariRecognizer.close() }
    }
}
