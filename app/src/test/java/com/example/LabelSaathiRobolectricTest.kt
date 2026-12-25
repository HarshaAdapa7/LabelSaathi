package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.LabelSaathiDatabase
import com.example.data.local.ScanHistoryRepository
import com.example.domain.model.ImageIssue
import com.example.domain.model.LabelCategory
import com.example.domain.model.LabelSection
import com.example.domain.model.LabelSectionType
import com.example.domain.model.ScanRecord
import com.example.domain.model.SupportedLanguage
import com.example.ml.ImageQualityAnalyzer
import com.example.ui.localization.UiStrings
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.theme.LabelSaathiTheme
import com.example.ui.viewmodel.ActiveScanResultState
import com.example.ui.viewmodel.HistoryFilter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LabelSaathiRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `room repository persists and bookmarks scan records`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, LabelSaathiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repo = ScanHistoryRepository(db.scanDao())

        try {
            val record = ScanRecord(
                title = "Paracetamol 500mg",
                originalText = "Paracetamol 500mg\nWarning: Keep out of reach of children",
                translatedText = "పారాసిటమాల్ 500mg",
                detectedLanguageCode = "en",
                targetLanguageCode = "te",
                category = LabelCategory.MEDICINE,
                sections = listOf(
                    LabelSection(
                        type = LabelSectionType.WARNINGS,
                        originalText = "Warning: Keep out of reach of children",
                        translatedText = "హెచ్చరిక: పిల్లలకు దూరంగా ఉంచండి",
                        averageConfidence = 0.91f,
                    )
                ),
                averageConfidence = 0.91f,
                isLowConfidence = false,
                isBookmarked = false,
                timestampMs = 1_700_000_000_000L,
                translationAvailable = true,
            )

            val id = repo.saveScan(record)
            assertTrue(id > 0)

            repo.setBookmarked(id, true)
            val loaded = repo.getScan(id)
            assertEquals("Paracetamol 500mg", loaded?.title)
            assertEquals(true, loaded?.isBookmarked)
            assertEquals(1, loaded?.sections?.size)
            assertEquals(LabelSectionType.WARNINGS, loaded?.sections?.first()?.type)

            val list = repo.allScans.first()
            assertEquals(1, list.size)

            repo.deleteScan(id)
            assertTrue(repo.allScans.first().isEmpty())
        } finally {
            db.close()
        }
    }

    @Test
    fun `image quality analyzer flags dark image as low light`() {
        val darkBitmap = Bitmap.createBitmap(120, 120, Bitmap.Config.ARGB_8888)
        darkBitmap.eraseColor(Color.rgb(12, 12, 12))

        val report = ImageQualityAnalyzer.analyze(darkBitmap)
        assertTrue(report.issues.contains(ImageIssue.LOW_LIGHT))
        darkBitmap.recycle()
    }

    @Test
    fun `image quality analyzer flags bright blown out image as high glare`() {
        val glareBitmap = Bitmap.createBitmap(120, 120, Bitmap.Config.ARGB_8888)
        glareBitmap.eraseColor(Color.rgb(254, 254, 254))

        val report = ImageQualityAnalyzer.analyze(glareBitmap)
        assertTrue(report.issues.contains(ImageIssue.HIGH_GLARE))
        glareBitmap.recycle()
    }

    @Test
    fun `result screen shows original text, translation, and listen control`() {
        val sampleRecord = ScanRecord(
            id = 1L,
            title = "Cough Syrup",
            originalText = "Take 5ml twice daily after food",
            translatedText = "భోజనం తర్వాత రోజుకు రెండుసార్లు 5ml తీసుకోండి",
            detectedLanguageCode = SupportedLanguage.ENGLISH.code,
            targetLanguageCode = SupportedLanguage.TELUGU.code,
            category = LabelCategory.MEDICINE,
            sections = listOf(
                LabelSection(
                    type = LabelSectionType.DOSAGE,
                    originalText = "Take 5ml twice daily after food",
                    translatedText = "భోజనం తర్వాత రోజుకు రెండుసార్లు 5ml తీసుకోండి",
                    averageConfidence = 0.89f,
                )
            ),
            averageConfidence = 0.89f,
            isLowConfidence = false,
            isBookmarked = false,
            timestampMs = System.currentTimeMillis(),
            translationAvailable = true,
        )

        composeRule.setContent {
            LabelSaathiTheme {
                ResultScreen(
                    resultState = ActiveScanResultState(record = sampleRecord),
                    strings = UiStrings.english,
                    speechRate = 0.78f,
                    isSpeaking = false,
                    isTranslating = false,
                    modelPacks = emptyList(),
                    onBack = {},
                    onScanAnother = {},
                    onRetranslate = {},
                    onToggleSpeakAll = {},
                    onSpeakSection = { _, _ -> },
                    onChangeSpeechRate = {},
                    onToggleBookmark = {},
                    onUpdateCategory = {},
                    onDownloadMissingModels = {},
                    onInstallTtsVoice = {},
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("Cough Syrup").assertIsDisplayed()
        composeRule.onNodeWithText("Take 5ml twice daily after food").assertExists()
        composeRule.onNodeWithTag("speak_result_button").assertIsDisplayed()
    }

    @Test
    fun `empty history screen shows friendly empty state and scan CTA`() {
        composeRule.setContent {
            LabelSaathiTheme {
                HistoryScreen(
                    scans = emptyList(),
                    query = "",
                    filter = HistoryFilter.ALL,
                    strings = UiStrings.english,
                    onQueryChange = {},
                    onFilterChange = {},
                    onOpenScan = {},
                    onToggleBookmark = {},
                    onDeleteScan = {},
                    onClearAll = {},
                    onStartScanning = {},
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("No scanned labels yet").assertIsDisplayed()
        composeRule.onNodeWithTag("empty_history_scan_button").assertIsDisplayed()
    }
}
