package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.Hospital
import com.example.data.model.TransportService
import com.example.data.repository.HospitalFilter
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import com.example.ui.theme.*

// Multilingual Helper Strings Provider for instant localized rendering across all views
object LocalizedStrings {
    fun get(key: String, language: AppLanguage): String {
        return when (language) {
            AppLanguage.TELUGU -> teluguMap[key] ?: englishMap[key] ?: key
            AppLanguage.HINDI -> hindiMap[key] ?: englishMap[key] ?: key
            AppLanguage.ENGLISH -> englishMap[key] ?: key
        }
    }

    private val englishMap = mapOf(
        "app_title" to "AarogyaSathi",
        "tagline" to "Healthcare, closer to you.",
        "nav_home" to "Home",
        "nav_map" to "Map",
        "nav_assistant" to "AI",
        "nav_emergency" to "Emergency",
        "nav_settings" to "Settings",
        "live_location" to "Live GPS Active",
        "location_unavailable" to "Sample City Location",
        "updating" to "Updating...",
        "search_hint" to "Search hospitals, clinics...",
        "all" to "All",
        "government" to "Government",
        "private" to "Private",
        "emergency" to "Emergency",
        "high_rated" to "High Rated",
        "nearest" to "Nearest",
        "call" to "Call",
        "directions" to "Directions",
        "details" to "Details",
        "verified" to "Verified Center",
        "open_now" to "Open 24/7",
        "offline_banner" to "Offline Mode • Showing verified cached centers",
        "ambulance" to "Ambulance (108)",
        "national_emergency" to "Emergency (112)",
        "doctor_info_title" to "Doctors",
        "doctor_disclaimer" to "Doctor information is not available from the current data source.",
        "non_diag_disclaimer" to "AarogyaSathi is a non-diagnostic locator. For medical emergencies, call 108 immediately.",
        "emergency_sos" to "Emergency SOS",
        "emergency_contact" to "Emergency Contact",
        "nearest_doctor" to "Nearest Emergency Doctor",
        "auto_sos_sequence" to "Automated Emergency SOS Sequence",
        "auto_call_started" to "Auto-calling emergency contact & alerting nearest doctor...",
        "save_contact" to "Save Emergency Contact",
        "edit_contact" to "Edit Contact",
        "send_gps_sms" to "Send GPS Location Alert",
        "nav_profile" to "Profile",
        "your_reports" to "Your Reports",
        "user_profile" to "User Profile"
    )

    private val teluguMap = mapOf(
        "app_title" to "AarogyaSathi",
        "tagline" to "వైద్యం, మీ చెంతనే.",
        "nav_home" to "హోమ్",
        "nav_map" to "మ్యాప్",
        "nav_assistant" to "AI",
        "nav_emergency" to "అత్యవసరం",
        "nav_settings" to "సెట్టింగ్‌లు",
        "live_location" to "లైవ్ జీపీఎస్ యాక్టివ్",
        "location_unavailable" to "నమూనా స్థానం",
        "updating" to "అప్‌డేట్ అవుతోంది...",
        "search_hint" to "ఆసుపత్రులు, క్లినిక్‌ల కోసం వెతకండి...",
        "all" to "అన్నీ",
        "government" to "ప్రభుత్వ",
        "private" to "ప్రైవేట్",
        "emergency" to "అత్యవసర",
        "high_rated" to "ఉత్తమ రేటింగ్",
        "nearest" to "సమీపంలో ఉన్నవి",
        "call" to "కాల్",
        "directions" to "దారి",
        "details" to "వివరాలు",
        "verified" to "ధృవీకరించబడింది",
        "open_now" to "24/7 తెరిచి ఉంది",
        "offline_banner" to "ఆఫ్‌లైన్ మోడ్ • సేవ్ చేయబడిన ఆసుపత్రులు",
        "ambulance" to "అంబులెన్స్ (108)",
        "national_emergency" to "అత్యవసర కాల్ (112)",
        "doctor_info_title" to "వైద్యులు",
        "doctor_disclaimer" to "ప్రస్తుత డేటా సోర్స్ నుండి వైద్యుల సమాచారం అందుబాటులో లేదు.",
        "non_diag_disclaimer" to "AarogyaSathi రోగ నిర్ధారణ యాప్ కాదు. వైద్య అత్యవసర పరిస్థితుల్లో వెంటనే 108 కు కాల్ చేయండి.",
        "emergency_sos" to "అత్యవసర SOS",
        "emergency_contact" to "అత్యవసర కాంటాక్ట్",
        "nearest_doctor" to "సమీప అత్యవసర డాక్టర్",
        "auto_sos_sequence" to "ఆటోమేటెడ్ ఎమర్జెన్సీ SOS సీక్వెన్స్",
        "auto_call_started" to "కాంటాక్ట్ కు కాల్ మరియు సమీప డాక్టర్ అలర్ట్ అవుతున్నారు...",
        "save_contact" to "కాంటాక్ట్ సేవ్ చేయండి",
        "edit_contact" to "మార్చండి",
        "send_gps_sms" to "జీపీఎస్ లొకేషన్ ఎస్ఎంఎస్ పంపండి",
        "nav_profile" to "ప్రొఫైల్",
        "your_reports" to "మీ రిపోర్ట్‌లు",
        "user_profile" to "యూజర్ ప్రొఫైల్"
    )

