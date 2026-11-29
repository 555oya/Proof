package com.example.proof

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.proof.billing.BillingManager
import com.example.proof.data.UserPreferences
import com.example.proof.ui.CameraScreen
import com.example.proof.ui.HabitDetailScreen
import com.example.proof.ui.HabitListScreen
import com.example.proof.ui.LanguagePickerScreen
import com.example.proof.ui.PaywallScreen
import com.example.proof.viewmodel.HabitDetailViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            android.util.Log.d("MainActivity", "POST_NOTIFICATIONS granted=$granted")
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestNotificationPermissionIfNeeded()
        applySavedLocale()

        setContent {
            MaterialTheme {
                Surface {
                    ProofAppRoot(billingManager = (application as ProofApp).billingManager)
                }
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun applySavedLocale() {
        val prefs = UserPreferences(this)
        val saved = runBlocking { prefs.language.first() }
        if (saved != null) {
            AppCompatDelegate.setApplicationLocales(
                LocaleListCompat.forLanguageTags(saved)
            )
        }
    }
}

@Composable
private fun ProofAppRoot(billingManager: BillingManager) {
    val context = LocalContext.current
    val prefs = remember { UserPreferences(context) }
    val scope = rememberCoroutineScope()

    val savedLanguage by prefs.language.collectAsStateWithLifecycle(initialValue = null)

    if (savedLanguage == null) {
        LanguagePickerScreen(
            onLanguageSelected = { tag ->
                scope.launch {
                    prefs.setLanguage(tag)
                    AppCompatDelegate.setApplicationLocales(
                        LocaleListCompat.forLanguageTags(tag)
                    )
                }
            }
        )
    } else {
        ProofNavGraph(billingManager = billingManager)
    }
}

@Composable
private fun ProofNavGraph(billingManager: BillingManager) {
    val nav = rememberNavController()

    NavHost(nav, startDestination = "list") {
        composable("list") {
            HabitListScreen(
                onOpenHabit = { id -> nav.navigate("detail/$id") },
                onOpenPaywall = { nav.navigate("paywall") }
            )
        }

        composable("detail/{habitId}") { entry ->
            val habitId = entry.arguments?.getString("habitId") ?: return@composable
            val sharedVm: HabitDetailViewModel = viewModel()
            HabitDetailScreen(
                habitId = habitId,
                onBack = { nav.popBackStack() },
                onTakePhoto = { id -> nav.navigate("camera/$id") }
            )
        }

        composable("camera/{habitId}") { entry ->
            val habitId = entry.arguments?.getString("habitId") ?: return@composable
            val sharedVm: HabitDetailViewModel = viewModel()
            CameraScreen(
                habitId = habitId,
                onDone = { nav.popBackStack() },
                vm = sharedVm
            )
        }

        composable("paywall") {
            PaywallScreen(
                billingManager = billingManager,
                onBack = { nav.popBackStack() }
            )
        }
    }
}