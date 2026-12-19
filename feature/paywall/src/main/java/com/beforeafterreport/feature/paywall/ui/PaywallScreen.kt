package com.beforeafterreport.feature.paywall.ui

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.beforeafterreport.core.billing.entitlement.EntitlementRules
import com.beforeafterreport.core.designsystem.component.ReportCard
import com.beforeafterreport.core.designsystem.component.StatusChip

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaywallScreen(
    state: PaywallUiState,
    onClose: () -> Unit,
    onPurchase: (Activity?, String) -> Unit,
    onRestore: () -> Unit,
) {
    val activity = LocalContext.current as? Activity
    Scaffold(
        contentWindowInsets = com.beforeafterreport.core.designsystem.component.standaloneContentInsets(),
        topBar = {
            TopAppBar(
                title = { Text("PDF Work Report Pro") },
                actions = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Filled.Close, contentDescription = "Close")
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "hero", contentType = "hero") {
                Column {
                    val headline = when (state.reason.uppercase()) {
                        "LIMIT", "FREE_REPORT_LIMIT" -> "Keep every job on file."
                        "TEMPLATE", "TRADE_TEMPLATES", "CUSTOM_TEMPLATE" -> "Unlock every field kit."
                        "BRAND", "COMPANY_LOGO", "REMOVE_FOOTER" -> "Put your company on every PDF."
                        else -> "Upgrade to PDF Work Report Pro"
                    }
                    Text(headline, style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Pro unlocks unlimited reports, every trade template, custom templates, company logo branding, multi-pair batch reports, and a clean PDF without the free-tier footer.",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Yearly plan is the best value at ${EntitlementRules.YEARLY_ANCHOR_PRICE}.", style = MaterialTheme.typography.titleMedium)
                }
            }
            items(state.offers, key = { it.sku }, contentType = { "offer" }) { offer ->
                ReportCard {
                    if (offer.sku == EntitlementRules.YEARLY_SKU) {
                        StatusChip("Best value")
                        Spacer(Modifier.height(8.dp))
                    }
                    Text(offer.title, style = MaterialTheme.typography.titleLarge)
                    Text(offer.priceLabel, style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { onPurchase(activity, offer.sku) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Continue with ${offer.title}")
                    }
                }
            }
            item(key = "restore", contentType = "restore") {
                if (state.message != null) {
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                }
                OutlinedButton(onClick = onRestore, modifier = Modifier.fillMaxWidth()) {
                    Text("Restore purchases")
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "No ads. Signature capture stays free. You can keep using the free tier after closing this screen.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}
