package com.noustudio.wildecho.data

import com.noustudio.wildecho.BuildConfig
import com.noustudio.wildecho.WildEchoApp
import android.content.SharedPreferences
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesError
import com.revenuecat.purchases.interfaces.ReceiveCustomerInfoCallback
import com.revenuecat.purchases.interfaces.UpdatedCustomerInfoListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Tracks the RevenueCat `wild_echo_pro` entitlement in real time and caches the last known state
 * locally so bedtime stories remain accessible offline.
 */
class ProEntitlementRepository(private val prefs: SharedPreferences) {
    private var cachedProEntitlement: Boolean = prefs.getBoolean(KEY_PRO_CACHED, false)

    private val _debugSimulateFree = MutableStateFlow(
        BuildConfig.DEBUG && prefs.getBoolean(KEY_DEBUG_SIMULATE_FREE, false),
    )
    val debugSimulateFree: StateFlow<Boolean> = _debugSimulateFree.asStateFlow()

    private val _isProUnlocked = MutableStateFlow(computeEffectiveUnlock())
    val isProUnlocked: StateFlow<Boolean> = _isProUnlocked.asStateFlow()

    private val customerInfoListener = UpdatedCustomerInfoListener { customerInfo ->
        applyCustomerInfo(customerInfo)
    }

    fun startListening() {
        if (!WildEchoApp.isRevenueCatConfigured) return
        runCatching {
            Purchases.sharedInstance.updatedCustomerInfoListener = customerInfoListener
        }
    }

    fun stopListening() {
        if (!WildEchoApp.isRevenueCatConfigured) return
        runCatching {
            if (Purchases.sharedInstance.updatedCustomerInfoListener === customerInfoListener) {
                Purchases.sharedInstance.updatedCustomerInfoListener = null
            }
        }
    }

    fun refreshEntitlement() {
        if (!WildEchoApp.isRevenueCatConfigured) return
        runCatching {
            Purchases.sharedInstance.getCustomerInfo(
                object : ReceiveCustomerInfoCallback {
                    override fun onReceived(customerInfo: CustomerInfo) {
                        applyCustomerInfo(customerInfo)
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
                        onResult(applyCustomerInfo(customerInfo))
                    }

                    override fun onError(error: PurchasesError) {
                        onResult(_isProUnlocked.value)
                    }
                },
            )
        }.onFailure { onResult(_isProUnlocked.value) }
    }

    fun applyCustomerInfo(customerInfo: CustomerInfo): Boolean {
        val active = customerInfo.entitlements[WildEchoApp.PRO_ENTITLEMENT_ID]?.isActive == true
        updateCachedEntitlement(active)
        return active
    }

    fun setDebugSimulateFree(enabled: Boolean) {
        if (!BuildConfig.DEBUG) return
        _debugSimulateFree.value = enabled
        prefs.edit().putBoolean(KEY_DEBUG_SIMULATE_FREE, enabled).apply()
        _isProUnlocked.value = computeEffectiveUnlock()
        if (enabled) refreshEntitlement()
    }

    fun updateCachedEntitlement(unlocked: Boolean) {
        cachedProEntitlement = unlocked
        prefs.edit().putBoolean(KEY_PRO_CACHED, unlocked).apply()
        _isProUnlocked.value = computeEffectiveUnlock()
    }

    private fun computeEffectiveUnlock(): Boolean = when {
        !BuildConfig.DEBUG -> cachedProEntitlement
        _debugSimulateFree.value -> cachedProEntitlement
        else -> true
    }

    private companion object {
        const val KEY_PRO_CACHED = "wild_echo_pro_cached"
        const val KEY_DEBUG_SIMULATE_FREE = "debug_simulate_free_user"
    }
}