    private val hindiMap = mapOf(
        "app_title" to "AarogyaSathi",
        "tagline" to "स्वास्थ्य सेवा, आपके करीब।",
        "nav_home" to "होम",
        "nav_map" to "मैप",
        "nav_assistant" to "AI",
        "nav_emergency" to "आपातकालीन",
        "nav_settings" to "सेटिंग्स",
        "live_location" to "लाइव जीपीएस सक्रिय",
        "location_unavailable" to "नमूना स्थान",
        "updating" to "अपडेट हो रहा है...",
        "search_hint" to "अस्पताल, क्लीनिक खोजें...",
        "all" to "सभी",
        "government" to "सरकारी",
        "private" to "निजी",
        "emergency" to "इमरजेंसी",
        "high_rated" to "उच्च रेटिंग",
        "nearest" to "निकटतम",
        "call" to "कॉल",
        "directions" to "रास्ता",
        "details" to "विवरण",
        "verified" to "सत्यापित केंद्र",
        "open_now" to "24/7 खुला है",
        "offline_banner" to "ऑफलाइन मोड • सहेजे गए अस्पताल",
        "ambulance" to "एम्बुलेंस (108)",
        "national_emergency" to "आपातकालीन कॉल (112)",
        "doctor_info_title" to "डॉक्टर्स",
        "doctor_disclaimer" to "वर्तमान डेटा स्रोत से डॉक्टरों की जानकारी उपलब्ध नहीं है।",
        "non_diag_disclaimer" to "AarogyaSathi एक गैर-नैदानिक लोकेटर है। चिकित्सीय आपात स्थिति में तुरंत 108 पर कॉल करें।",
        "emergency_sos" to "आपातकालीन SOS",
        "emergency_contact" to "इमरजेंसी संपर्क",
        "nearest_doctor" to "निकटतम आपातकालीन डॉक्टर",
        "auto_sos_sequence" to "स्वचालित आपातकालीन SOS अनुक्रम",
        "auto_call_started" to "आपातकालीन संपर्क और निकटतम डॉक्टर को कॉल किया जा रहा है...",
        "save_contact" to "संपर्क सहेजें",
        "edit_contact" to "संपादित करें",
        "send_gps_sms" to "जीपीएस स्थान एसएमएस भेजें",
        "nav_profile" to "प्रोफ़ाइल",
        "your_reports" to "आपकी रिपोर्ट्स",
        "user_profile" to "यूज़र प्रोफ़ाइल"
    )
}

@Composable
fun LiveLocationHeader(
    addressName: String,
    isLive: Boolean,
    isUpdating: Boolean,
    language: AppLanguage,
    onRefreshClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("live_location_header"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (isLive) HealthSuccess else HealthWarning)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (isLive) {
                            LocalizedStrings.get("live_location", language)
                        } else {
                            LocalizedStrings.get("location_unavailable", language)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isLive) HealthSuccess else HealthWarning
                    )
                    Text(
                        text = addressName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            IconButton(
                onClick = onRefreshClick,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("refresh_location_btn")
            ) {
                if (isUpdating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = HealthTeal
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh GPS",
                        tint = HealthTeal
                    )
                }
            }
        }
    }
}

