// ProofApp.kt
package com.example.proof

import android.app.Application
import com.example.proof.billing.BillingManager
import com.example.proof.data.UserPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class ProofApp : Application() {
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    lateinit var billingManager: BillingManager
        private set

    override fun onCreate() {
        super.onCreate()
        val prefs = UserPreferences(this)
        billingManager = BillingManager(this, prefs, appScope)
        billingManager.startConnection()
    }
}