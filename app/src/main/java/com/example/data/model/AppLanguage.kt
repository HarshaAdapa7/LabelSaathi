package com.example.data.model

enum class AppLanguage(
    val code: String,
    val displayName: String,
    val nativeName: String,
    val flag: String,
    val greeting: String
) {
    ENGLISH("en", "English", "English", "🇬🇧", "Healthcare, closer to you."),
    TELUGU("te", "Telugu", "తెలుగు", "🇮🇳", "వైద్యం, మీ చెంతనే."),
    HINDI("hi", "Hindi", "हिंदी", "🇮🇳", "स्वास्थ्य सेवा, आपके करीब।");

    companion object {
        fun fromCode(code: String): AppLanguage {
            return entries.find { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
        }
    }
}