@Composable
fun FilterChipGroup(
    selectedFilter: HospitalFilter,
    onFilterSelect: (HospitalFilter) -> Unit,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val filters = listOf(
        Pair(HospitalFilter.ALL, LocalizedStrings.get("all", language)),
        Pair(HospitalFilter.EMERGENCY, LocalizedStrings.get("emergency", language)),
        Pair(HospitalFilter.GOVERNMENT, LocalizedStrings.get("government", language)),
        Pair(HospitalFilter.PRIVATE, LocalizedStrings.get("private", language)),
        Pair(HospitalFilter.HIGH_RATED, LocalizedStrings.get("high_rated", language)),
        Pair(HospitalFilter.NEAREST, LocalizedStrings.get("nearest", language))
    )

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 4.dp)
    ) {
        items(filters) { (filter, label) ->
            val isSelected = selectedFilter == filter
            FilterChip(
                selected = isSelected,
                onClick = { onFilterSelect(filter) },
                label = {
                    Text(
                        text = label,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                leadingIcon = if (filter == HospitalFilter.EMERGENCY) {
                    {
                        Icon(
                            imageVector = Icons.Default.Emergency,
                            contentDescription = null,
                            tint = if (isSelected) Color.White else HealthEmergency,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else null,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = if (filter == HospitalFilter.EMERGENCY) HealthEmergency else HealthTeal,
                    selectedLabelColor = Color.White
                ),
                modifier = Modifier.testTag("filter_chip_${filter.name.lowercase()}")
            )
        }
    }
}

@Composable
fun HospitalCardItem(
    hospital: Hospital,
    language: AppLanguage,
    onDetailsClick: () -> Unit,
    onDirectionsClick: () -> Unit,
    onCallClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("hospital_card_${hospital.id}")
            .clip(RoundedCornerShape(14.dp))
            .clickable { onDetailsClick() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Top Row: Type Badge + Distance
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val badgeColor = when {
                        hospital.isGovernment -> HealthTeal
                        hospital.hasEmergencyCare -> HealthEmergency
                        else -> HealthBlue
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(badgeColor.copy(alpha = 0.1f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = hospital.type,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = badgeColor
                        )
                    }
                }

                // Distance + Travel Time
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsCar,
                        contentDescription = "Car",
                        tint = HealthTeal,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${hospital.formattedDistance} • ~${hospital.estimatedDriveMinutes} min",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Hospital Name
            Text(
                text = hospital.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Address
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(15.dp)
                        .padding(top = 1.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = hospital.address,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Rating & Open Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (hospital.rating > 0) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = HealthWarning,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = String.format(java.util.Locale.US, "%.1f", hospital.rating),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (hospital.userRatingsTotal > 0) {
                            Text(
                                text = " (${hospital.userRatingsTotal})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        Text(
                            text = "Verified Facility",
                            style = MaterialTheme.typography.labelSmall,
                            color = HealthSuccess,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(HealthSuccess)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = hospital.openingHours ?: LocalizedStrings.get("open_now", language),
                        style = MaterialTheme.typography.labelSmall,
                        color = HealthSuccess,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Call Button
                OutlinedButton(
                    onClick = onCallClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .testTag("call_btn_${hospital.id}"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = HealthTeal
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = "Call",
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = LocalizedStrings.get("call", language),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Directions Button
                Button(
                    onClick = onDirectionsClick,
                    modifier = Modifier
                        .weight(1.3f)
                        .height(42.dp)
                        .testTag("directions_btn_${hospital.id}"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HealthTeal,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Navigation,
                        contentDescription = "Directions",
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = LocalizedStrings.get("directions", language),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun SafetyDisclaimerBanner(
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = HealthEmergencyContainer
        ),
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, HealthEmergency.copy(alpha = 0.2f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Disclaimer",
                tint = HealthEmergency,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = LocalizedStrings.get("non_diag_disclaimer", language),
                style = MaterialTheme.typography.labelSmall,
                color = HealthOnEmergencyContainer,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
fun OfflineIndicatorBanner(
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(HealthWarningContainer)
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.CloudOff,
                contentDescription = "Offline",
                tint = HealthWarning,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = LocalizedStrings.get("offline_banner", language),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF92400E)
            )
        }
    }
}

@Composable
fun TransportServiceCardItem(
    transport: TransportService,
    language: AppLanguage,
    onCallClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("transport_card_${transport.id}")
            .clip(RoundedCornerShape(14.dp)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(HealthTeal.copy(alpha = 0.1f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = transport.type,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = HealthTeal
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsCar,
                        contentDescription = null,
                        tint = HealthTeal,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${transport.formattedDistance} • ~${transport.estimatedDriveMinutes} min",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = transport.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(15.dp)
                        .padding(top = 1.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = transport.address,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = transport.fareEstimate,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary
                )

                Button(
                    onClick = onCallClick,
                    colors = ButtonDefaults.buttonColors(containerColor = HealthTeal),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when (language) {
                            AppLanguage.TELUGU -> "కాల్ చేయండి"
                            AppLanguage.HINDI -> "कॉल करें"
                            AppLanguage.ENGLISH -> "Call Ride"
                        },
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
fun TransportRadiusFilterRow(
    currentRadius: Int,
    onRadiusSelected: (Int) -> Unit,
    language: AppLanguage
) {
    val radiuses = listOf(5, 10, 20, 50)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = when (language) {
                AppLanguage.TELUGU -> "ప్రయాణ పరిధి:"
                AppLanguage.HINDI -> "यात्रा दायरा:"
                AppLanguage.ENGLISH -> "Travel Range:"
            },
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        radiuses.forEach { radius ->
            val isSelected = currentRadius == radius
            FilterChip(
                selected = isSelected,
                onClick = { onRadiusSelected(radius) },
                label = { Text("$radius km") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = HealthTeal.copy(alpha = 0.2f),
                    selectedLabelColor = HealthTeal
                )
            )
        }
    }
}
