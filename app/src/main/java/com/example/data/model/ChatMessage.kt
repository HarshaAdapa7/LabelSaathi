package com.example.data.model

import com.example.ai.StructuredAIOutput

enum class MessageSender {
    USER,
    ASSISTANT,
    SYSTEM
}

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sender: MessageSender,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val suggestedHospitals: List<Hospital> = emptyList(),
    val isEmergencyPrompt: Boolean = false,
    val proposal: StructuredAIOutput? = null
)

