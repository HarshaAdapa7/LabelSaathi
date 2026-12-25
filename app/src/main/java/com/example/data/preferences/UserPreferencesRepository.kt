package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.OcrScript
import com.example.domain.model.TargetLanguage
import com.example.domain.model.UiLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.labelSaathiDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "labelsaathi_prefs"
)

data class UserPreferences(
    val targetLanguage: TargetLanguage = TargetLanguage.TELUGU,
    val uiLanguage: UiLanguage = UiLanguage.ENGLISH,
    val ocrScript: OcrScript = OcrScript.AUTO,
    val speechRate: Float = 0.78f,
    val wifiOnlyDownloads: Boolean = false,
    val autoSpeakAfterScan: Boolean = true,
    val largeTextEnabled: Boolean = false,
    val speakSafetyDisclaimer: Boolean = true,
    val enhanceContrastBeforeOcr: Boolean = false,
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val TARGET_LANG = stringPreferencesKey("target_language")
        val UI_LANG = stringPreferencesKey("ui_language")
        val OCR_SCRIPT = stringPreferencesKey("ocr_script")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val WIFI_ONLY = booleanPreferencesKey("wifi_only_downloads")
        val AUTO_SPEAK = booleanPreferencesKey("auto_speak_after_scan")
        val LARGE_TEXT = booleanPreferencesKey("large_text_enabled")
        val SPEAK_DISCLAIMER = booleanPreferencesKey("speak_safety_disclaimer")
        val ENHANCE_CONTRAST = booleanPreferencesKey("enhance_contrast_ocr")
    }

    val preferences: Flow<UserPreferences> = context.labelSaathiDataStore.data.map { prefs ->
        UserPreferences(
            targetLanguage = TargetLanguage.fromCode(
                prefs[Keys.TARGET_LANG] ?: TargetLanguage.TELUGU.language.code
            ),
            uiLanguage = UiLanguage.fromCode(
                prefs[Keys.UI_LANG] ?: UiLanguage.ENGLISH.code
            ),
            ocrScript = OcrScript.fromId(
                prefs[Keys.OCR_SCRIPT] ?: OcrScript.AUTO.id
            ),
            speechRate = prefs[Keys.SPEECH_RATE] ?: 0.78f,
            wifiOnlyDownloads = prefs[Keys.WIFI_ONLY] ?: false,
            autoSpeakAfterScan = prefs[Keys.AUTO_SPEAK] ?: true,
            largeTextEnabled = prefs[Keys.LARGE_TEXT] ?: false,
            speakSafetyDisclaimer = prefs[Keys.SPEAK_DISCLAIMER] ?: true,
            enhanceContrastBeforeOcr = prefs[Keys.ENHANCE_CONTRAST] ?: false,
        )
    }

    suspend fun setTargetLanguage(language: TargetLanguage) {
        context.labelSaathiDataStore.edit { it[Keys.TARGET_LANG] = language.language.code }
    }

    suspend fun setUiLanguage(language: UiLanguage) {
        context.labelSaathiDataStore.edit { it[Keys.UI_LANG] = language.code }
    }

    suspend fun setOcrScript(script: OcrScript) {
        context.labelSaathiDataStore.edit { it[Keys.OCR_SCRIPT] = script.id }
    }

    suspend fun setSpeechRate(rate: Float) {
        context.labelSaathiDataStore.edit { it[Keys.SPEECH_RATE] = rate.coerceIn(0.6f, 1.2f) }
    }

    suspend fun setWifiOnlyDownloads(enabled: Boolean) {
        context.labelSaathiDataStore.edit { it[Keys.WIFI_ONLY] = enabled }
    }

    suspend fun setAutoSpeakAfterScan(enabled: Boolean) {
        context.labelSaathiDataStore.edit { it[Keys.AUTO_SPEAK] = enabled }
    }

    suspend fun setLargeTextEnabled(enabled: Boolean) {
        context.labelSaathiDataStore.edit { it[Keys.LARGE_TEXT] = enabled }
    }

    suspend fun setSpeakSafetyDisclaimer(enabled: Boolean) {
        context.labelSaathiDataStore.edit { it[Keys.SPEAK_DISCLAIMER] = enabled }
    }

    suspend fun setEnhanceContrastBeforeOcr(enabled: Boolean) {
        context.labelSaathiDataStore.edit { it[Keys.ENHANCE_CONTRAST] = enabled }
    }
}
