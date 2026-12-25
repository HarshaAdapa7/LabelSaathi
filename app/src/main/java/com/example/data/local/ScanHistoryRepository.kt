package com.example.data.local

import com.example.domain.model.LabelCategory
import com.example.domain.model.LabelSection
import com.example.domain.model.LabelSectionType
import com.example.domain.model.ScanRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

class ScanHistoryRepository(private val scanDao: ScanDao) {

    val allScans: Flow<List<ScanRecord>> = scanDao.observeAllScans().map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun saveScan(record: ScanRecord): Long =
        scanDao.insertScan(record.toEntity())

    suspend fun getScan(id: Long): ScanRecord? =
        scanDao.getScanById(id)?.toDomain()

    suspend fun setBookmarked(id: Long, bookmarked: Boolean) =
        scanDao.setBookmarked(id, bookmarked)

    suspend fun updateCategory(id: Long, category: LabelCategory) =
        scanDao.setCategory(id, category.id)

    suspend fun deleteScan(id: Long) =
        scanDao.deleteById(id)

    suspend fun clearAll() =
        scanDao.clearAll()

    companion object {
        fun encodeSections(sections: List<LabelSection>): String {
            val array = JSONArray()
            for (section in sections) {
                val obj = JSONObject()
                obj.put("type", section.type.id)
                obj.put("originalText", section.originalText)
                obj.put("translatedText", section.translatedText)
                obj.put("confidence", section.averageConfidence.toDouble())
                obj.put("lowConfidence", section.isLowConfidence)
                array.put(obj)
            }
            return array.toString()
        }

        fun decodeSections(json: String): List<LabelSection> {
            if (json.isBlank()) return emptyList()
            return try {
                val array = JSONArray(json)
                buildList {
                    for (i in 0 until array.length()) {
                        val obj = array.optJSONObject(i) ?: continue
                        add(
                            LabelSection(
                                type = LabelSectionType.fromId(obj.optString("type")),
                                originalText = obj.optString("originalText"),
                                translatedText = obj.optString("translatedText"),
                                averageConfidence = obj.optDouble("confidence", 1.0).toFloat(),
                                isLowConfidence = obj.optBoolean("lowConfidence", false),
                            )
                        )
                    }
                }
            } catch (_: Exception) {
                emptyList()
            }
        }
    }
}

private fun ScanRecordEntity.toDomain(): ScanRecord = ScanRecord(
    id = id,
    title = title,
    originalText = originalText,
    translatedText = translatedText,
    detectedLanguageCode = detectedLanguageCode,
    targetLanguageCode = targetLanguageCode,
    category = LabelCategory.fromId(categoryId),
    sections = ScanHistoryRepository.decodeSections(sectionsJson),
    averageConfidence = averageConfidence,
    isLowConfidence = isLowConfidence,
    isBookmarked = isBookmarked,
    timestampMs = timestampMs,
    translationAvailable = translationAvailable,
)

private fun ScanRecord.toEntity(): ScanRecordEntity = ScanRecordEntity(
    id = id,
    title = title,
    originalText = originalText,
    translatedText = translatedText,
    detectedLanguageCode = detectedLanguageCode,
    targetLanguageCode = targetLanguageCode,
    categoryId = category.id,
    sectionsJson = ScanHistoryRepository.encodeSections(sections),
    averageConfidence = averageConfidence,
    isLowConfidence = isLowConfidence,
    isBookmarked = isBookmarked,
    timestampMs = timestampMs,
    translationAvailable = translationAvailable,
)
