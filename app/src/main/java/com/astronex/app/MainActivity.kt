package com.astronex.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.astronex.app.ads.AdsManager
import com.astronex.app.billing.PlayBillingManager
import com.astronex.app.data.FirebaseRepository
import com.astronex.app.data.configureAppCheck
import com.astronex.app.state.AstroRashiViewModel
import com.astronex.app.ui.components.layout.AstroRashiAppRoot
import com.astronex.app.ui.theme.AstroRashiTheme
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    internal val viewModel: AstroRashiViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        AdsManager.markAppLaunch()
        viewModel.hydrateFromPrefs(this)
        handleFirebaseEmailLinkIntent(intent)

        val billingManager = PlayBillingManager.getInstance(this)
        billingManager.startConnection()

        lifecycleScope.launch {
            combine(
                billingManager.isBillingReady,
                billingManager.isPremiumActive,
                billingManager.isAdFreePurchased
            ) { ready, prem, adFree ->
                Triple(ready, prem, adFree)
            }.collect { (ready, prem, adFree) ->
                if (ready) {
                    viewModel.syncEntitlementsFromBilling(isPremium = prem, isAdFree = adFree)
                }
            }
        }

        val userState = viewModel.user.value
        if (!userState.isAdFree && !userState.isPremium) {
            AdsManager.requestUmpConsent(this) {
                AdsManager.initialize(this)
            }
        }
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            AstroRashiTheme {
                AstroRashiAppRoot(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val billingManager = PlayBillingManager.getInstance(this)
        if (billingManager.isBillingReady.value) {
            billingManager.queryPurchases()
        } else {
            billingManager.startConnection()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleFirebaseEmailLinkIntent(intent)
    }

    private fun handleFirebaseEmailLinkIntent(incoming: Intent?) {
        val link = incoming?.data?.toString() ?: return
        if (!FirebaseRepository.isFirebaseConfigured(this)) return
        val prefs = getSharedPreferences(AstroRashiViewModel.PREFS_NAME, MODE_PRIVATE)
        val pendingEmail = prefs.getString(AstroRashiViewModel.KEY_EMAIL_SIGNIN_PENDING, null)
            ?.takeIf { it.isNotBlank() } ?: return
        lifecycleScope.launch {
            val res = FirebaseRepository.completeEmailLinkSignIn(this@MainActivity, pendingEmail, link)
            if (res.isSuccess) {
                prefs.edit().remove(AstroRashiViewModel.KEY_EMAIL_SIGNIN_PENDING).apply()
            }
        }
    }
}
