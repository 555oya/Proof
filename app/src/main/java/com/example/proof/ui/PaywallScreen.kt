package com.example.proof.ui

import android.app.Activity
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.proof.R
import com.example.proof.billing.BillingManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaywallScreen(
    billingManager: BillingManager,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.paywall_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                stringResource(R.string.paywall_title),
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(Modifier.height(16.dp))
            Text(
                stringResource(R.string.paywall_bullets),
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(Modifier.height(32.dp))

            Button(
                onClick = {
                    activity?.let { billingManager.launchPurchase(it, BillingManager.PRODUCT_SUBSCRIPTION) }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.paywall_subscribe))
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = {
                    activity?.let { billingManager.launchPurchase(it, BillingManager.PRODUCT_LIFETIME) }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.paywall_lifetime))
            }
            Spacer(Modifier.height(24.dp))
            Text(
                stringResource(R.string.paywall_footer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}