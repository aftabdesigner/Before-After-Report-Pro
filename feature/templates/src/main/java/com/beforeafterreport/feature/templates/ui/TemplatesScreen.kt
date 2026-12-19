package com.beforeafterreport.feature.templates.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.beforeafterreport.core.billing.entitlement.EntitlementRules
import com.beforeafterreport.core.common.media.BundledPhotos
import com.beforeafterreport.core.database.entity.TradeTemplateEntity
import com.beforeafterreport.core.designsystem.R
import com.beforeafterreport.core.designsystem.component.StatusChip
import com.beforeafterreport.core.designsystem.component.safeClickable
import com.beforeafterreport.core.designsystem.theme.KickerStyle
import com.beforeafterreport.core.designsystem.theme.workColors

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
    val colors = workColors()
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Text(
            stringResource(R.string.field_kits),
            style = KickerStyle,
            color = colors.mut,
            modifier = Modifier.padding(vertical = 8.dp),
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 20.dp),
        ) {
            item(key = "intro", span = { GridItemSpan(2) }, contentType = "intro") {
                Text(
                    if (state.isPro) stringResource(R.string.templates_pro_unlocked)
                    else stringResource(R.string.templates_free_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.mut,
                )
            }
            items(state.templates, key = { it.id }, contentType = { "template" }) { template ->
                val locked = !EntitlementRules.canUseTemplate(state.isPro, template.name, template.isCustom, template.isFree)
                Column(
                    Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.paper)
                        .safeClickable { onSelect(template) },
                ) {
                    Box {
                        Image(
                            painter = painterResource(BundledPhotos.coverForTrade(template.name)),
                            contentDescription = template.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp),
                            contentScale = ContentScale.Crop,
                        )
                        Box(
                            Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp),
                        ) {
                            StatusChip(
                                if (locked) stringResource(R.string.chip_pro)
                                else if (template.isCustom) stringResource(R.string.chip_custom)
                                else stringResource(R.string.chip_starter),
                            )
                        }
                    }
                    Column(Modifier.padding(10.dp)) {
                        Text(template.name, style = MaterialTheme.typography.titleMedium, color = colors.ink)
                        Spacer(Modifier.height(4.dp))
                        Text(template.description, style = MaterialTheme.typography.bodyMedium, color = colors.mut, maxLines = 2)
                        if (template.isCustom) {
                            OutlinedButton(onClick = { onDeleteCustom(template.id) }) { Text(stringResource(R.string.delete)) }
                        }
                    }
                }
            }
            item(key = "custom", span = { GridItemSpan(2) }, contentType = "custom") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                    Text(stringResource(R.string.custom_template), style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(state.customName, onCustomName, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.template_name)) })
                    OutlinedTextField(state.customDescription, onCustomDescription, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.template_description)) })
                    Button(onClick = onCreateCustom, modifier = Modifier.fillMaxWidth()) {
                        Text(if (state.isPro) stringResource(R.string.save_custom_template) else stringResource(R.string.unlock_custom_templates))
                    }
                }
            }
        }
    }
}
