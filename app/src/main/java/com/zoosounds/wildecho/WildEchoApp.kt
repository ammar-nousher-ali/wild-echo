package com.zoosounds.wildecho

import android.app.Application
import com.revenuecat.purchases.LogLevel
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesConfiguration

class WildEchoApp : Application() {
    override fun onCreate() {
        super.onCreate()
        if (isRevenueCatConfigured) {
            Purchases.logLevel = LogLevel.WARN
            Purchases.configure(
                PurchasesConfiguration.Builder(this, REVENUECAT_API_KEY).build(),
            )
        }
    }

    companion object {
        // Replace with your real Google Play public API key from the RevenueCat dashboard.
        const val REVENUECAT_API_KEY = "goog_REPLACE_WITH_REVENUECAT_PUBLIC_KEY"
        const val PRO_ENTITLEMENT_ID = "wild_echo_pro"

        val isRevenueCatConfigured: Boolean
            get() = REVENUECAT_API_KEY.isNotBlank() && !REVENUECAT_API_KEY.startsWith("goog_REPLACE")
    }
}
