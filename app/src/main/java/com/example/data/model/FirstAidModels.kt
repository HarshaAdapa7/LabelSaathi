package com.example.data.model

enum class FirstAidCategory(val displayNameEn: String, val displayNameTe: String, val displayNameHi: String) {
    ALL("All Guides", "అన్ని సూచనలు", "सभी निर्देश"),
    CRITICAL_LIFE_SAVING("Life-Saving (Critical)", "ప్రాణరక్షణ (అత్యవసరం)", "जीवन रक्षक (अति आवश्यक)"),
    TRAUMA_BLEEDING("Trauma & Bleeding", "గాయాలు & రక్తస్రావం", "चोट और रक्तस्राव"),
    BITES_POISONS("Bites & Poisons", "విషకీటకాలు & పాము కాటు", "दंश और विष"),
    MEDICAL_EMERGENCIES("Medical Emergencies", "వైద్య అత్యవసరాలు", "चिकित्सा आपात स्थिति"),
    ENVIRONMENTAL_BURNS("Burns & Heat", "కాలిన గాయాలు & వడదెబ్బ", "जलन और लू"),
    EVERYDAY_INJURIES("Everyday First Aid", "సాధారణ ప్రథమ చికిత్స", "सामान्य प्राथमिक उपचार")
}

enum class FirstAidPriority {
    CRITICAL,
    HIGH,
    MODERATE
}

data class FirstAidStep(
    val stepNumber: Int,
    val title: Map<AppLanguage, String>,
    val instruction: Map<AppLanguage, String>,
    val caution: Map<AppLanguage, String>? = null
)

data class FirstAidVideo(
    val id: String,
    val title: Map<AppLanguage, String>,
    val duration: String,
    val youtubeVideoId: String,
    val description: Map<AppLanguage, String>,
    val category: FirstAidCategory
)

data class FirstAidTopic(
    val id: String,
    val category: FirstAidCategory,
    val priority: FirstAidPriority,
    val youtubeVideoId: String,
    val titles: Map<AppLanguage, String>,
    val subtitles: Map<AppLanguage, String>,
    val overview: Map<AppLanguage, String>,
    val symptoms: Map<AppLanguage, List<String>>,
    val steps: List<FirstAidStep>,
    val dos: Map<AppLanguage, List<String>>,
    val donts: Map<AppLanguage, List<String>>,
    val whenToCall108: Map<AppLanguage, String>,
    val emergencyContactNote: String? = "108 / 112"
)
