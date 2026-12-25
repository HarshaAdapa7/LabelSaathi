package com.example.ui.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ScanHistoryRepository
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.di.AppContainer
import com.example.domain.LabelSectionParser
import com.example.domain.model.ImageQualityReport
import com.example.domain.model.LabelCategory
import com.example.domain.model.ModelPackInfo
import com.example.domain.model.ModelPackState
import com.example.domain.model.OcrScript
import com.example.domain.model.ScanPipelinePhase
import com.example.domain.model.ScanRecord
import com.example.domain.model.SupportedLanguage
import com.example.domain.model.TargetLanguage
import com.example.domain.model.TranslationOutcome
import com.example.domain.model.TtsLanguageStatus
import com.example.domain.model.UiLanguage
import com.example.ml.ImageQualityAnalyzer
import com.example.ml.LanguageIdentifierService
import com.example.ml.OcrEngine
import com.example.ml.TextToSpeechManager
import com.example.ml.TranslationManager
import com.example.ui.localization.UiStrings
import com.example.util.ConnectivityObserver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class HistoryFilter {
    ALL,
    SAVED,
    MEDICINE,
    FOOD,
}

data class ScanErrorState(
    val title: String,
    val message: String,
    val qualityReport: ImageQualityReport? = null,
)

data class ActiveScanResultState(
    val record: ScanRecord,
    val qualityReport: ImageQualityReport? = null,
    val missingModels: List<SupportedLanguage> = emptyList(),
    val containsTeluguSourceText: Boolean = false,
    val ocrLatencyMs: Long = 0L,
    val translationLatencyMs: Long = 0L,
    val voiceMissingForTarget: Boolean = false,
    val errorNote: String? = null,
)

data class LabelSaathiUiState(
    val pipelinePhase: ScanPipelinePhase = ScanPipelinePhase.IDLE,
    val activeResult: ActiveScanResultState? = null,
    val scanError: ScanErrorState? = null,
    val historyQuery: String = "",
    val historyFilter: HistoryFilter = HistoryFilter.ALL,
    val snackbarMessage: String? = null,
    val isTranslatingExisting: Boolean = false,
)

