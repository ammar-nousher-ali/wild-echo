package com.origo.wildecho

import android.app.Application
import com.revenuecat.purchases.LogLevel
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesConfiguration

class WildEchoApp : Application() {
    override fun onCreate() {
        super.onCreate()
        if (isRevenueCatConfigured) {
            Purchases.logLevel = if (BuildConfig.DEBUG) LogLevel.DEBUG else LogLevel.WARN
            Purchases.configure(
                PurchasesConfiguration.Builder(this, BuildConfig.REVENUECAT_API_KEY).build(),
            )
        }
    }

    companion object {
        const val PRO_ENTITLEMENT_ID = "wild_echo_pro"

        /**
         * Replace with your live hosted Privacy Policy URL before Google Play release.
         * Must match the Privacy Policy URL entered in Google Play Console.
         */
        const val PRIVACY_POLICY_URL = "https://origo.wildecho.app/privacy"

        val isRevenueCatConfigured: Boolean
            get() = BuildConfig.REVENUECAT_API_KEY.isNotBlank() &&
                !BuildConfig.REVENUECAT_API_KEY.startsWith("goog_REPLACE")
    }
}
