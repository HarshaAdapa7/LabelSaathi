package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_records")
data class ScanRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val originalText: String,
    val translatedText: String,
    val detectedLanguageCode: String,
    val targetLanguageCode: String,
    val categoryId: String,
    val sectionsJson: String,
    val averageConfidence: Float,
    val isLowConfidence: Boolean,
    val isBookmarked: Boolean,
    val timestampMs: Long,
    val translationAvailable: Boolean,
)
