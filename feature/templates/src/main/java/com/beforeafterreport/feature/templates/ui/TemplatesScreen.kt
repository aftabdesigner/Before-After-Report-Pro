package com.beforeafterreport.feature.templates.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.beforeafterreport.core.billing.entitlement.EntitlementRules
import com.beforeafterreport.core.database.entity.TradeTemplateEntity
import com.beforeafterreport.core.designsystem.component.ReportCard
import com.beforeafterreport.core.designsystem.component.StatusChip

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplatesScreen(
    state: TemplatesUiState,
    onBack: () -> Unit,
    onSelect: (TradeTemplateEntity) -> Unit,
    onCustomName: (String) -> Unit,
    onCustomDescription: (String) -> Unit,
    onCreateCustom: () -> Unit,
    onDeleteCustom: (Long) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Trade templates") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "intro", contentType = "intro") {
                Text(
                    if (state.isPro) "All trade templates and custom templates are unlocked."
                    else "Free includes General / Handyman plus Pressure Washing and Auto Detailing.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            items(state.templates, key = { it.id }, contentType = { "template" }) { template ->
                val locked = !EntitlementRules.canUseTemplate(state.isPro, template.name, template.isCustom, template.isFree)
                ReportCard(onClick = { onSelect(template) }) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(template.name, style = MaterialTheme.typography.titleMedium)
                        StatusChip(if (locked) "Pro" else if (template.isCustom) "Custom" else "Starter")
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(template.description, style = MaterialTheme.typography.bodyMedium)
                    if (template.isCustom) {
                        OutlinedButton(onClick = { onDeleteCustom(template.id) }) { Text("Delete") }
                    }
                }
            }
            item(key = "custom", contentType = "custom") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Custom template", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(state.customName, onCustomName, Modifier.fillMaxWidth(), label = { Text("Name") })
                    OutlinedTextField(state.customDescription, onCustomDescription, Modifier.fillMaxWidth(), label = { Text("Description") })
                    Button(onClick = onCreateCustom, modifier = Modifier.fillMaxWidth()) {
                        Text(if (state.isPro) "Save custom template" else "Unlock custom templates")
                    }
                }
            }
        }
    }
}
