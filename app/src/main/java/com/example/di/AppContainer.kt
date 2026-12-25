package com.example.di

import android.content.Context
import com.example.data.local.LabelSaathiDatabase
import com.example.data.local.ScanHistoryRepository
import com.example.data.preferences.UserPreferencesRepository
import com.example.ml.LanguageIdentifierService
import com.example.ml.OcrEngine
import com.example.ml.TextToSpeechManager
import com.example.ml.TranslationManager
import com.example.util.ConnectivityObserver

/**
 * Lightweight manual dependency container providing shared app singletons.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val database: LabelSaathiDatabase by lazy {
        LabelSaathiDatabase.getInstance(appContext)
    }

    val scanHistoryRepository: ScanHistoryRepository by lazy {
        ScanHistoryRepository(database.scanDao())
    }

    val preferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(appContext)
    }

    val ocrEngine: OcrEngine by lazy { OcrEngine() }

    val languageIdentifier: LanguageIdentifierService by lazy { LanguageIdentifierService() }

    val translationManager: TranslationManager by lazy { TranslationManager() }

    val ttsManager: TextToSpeechManager by lazy { TextToSpeechManager(appContext) }

    val connectivityObserver: ConnectivityObserver by lazy { ConnectivityObserver(appContext) }
}