class LabelSaathiViewModel(
    private val historyRepository: ScanHistoryRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val ocrEngine: OcrEngine,
    private val languageIdentifier: LanguageIdentifierService,
    private val translationManager: TranslationManager,
    private val ttsManager: TextToSpeechManager,
    private val connectivityObserver: ConnectivityObserver,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LabelSaathiUiState())
    val uiState: StateFlow<LabelSaathiUiState> = _uiState.asStateFlow()

    val preferences: StateFlow<UserPreferences> = preferencesRepository.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserPreferences())

    val historyScans: StateFlow<List<ScanRecord>> = historyRepository.allScans
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val modelPacks: StateFlow<List<ModelPackInfo>> = translationManager.modelPacks
    val ttsStatuses: StateFlow<List<TtsLanguageStatus>> = ttsManager.languageStatuses
    val isSpeaking: StateFlow<Boolean> = ttsManager.isSpeaking
    val isOnline: StateFlow<Boolean> = connectivityObserver.isOnline

    init {
        refreshModelsAndVoices()
    }

    fun refreshModelsAndVoices() {
        viewModelScope.launch {
            translationManager.refreshModelStatuses()
            ttsManager.refreshLanguageAvailability()
        }
    }

    fun clearScanError() {
        _uiState.update { it.copy(scanError = null) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun processBitmap(
        bitmap: Bitmap,
        onNavigateToResult: () -> Unit,
    ) {
        if (_uiState.value.pipelinePhase != ScanPipelinePhase.IDLE) return

        viewModelScope.launch {
            val prefs = preferences.value
            val strings = UiStrings.forLanguage(prefs.uiLanguage)
            var processedBitmap: Bitmap? = null

            try {
                _uiState.update {
                    it.copy(pipelinePhase = ScanPipelinePhase.ANALYZING_IMAGE, scanError = null)
                }

                val qualityReport = withContext(Dispatchers.Default) {
                    ImageQualityAnalyzer.analyze(bitmap)
                }

                val ocrInputBitmap = if (prefs.enhanceContrastBeforeOcr) {
                    withContext(Dispatchers.Default) {
                        ImageQualityAnalyzer.enhanceContrastForOcr(bitmap)
                    }.also { processedBitmap = it }
                } else {
                    bitmap
                }

                _uiState.update { it.copy(pipelinePhase = ScanPipelinePhase.RUNNING_OCR) }

                val extraction = ocrEngine.recognize(ocrInputBitmap, prefs.ocrScript)

                if (extraction.fullText.isBlank()) {
                    _uiState.update {
                        it.copy(
                            pipelinePhase = ScanPipelinePhase.IDLE,
                            scanError = ScanErrorState(
                                title = strings.noTextFoundTitle,
                                message = strings.noTextFoundBody,
                                qualityReport = qualityReport,
                            ),
                        )
                    }
                    return@launch
                }

                _uiState.update { it.copy(pipelinePhase = ScanPipelinePhase.IDENTIFYING_LANGUAGE) }

                val detectedCode = languageIdentifier.identifyLanguageCode(extraction.fullText)
                val sourceLanguage = SupportedLanguage.fromCode(detectedCode)
                val targetLanguage = prefs.targetLanguage.language

                val sections = LabelSectionParser.parse(extraction.lines)
                val category = LabelSectionParser.detectCategory(extraction.fullText)
                val title = LabelSectionParser.extractTitle(sections, extraction.fullText)

                _uiState.update { it.copy(pipelinePhase = ScanPipelinePhase.TRANSLATING) }

                val translationOutcome = translationManager.translateSections(
                    sections = sections,
                    sourceLanguage = sourceLanguage,
                    targetLanguage = targetLanguage,
                )

                val (finalSections, translatedFullText, translationAvailable, missingModels, translationMs, errorNote) =
                    when (translationOutcome) {
                        is TranslationOutcome.Success -> TranslationPack(
                            sections = translationOutcome.translatedSections,
                            fullText = translationOutcome.translatedFullText,
                            available = true,
                            missing = emptyList(),
                            latencyMs = translationOutcome.durationMs,
                            errorNote = null,
                        )
                        is TranslationOutcome.SameLanguage -> TranslationPack(
                            sections = sections.map { it.copy(translatedText = it.originalText) },
                            fullText = extraction.fullText,
                            available = true,
                            missing = emptyList(),
                            latencyMs = 0L,
                            errorNote = null,
                        )
                        is TranslationOutcome.ModelMissing -> TranslationPack(
                            sections = sections,
                            fullText = "",
                            available = false,
                            missing = translationOutcome.requiredLanguages,
                            latencyMs = 0L,
                            errorNote = null,
                        )
                        is TranslationOutcome.Error -> TranslationPack(
                            sections = sections,
                            fullText = "",
                            available = false,
                            missing = emptyList(),
                            latencyMs = 0L,
                            errorNote = translationOutcome.message,
                        )
                    }

                val newRecord = ScanRecord(
                    title = title,
                    originalText = extraction.fullText,
                    translatedText = translatedFullText,
                    detectedLanguageCode = sourceLanguage.code,
                    targetLanguageCode = targetLanguage.code,
                    category = category,
                    sections = finalSections,
                    averageConfidence = extraction.averageConfidence,
                    isLowConfidence = extraction.hasLowConfidenceLines ||
                        extraction.averageConfidence < LabelSectionParser.LOW_CONFIDENCE_THRESHOLD,
                    isBookmarked = false,
                    timestampMs = System.currentTimeMillis(),
                    translationAvailable = translationAvailable,
                )

                val savedId = historyRepository.saveScan(newRecord)
                val persistedRecord = newRecord.copy(id = savedId)

                _uiState.update {
                    it.copy(
                        pipelinePhase = ScanPipelinePhase.IDLE,
                        activeResult = ActiveScanResultState(
                            record = persistedRecord,
                            qualityReport = qualityReport,
                            missingModels = missingModels,
                            containsTeluguSourceText = extraction.containsTeluguCharacters,
                            ocrLatencyMs = extraction.processingTimeMs,
                            translationLatencyMs = translationMs,
                            errorNote = errorNote,
                        ),
                    )
                }

                onNavigateToResult()

                if (prefs.autoSpeakAfterScan && translationAvailable && translatedFullText.isNotBlank()) {
                    speakActiveResult()
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        pipelinePhase = ScanPipelinePhase.IDLE,
                        scanError = ScanErrorState(
                            title = strings.noTextFoundTitle,
                            message = e.localizedMessage ?: strings.noTextFoundBody,
                        ),
                    )
                }
            } finally {
                if (processedBitmap != null && processedBitmap !== bitmap) {
                    processedBitmap?.recycle()
                }
            }
        }
    }

    fun processImageUri(
        context: Context,
        uri: Uri,
        onNavigateToResult: () -> Unit,
    ) {
        viewModelScope.launch {
            val strings = UiStrings.forLanguage(preferences.value.uiLanguage)
            val bitmap = withContext(Dispatchers.IO) {
                runCatching { ImageQualityAnalyzer.decodeUriToBitmap(context, uri) }.getOrNull()
            }
            if (bitmap == null) {
                _uiState.update {
                    it.copy(
                        scanError = ScanErrorState(
                            title = strings.noTextFoundTitle,
                            message = strings.noTextFoundBody,
                        )
                    )
                }
                return@launch
            }
            processBitmap(bitmap, onNavigateToResult)
        }
    }

    fun openHistoryRecord(record: ScanRecord) {
        stopSpeaking()
        _uiState.update {
            it.copy(
                activeResult = ActiveScanResultState(
                    record = record,
                    containsTeluguSourceText = LabelSectionParser.containsTeluguScript(record.originalText),
                )
            )
        }
    }

    fun retranslateActiveResult(newTarget: TargetLanguage) {
        val current = _uiState.value.activeResult ?: return
        viewModelScope.launch {
            preferencesRepository.setTargetLanguage(newTarget)
            _uiState.update { it.copy(isTranslatingExisting = true) }

            val source = SupportedLanguage.fromCode(current.record.detectedLanguageCode)
            val target = newTarget.language
            val outcome = translationManager.translateSections(
                sections = current.record.sections,
                sourceLanguage = source,
                targetLanguage = target,
            )

            val updatedResult = when (outcome) {
                is TranslationOutcome.Success -> {
                    val updatedRecord = current.record.copy(
                        targetLanguageCode = target.code,
                        translatedText = outcome.translatedFullText,
                        sections = outcome.translatedSections,
                        translationAvailable = true,
                    )
                    historyRepository.saveScan(updatedRecord)
                    current.copy(
                        record = updatedRecord,
                        missingModels = emptyList(),
                        translationLatencyMs = outcome.durationMs,
                        errorNote = null,
                        voiceMissingForTarget = false,
                    )
                }
                is TranslationOutcome.SameLanguage -> {
                    val updatedRecord = current.record.copy(
                        targetLanguageCode = target.code,
                        translatedText = current.record.originalText,
                        sections = current.record.sections.map { it.copy(translatedText = it.originalText) },
                        translationAvailable = true,
                    )
                    historyRepository.saveScan(updatedRecord)
                    current.copy(
                        record = updatedRecord,
                        missingModels = emptyList(),
                        errorNote = null,
                    )
                }
                is TranslationOutcome.ModelMissing -> current.copy(
                    missingModels = outcome.requiredLanguages,
                    record = current.record.copy(
                        targetLanguageCode = target.code,
                        translatedText = "",
                        translationAvailable = false,
                    ),
                )
                is TranslationOutcome.Error -> current.copy(
                    errorNote = outcome.message,
                )
            }

            _uiState.update {
                it.copy(
                    activeResult = updatedResult,
                    isTranslatingExisting = false,
                )
            }
        }
    }

    fun downloadMissingModelsAndRetry() {
        val current = _uiState.value.activeResult ?: return
        val missing = current.missingModels
        if (missing.isEmpty()) return

        viewModelScope.launch {
            val requireWifi = preferences.value.wifiOnlyDownloads
            var allSucceeded = true
            for (lang in missing) {
                val res = translationManager.downloadLanguagePack(lang, requireWifi)
                if (res.isFailure) {
                    allSucceeded = false
                }
            }
            if (allSucceeded) {
                retranslateActiveResult(TargetLanguage.fromCode(current.record.targetLanguageCode))
            } else {
                _uiState.update {
                    it.copy(snackbarMessage = "Download failed. Please check internet connection and try again.")
                }
            }
        }
    }

    fun downloadLanguagePack(language: SupportedLanguage) {
        viewModelScope.launch {
            val res = translationManager.downloadLanguagePack(
                language = language,
                requireWifi = preferences.value.wifiOnlyDownloads,
            )
            if (res.isFailure) {
                _uiState.update {
                    it.copy(
                        snackbarMessage = "Could not download ${language.displayName} pack. Check connection or Wi-Fi-only setting."
                    )
                }
            } else {
                _uiState.update {
                    it.copy(snackbarMessage = "${language.displayName} pack ready for offline use.")
                }
            }
        }
    }

    fun deleteLanguagePack(language: SupportedLanguage) {
        viewModelScope.launch {
            translationManager.deleteLanguagePack(language)
            _uiState.update {
                it.copy(snackbarMessage = "${language.displayName} offline pack removed.")
            }
        }
    }

    fun speakActiveResult() {
        val active = _uiState.value.activeResult ?: return
        val record = active.record
        val prefs = preferences.value
        val strings = UiStrings.forLanguage(prefs.uiLanguage)

        val speakTarget = if (record.translationAvailable && record.translatedText.isNotBlank()) {
            SupportedLanguage.fromCode(record.targetLanguageCode)
        } else {
            SupportedLanguage.fromCode(record.detectedLanguageCode)
        }

        val coreSpeechText = if (record.translationAvailable && record.translatedText.isNotBlank()) {
            record.translatedText
        } else {
            record.originalText
        }

        val speechWithSafety = buildString {
            append(coreSpeechText)
            if (prefs.speakSafetyDisclaimer && record.category == LabelCategory.MEDICINE) {
                append(". ")
                when (speakTarget) {
                    SupportedLanguage.TELUGU -> append(strings.spokenDisclaimerTe)
                    SupportedLanguage.HINDI -> append(strings.spokenDisclaimerHi)
                    SupportedLanguage.ENGLISH -> append(strings.medicalDisclaimerBody)
                }
            }
        }

        val started = ttsManager.speak(
            text = speechWithSafety,
            language = speakTarget,
            speechRate = prefs.speechRate,
            onVoiceMissing = {
                _uiState.update { state ->
                    state.copy(
                        activeResult = state.activeResult?.copy(voiceMissingForTarget = true)
                    )
                }
            },
        )
        if (!started && _uiState.value.activeResult?.voiceMissingForTarget != true) {
            _uiState.update {
                it.copy(snackbarMessage = strings.ttsMissingWarning)
            }
        }
    }

    fun speakSection(text: String, language: SupportedLanguage) {
        val prefs = preferences.value
        val strings = UiStrings.forLanguage(prefs.uiLanguage)
        val started = ttsManager.speak(
            text = text,
            language = language,
            speechRate = prefs.speechRate,
            onVoiceMissing = {
                _uiState.update { state ->
                    state.copy(
                        activeResult = state.activeResult?.copy(voiceMissingForTarget = true)
                    )
                }
            },
        )
        if (!started) {
            _uiState.update { it.copy(snackbarMessage = strings.ttsMissingWarning) }
        }
    }

    fun stopSpeaking() {
        ttsManager.stop()
    }

    fun openTtsVoiceInstaller() {
        ttsManager.openVoiceInstaller()
    }

    fun toggleBookmarkActive() {
        val active = _uiState.value.activeResult ?: return
        val newValue = !active.record.isBookmarked
        viewModelScope.launch {
            historyRepository.setBookmarked(active.record.id, newValue)
            _uiState.update {
                it.copy(
                    activeResult = active.copy(record = active.record.copy(isBookmarked = newValue))
                )
            }
        }
    }

    fun updateActiveCategory(category: LabelCategory) {
        val active = _uiState.value.activeResult ?: return
        viewModelScope.launch {
            historyRepository.updateCategory(active.record.id, category)
            _uiState.update {
                it.copy(
                    activeResult = active.copy(record = active.record.copy(category = category))
                )
            }
        }
    }

    fun updateHistoryQuery(query: String) {
        _uiState.update { it.copy(historyQuery = query) }
    }

    fun updateHistoryFilter(filter: HistoryFilter) {
        _uiState.update { it.copy(historyFilter = filter) }
    }

    fun toggleBookmarkHistory(record: ScanRecord) {
        viewModelScope.launch {
            historyRepository.setBookmarked(record.id, !record.isBookmarked)
        }
    }

    fun deleteHistoryScan(id: Long) {
        viewModelScope.launch {
            historyRepository.deleteScan(id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            historyRepository.clearAll()
        }
    }

    fun setTargetLanguage(language: TargetLanguage) {
        viewModelScope.launch { preferencesRepository.setTargetLanguage(language) }
    }

    fun setUiLanguage(language: UiLanguage) {
        viewModelScope.launch { preferencesRepository.setUiLanguage(language) }
    }

    fun setOcrScript(script: OcrScript) {
        viewModelScope.launch { preferencesRepository.setOcrScript(script) }
    }

    fun setSpeechRate(rate: Float) {
        viewModelScope.launch { preferencesRepository.setSpeechRate(rate) }
    }

    fun setWifiOnlyDownloads(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setWifiOnlyDownloads(enabled) }
    }

    fun setAutoSpeakAfterScan(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setAutoSpeakAfterScan(enabled) }
    }

    fun setLargeTextEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setLargeTextEnabled(enabled) }
    }

    fun setSpeakSafetyDisclaimer(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setSpeakSafetyDisclaimer(enabled) }
    }

    fun setEnhanceContrastBeforeOcr(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setEnhanceContrastBeforeOcr(enabled) }
    }

    fun isTargetPairOfflineReady(targetLanguage: TargetLanguage): Boolean {
        val ready = modelPacks.value.filter { it.state == ModelPackState.READY }.map { it.language }.toSet()
        return ready.contains(SupportedLanguage.ENGLISH) && ready.contains(targetLanguage.language)
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.stop()
    }

    private data class TranslationPack(
        val sections: List<com.example.domain.model.LabelSection>,
        val fullText: String,
        val available: Boolean,
        val missing: List<SupportedLanguage>,
        val latencyMs: Long,
        val errorNote: String?,
    )

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return LabelSaathiViewModel(
                        historyRepository = container.scanHistoryRepository,
                        preferencesRepository = container.preferencesRepository,
                        ocrEngine = container.ocrEngine,
                        languageIdentifier = container.languageIdentifier,
                        translationManager = container.translationManager,
                        ttsManager = container.ttsManager,
                        connectivityObserver = container.connectivityObserver,
                    ) as T
                }
            }
    }
}
