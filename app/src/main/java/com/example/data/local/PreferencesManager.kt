package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.data.model.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("healthassist_prefs", Context.MODE_PRIVATE)

    private val _languageFlow = MutableStateFlow(getPreferredLanguage())
    val languageFlow: StateFlow<AppLanguage> = _languageFlow.asStateFlow()

    private val _radiusFlow = MutableStateFlow(getSearchRadiusKm())
    val radiusFlow: StateFlow<Int> = _radiusFlow.asStateFlow()

    private val _themeFlow = MutableStateFlow(getThemeMode())
    val themeFlow: StateFlow<String> = _themeFlow.asStateFlow()

    private val _emergencyContactNameFlow = MutableStateFlow(getEmergencyContactName())
    val emergencyContactNameFlow: StateFlow<String> = _emergencyContactNameFlow.asStateFlow()

    private val _emergencyContactPhoneFlow = MutableStateFlow(getEmergencyContactPhone())
    val emergencyContactPhoneFlow: StateFlow<String> = _emergencyContactPhoneFlow.asStateFlow()

    fun isLanguageOnboarded(): Boolean {
        return prefs.getBoolean(KEY_LANGUAGE_ONBOARDED, false)
    }

    fun setLanguageOnboarded(onboarded: Boolean) {
        prefs.edit().putBoolean(KEY_LANGUAGE_ONBOARDED, onboarded).apply()
    }

    fun getPreferredLanguage(): AppLanguage {
        val code = prefs.getString(KEY_LANGUAGE_CODE, null) ?: "en"
        return AppLanguage.fromCode(code)
    }

    fun setPreferredLanguage(language: AppLanguage) {
        prefs.edit()
            .putString(KEY_LANGUAGE_CODE, language.code)
            .putBoolean(KEY_LANGUAGE_ONBOARDED, true)
            .apply()
        _languageFlow.value = language
    }

    fun getSearchRadiusKm(): Int {
        return prefs.getInt(KEY_RADIUS_KM, 10)
    }

    fun setSearchRadiusKm(radiusKm: Int) {
        prefs.edit().putInt(KEY_RADIUS_KM, radiusKm).apply()
        _radiusFlow.value = radiusKm
    }

    fun getThemeMode(): String {
        return prefs.getString(KEY_THEME_MODE, "SYSTEM") ?: "SYSTEM"
    }

    fun setThemeMode(theme: String) {
        prefs.edit().putString(KEY_THEME_MODE, theme).apply()
        _themeFlow.value = theme
    }

    fun getAmbulanceNumber(): String {
        return prefs.getString(KEY_AMBULANCE_NUM, "108") ?: "108"
    }

    fun setAmbulanceNumber(num: String) {
        prefs.edit().putString(KEY_AMBULANCE_NUM, num).apply()
    }

    fun getEmergencyNumber(): String {
        return prefs.getString(KEY_EMERGENCY_NUM, "112") ?: "112"
    }

    fun setEmergencyNumber(num: String) {
        prefs.edit().putString(KEY_EMERGENCY_NUM, num).apply()
    }

    fun getEmergencyContactName(): String {
        return prefs.getString(KEY_EMERGENCY_CONTACT_NAME, "Family Emergency Contact") ?: "Family Emergency Contact"
    }

    fun setEmergencyContactName(name: String) {
        prefs.edit().putString(KEY_EMERGENCY_CONTACT_NAME, name).apply()
        _emergencyContactNameFlow.value = name
    }

    fun getEmergencyContactPhone(): String {
        return prefs.getString(KEY_EMERGENCY_CONTACT_PHONE, "+91 98765 43210") ?: "+91 98765 43210"
    }

    fun setEmergencyContactPhone(phone: String) {
        prefs.edit().putString(KEY_EMERGENCY_CONTACT_PHONE, phone).apply()
        _emergencyContactPhoneFlow.value = phone
    }

    fun saveEmergencyContact(name: String, phone: String) {
        prefs.edit()
            .putString(KEY_EMERGENCY_CONTACT_NAME, name)
            .putString(KEY_EMERGENCY_CONTACT_PHONE, phone)
            .apply()
        _emergencyContactNameFlow.value = name
        _emergencyContactPhoneFlow.value = phone
    }

    // User Profile
    fun getUserProfileName(): String {
        return prefs.getString(KEY_USER_NAME, "Phani Kumar") ?: "Phani Kumar"
    }

    fun setUserProfileName(name: String) {
        prefs.edit().putString(KEY_USER_NAME, name).apply()
    }

    fun getUserBloodGroup(): String {
        return prefs.getString(KEY_USER_BLOOD_GROUP, "O+ Positive") ?: "O+ Positive"
    }

    fun setUserBloodGroup(bloodGroup: String) {
        prefs.edit().putString(KEY_USER_BLOOD_GROUP, bloodGroup).apply()
    }

    fun getUserAge(): Int {
        return prefs.getInt(KEY_USER_AGE, 28)
    }

    fun setUserAge(age: Int) {
        prefs.edit().putInt(KEY_USER_AGE, age).apply()
    }

    fun getUserGender(): String {
        return prefs.getString(KEY_USER_GENDER, "Male") ?: "Male"
    }

    fun setUserGender(gender: String) {
        prefs.edit().putString(KEY_USER_GENDER, gender).apply()
    }

    // SIM Card selection
    fun getSelectedSimSlotIndex(): Int {
        return prefs.getInt(KEY_SELECTED_SIM_SLOT, 0)
    }

    fun setSelectedSimSlotIndex(slotIndex: Int) {
        prefs.edit().putInt(KEY_SELECTED_SIM_SLOT, slotIndex).apply()
    }

    fun getUserPrimaryPhone(): String {
        return prefs.getString(KEY_USER_PRIMARY_PHONE, getSimPhoneNumber(0)) ?: getSimPhoneNumber(0)
    }

    fun setUserPrimaryPhone(phone: String) {
        prefs.edit().putString(KEY_USER_PRIMARY_PHONE, phone).apply()
    }

    fun getSimPhoneNumber(slotIndex: Int): String {
        return if (slotIndex == 0) {
            prefs.getString(KEY_SIM_1_PHONE, "+91 98480 12345") ?: "+91 98480 12345"
        } else {
            prefs.getString(KEY_SIM_2_PHONE, "+91 94401 67890") ?: "+91 94401 67890"
        }
    }

    fun setSimPhoneNumber(slotIndex: Int, phone: String) {
        if (slotIndex == 0) {
            prefs.edit().putString(KEY_SIM_1_PHONE, phone).apply()
        } else {
            prefs.edit().putString(KEY_SIM_2_PHONE, phone).apply()
        }
    }

    fun getSupabaseUrl(): String {
        return prefs.getString(KEY_SUPABASE_URL, "") ?: ""
    }

    fun setSupabaseUrl(url: String) {
        prefs.edit().putString(KEY_SUPABASE_URL, url.trim().trimEnd('/')).apply()
    }

    fun getSupabaseAnonKey(): String {
        return prefs.getString(KEY_SUPABASE_ANON_KEY, "") ?: ""
    }

    fun setSupabaseAnonKey(key: String) {
        prefs.edit().putString(KEY_SUPABASE_ANON_KEY, key.trim()).apply()
    }

    companion object {
        private const val KEY_LANGUAGE_CODE = "key_language_code"
        private const val KEY_LANGUAGE_ONBOARDED = "key_language_onboarded"
        private const val KEY_RADIUS_KM = "key_radius_km"
        private const val KEY_THEME_MODE = "key_theme_mode"
        private const val KEY_AMBULANCE_NUM = "key_ambulance_num"
        private const val KEY_EMERGENCY_NUM = "key_emergency_num"
        private const val KEY_EMERGENCY_CONTACT_NAME = "key_emergency_contact_name"
        private const val KEY_EMERGENCY_CONTACT_PHONE = "key_emergency_contact_phone"
        private const val KEY_USER_NAME = "key_user_name"
        private const val KEY_USER_BLOOD_GROUP = "key_user_blood_group"
        private const val KEY_USER_AGE = "key_user_age"
        private const val KEY_USER_GENDER = "key_user_gender"
        private const val KEY_SELECTED_SIM_SLOT = "key_selected_sim_slot"
        private const val KEY_USER_PRIMARY_PHONE = "key_user_primary_phone"
        private const val KEY_SIM_1_PHONE = "key_sim_1_phone"
        private const val KEY_SIM_2_PHONE = "key_sim_2_phone"
        private const val KEY_SUPABASE_URL = "key_supabase_url"
        private const val KEY_SUPABASE_ANON_KEY = "key_supabase_anon_key"
    }
}
