package com.zoosounds.wildecho

import android.content.SharedPreferences
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesError
import com.revenuecat.purchases.interfaces.ReceiveCustomerInfoCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Checks the RevenueCat `wild_echo_pro` entitlement and caches the last known state locally
 * so bedtime stories remain accessible offline.
 */
class ProEntitlementRepository(private val prefs: SharedPreferences) {
    private val _isProUnlocked = MutableStateFlow(
        BuildConfig.DEBUG || prefs.getBoolean(KEY_PRO_CACHED, false),
    )
    val isProUnlocked: StateFlow<Boolean> = _isProUnlocked.asStateFlow()

    fun refreshEntitlement() {
        if (!WildEchoApp.isRevenueCatConfigured) return
        runCatching {
            Purchases.sharedInstance.getCustomerInfo(
                object : ReceiveCustomerInfoCallback {
                    override fun onReceived(customerInfo: CustomerInfo) {
                        val active = customerInfo.entitlements[WildEchoApp.PRO_ENTITLEMENT_ID]?.isActive == true
                        updateCachedEntitlement(active)
                    }

                    override fun onError(error: PurchasesError) {
                        // Keep offline cached entitlement state intact on network/SDK errors.
                    }
                },
            )
        }
    }

    fun restorePurchases(onResult: (Boolean) -> Unit) {
        if (!WildEchoApp.isRevenueCatConfigured) {
            onResult(_isProUnlocked.value)
            return
        }
        runCatching {
            Purchases.sharedInstance.restorePurchases(
                object : ReceiveCustomerInfoCallback {
                    override fun onReceived(customerInfo: CustomerInfo) {
                        val active = customerInfo.entitlements[WildEchoApp.PRO_ENTITLEMENT_ID]?.isActive == true
                        updateCachedEntitlement(active)
                        onResult(active)
                    }

                    override fun onError(error: PurchasesError) {
                        onResult(_isProUnlocked.value)
                    }
                },
            )
        }.onFailure { onResult(_isProUnlocked.value) }
    }

    fun updateCachedEntitlement(unlocked: Boolean) {
        _isProUnlocked.value = BuildConfig.DEBUG || unlocked
        prefs.edit().putBoolean(KEY_PRO_CACHED, unlocked).apply()
    }

    private companion object {
        const val KEY_PRO_CACHED = "wild_echo_pro_cached"
    }
}
