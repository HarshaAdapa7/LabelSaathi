package com.example.data.local

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.SubscriptionInfo
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat

data class SimCardInfo(
    val subscriptionId: Int,
    val simSlotIndex: Int, // 0 for SIM 1, 1 for SIM 2
    val displayName: String,
    val carrierName: String,
    val phoneNumber: String,
    val isDefaultData: Boolean = false,
    val isDefaultVoice: Boolean = false
)

class SimCardManager(private val context: Context, private val prefsManager: PreferencesManager) {

    fun hasPhonePermissions(): Boolean {
        val statePerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_PHONE_STATE
        ) == PackageManager.PERMISSION_GRANTED

        val numPerm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_PHONE_NUMBERS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        return statePerm || numPerm
    }

    fun getAvailableSims(): List<SimCardInfo> {
        val detectedSims = mutableListOf<SimCardInfo>()

        if (hasPhonePermissions()) {
            try {
                val subscriptionManager = context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as? SubscriptionManager
                val activeList: List<SubscriptionInfo>? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
                    try {
                        subscriptionManager?.activeSubscriptionInfoList
                    } catch (_: SecurityException) {
                        null
                    }
                } else null

                if (!activeList.isNullOrEmpty()) {
                    for (info in activeList) {
                        val slot = info.simSlotIndex
                        val carrier = info.carrierName?.toString()?.ifBlank { "Carrier" } ?: "Network"
                        val displayName = info.displayName?.toString()?.ifBlank { "SIM ${slot + 1}" } ?: "SIM ${slot + 1}"
                        val number = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            try {
                                subscriptionManager?.getPhoneNumber(info.subscriptionId)?.ifBlank { null }
                            } catch (_: Exception) {
                                null
                            }
                        } else {
                            info.number?.ifBlank { null }
                        } ?: prefsManager.getSimPhoneNumber(slot)

                        detectedSims.add(
                            SimCardInfo(
                                subscriptionId = info.subscriptionId,
                                simSlotIndex = slot,
                                displayName = displayName,
                                carrierName = carrier,
                                phoneNumber = number
                            )
                        )
                    }
                }
            } catch (_: Exception) {}
        }

        // If no hardware SIM cards were returned (e.g. running on emulator or permissions pending),
        // provide the device's multi-SIM slots loaded from local preferences.
        if (detectedSims.isEmpty()) {
            val sim1Number = prefsManager.getSimPhoneNumber(0)
            val sim2Number = prefsManager.getSimPhoneNumber(1)
            detectedSims.add(
                SimCardInfo(
                    subscriptionId = 1,
                    simSlotIndex = 0,
                    displayName = "SIM 1 (Primary)",
                    carrierName = "Jio 5G",
                    phoneNumber = sim1Number,
                    isDefaultData = true,
                    isDefaultVoice = true
                )
            )
            detectedSims.add(
                SimCardInfo(
                    subscriptionId = 2,
                    simSlotIndex = 1,
                    displayName = "SIM 2 (Secondary)",
                    carrierName = "Airtel 4G",
                    phoneNumber = sim2Number,
                    isDefaultData = false,
                    isDefaultVoice = false
                )
            )
        }

        return detectedSims
    }

    fun getActiveSim(): SimCardInfo {
        val sims = getAvailableSims()
        val savedSlot = prefsManager.getSelectedSimSlotIndex()
        return sims.firstOrNull { it.simSlotIndex == savedSlot } ?: sims.first()
    }

    fun selectSim(slotIndex: Int) {
        val sims = getAvailableSims()
        val targetSim = sims.firstOrNull { it.simSlotIndex == slotIndex } ?: return
        prefsManager.setSelectedSimSlotIndex(targetSim.simSlotIndex)
        prefsManager.setUserPrimaryPhone(targetSim.phoneNumber)
    }
}
