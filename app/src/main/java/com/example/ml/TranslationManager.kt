package com.example.ml

import android.os.SystemClock
import com.example.domain.awaitResult
import com.example.domain.model.LabelSection
import com.example.domain.model.ModelPackInfo
import com.example.domain.model.ModelPackState
import com.example.domain.model.SupportedLanguage
import com.example.domain.model.TranslationOutcome
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.TranslateRemoteModel
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

/**
 * Manages real ML Kit on-device translation models (English, Telugu, Hindi).
 *
 * Strictly offline-first:
 * - Never fabricates translations when a model pack is missing.
 * - Explicitly reports which language packs must be downloaded.
 * - Supports opt-in download (with Wi-Fi-only toggle) and deletion of packs.
 */
class TranslationManager {

    private val modelManager: RemoteModelManager by lazy { RemoteModelManager.getInstance() }
    private val translatorCache = mutableMapOf<Pair<String, String>, Translator>()

    private val _modelPacks = MutableStateFlow(
        SupportedLanguage.entries.map { ModelPackInfo(it, ModelPackState.UNKNOWN) }
    )
    val modelPacks: StateFlow<List<ModelPackInfo>> = _modelPacks.asStateFlow()

    suspend fun refreshModelStatuses() = withContext(Dispatchers.IO) {
        try {
            val downloaded = modelManager
                .getDownloadedModels(TranslateRemoteModel::class.java)
                .awaitResult()
                .map { it.language }
                .toSet()

            _modelPacks.update { current ->
                current.map { info ->
                    if (info.state == ModelPackState.DOWNLOADING) {
                        info
                    } else {
                        val mlKitCode = info.language.toMlKitCode()
                        val state = if (downloaded.contains(mlKitCode)) {
                            ModelPackState.READY
                        } else {
                            ModelPackState.NOT_DOWNLOADED
                        }
                        info.copy(state = state, errorMessage = null)
                    }
                }
            }
        } catch (e: Exception) {
            _modelPacks.update { current ->
                current.map { info ->
                    if (info.state == ModelPackState.UNKNOWN) {
                        info.copy(state = ModelPackState.NOT_DOWNLOADED, errorMessage = e.localizedMessage)
                    } else {
                        info
                    }
                }
            }
        }
    }

    suspend fun downloadLanguagePack(
        language: SupportedLanguage,
        requireWifi: Boolean,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        updatePackState(language, ModelPackState.DOWNLOADING, null)
        try {
            val model = TranslateRemoteModel.Builder(language.toMlKitCode()).build()
            val conditionsBuilder = DownloadConditions.Builder()
            if (requireWifi) {
                conditionsBuilder.requireWifi()
            }
            modelManager.download(model, conditionsBuilder.build()).awaitResult()
            updatePackState(language, ModelPackState.READY, null)
            Result.success(Unit)
        } catch (e: Exception) {
            val message = e.localizedMessage ?: "Download failed. Check connection and storage."
            updatePackState(language, ModelPackState.ERROR, message)
            Result.failure(e)
        }
    }

    suspend fun deleteLanguagePack(language: SupportedLanguage): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                // Close any cached translator using this language before removing
                val keysToRemove = translatorCache.keys.filter {
                    it.first == language.code || it.second == language.code
                }
                keysToRemove.forEach { key ->
                    translatorCache.remove(key)?.close()
                }
                val model = TranslateRemoteModel.Builder(language.toMlKitCode()).build()
                modelManager.deleteDownloadedModel(model).awaitResult()
                updatePackState(language, ModelPackState.NOT_DOWNLOADED, null)
                Result.success(Unit)
            } catch (e: Exception) {
                updatePackState(language, ModelPackState.ERROR, e.localizedMessage)
                Result.failure(e)
            }
        }

    suspend fun translateSections(
        sections: List<LabelSection>,
        sourceLanguage: SupportedLanguage,
        targetLanguage: SupportedLanguage,
    ): TranslationOutcome = withContext(Dispatchers.IO) {
        if (sourceLanguage == targetLanguage) {
            return@withContext TranslationOutcome.SameLanguage(targetLanguage)
        }

        // Verify required models are already downloaded before translating offline
        refreshModelStatuses()
        val required = listOf(sourceLanguage, targetLanguage).distinct()
        val missing = required.filter { lang ->
            _modelPacks.value.firstOrNull { it.language == lang }?.state != ModelPackState.READY
        }
        if (missing.isNotEmpty()) {
            return@withContext TranslationOutcome.ModelMissing(missing)
        }

        val startMs = SystemClock.elapsedRealtime()
        try {
            val translator = getOrCreateTranslator(sourceLanguage, targetLanguage)
            val translatedSections = sections.map { section ->
                val translatedLines = section.originalText
                    .lines()
                    .map { line ->
                        val trimmed = line.trim()
                        if (trimmed.isEmpty()) "" else translator.translate(trimmed).awaitResult()
                    }
                    .joinToString("\n")
                section.copy(translatedText = translatedLines)
            }
            val fullTranslated = translatedSections
                .joinToString("\n\n") { it.translatedText }
                .trim()

            TranslationOutcome.Success(
                translatedFullText = fullTranslated,
                translatedSections = translatedSections,
                durationMs = SystemClock.elapsedRealtime() - startMs,
            )
        } catch (e: Exception) {
            TranslationOutcome.Error(
                e.localizedMessage ?: "Translation failed. Please ensure offline language packs are ready."
            )
        }
    }

    private fun getOrCreateTranslator(
        source: SupportedLanguage,
        target: SupportedLanguage,
    ): Translator {
        val key = source.code to target.code
        return translatorCache.getOrPut(key) {
            val options = TranslatorOptions.Builder()
                .setSourceLanguage(source.toMlKitCode())
                .setTargetLanguage(target.toMlKitCode())
                .build()
            Translation.getClient(options)
        }
    }

    private fun updatePackState(
        language: SupportedLanguage,
        state: ModelPackState,
        error: String?,
    ) {
        _modelPacks.update { list ->
            list.map { info ->
                if (info.language == language) {
                    info.copy(state = state, errorMessage = error)
                } else {
                    info
                }
            }
        }
    }

    private fun SupportedLanguage.toMlKitCode(): String = when (this) {
        SupportedLanguage.ENGLISH -> TranslateLanguage.ENGLISH
        SupportedLanguage.TELUGU -> TranslateLanguage.TELUGU
        SupportedLanguage.HINDI -> TranslateLanguage.HINDI
    }

    fun close() {
        translatorCache.values.forEach { runCatching { it.close() } }
        translatorCache.clear()
    }
}
