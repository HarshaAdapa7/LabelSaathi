package com.example.ai

import com.example.data.model.AppLanguage

interface LocalAIEngine {
    suspend fun processUserMessage(
        message: String,
        language: AppLanguage,
        medicalContext: String? = null
    ): StructuredAIOutput
}
