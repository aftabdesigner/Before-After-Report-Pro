package com.beforeafterreport.app.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.beforeafterreport.core.designsystem.component.BeforeAfterDivider
import com.beforeafterreport.core.designsystem.component.WorkPrimaryButton
import com.beforeafterreport.core.designsystem.component.WorkSecondaryButton
import com.beforeafterreport.core.designsystem.component.safeClickable
import com.beforeafterreport.core.designsystem.theme.DeepBrand
import com.beforeafterreport.core.designsystem.theme.ElectricLime
import com.beforeafterreport.core.designsystem.theme.KickerStyle
import com.beforeafterreport.core.designsystem.theme.WorkDimens
import com.beforeafterreport.core.designsystem.theme.workColors

@Composable
fun OnboardingScreen(
    state: OnboardingUiState,
    onQuery: (String) -> Unit,
    onLanguage: (String) -> Unit,
    onTrade: (String) -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    onStartFirst: () -> Unit,
) {
    val colors = workColors()
    Column(
        Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 16.dp),
    ) {
        when (state.step) {
            0 -> LanguageStep(state, onQuery, onLanguage, onNext)
            1 -> SlideStep(
                kicker = "01  COMPARE",
                title = "Drag to reveal the finish",
                body = "Slide the lime divider across a live before and after pair.",
            ) {
                BeforeAfterDivider(beforeModel = null, afterModel = null, modifier = Modifier.fillMaxWidth().height(240.dp))
            }
            2 -> SlideStep(
                kicker = "02  MARK UP",
                title = "Circle what changed",
                body = "A lime annotation stroke shows clients exactly where the work happened.",
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(WorkDimens.HeroRadius))
                        .background(DeepBrand),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("LIME STROKE DEMO", color = ElectricLime, style = KickerStyle)
                }
            }
            3 -> SlideStep(
                kicker = "03  SIGN & SEND",
                title = "Hand over a client-ready PDF",
                body = "A tilted report sheet and signature block preview the finished job file.",
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        Modifier
                            .rotate(-8f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .padding(20.dp),
                    ) {
                        Text("PDF WORK REPORT", color = DeepBrand, style = KickerStyle)
                        Spacer(Modifier.height(12.dp))
                        Box(Modifier.fillMaxWidth().height(48.dp).background(Color(0xFFE6F1E9)))
                        Spacer(Modifier.height(12.dp))
                        Text("Client signature", color = DeepBrand)
                    }
                }
            }
            else -> TradeStep(state, onTrade, onSkip, onStartFirst)
        }
        if (state.step in 1..3) {
            Spacer(Modifier.height(16.dp))
            WorkPrimaryButton(if (state.step == 3) "Choose your trade" else "Continue", onNext)
        }
    }
}

@Composable
private fun ColumnScope.LanguageStep(
    state: OnboardingUiState,
    onQuery: (String) -> Unit,
    onLanguage: (String) -> Unit,
    onNext: () -> Unit,
) {
    val colors = workColors()
    Text("LANGUAGE", style = KickerStyle, color = colors.mut)
    Spacer(Modifier.height(8.dp))
    Text("Choose your language", style = MaterialTheme.typography.headlineMedium, color = colors.ink)
    Spacer(Modifier.height(12.dp))
    OutlinedTextField(
        value = state.query,
        onValueChange = onQuery,
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Search languages") },
        singleLine = true,
        shape = RoundedCornerShape(WorkDimens.InputRadius),
    )
    Spacer(Modifier.height(12.dp))
    LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(state.languages, key = { it.tag }, contentType = { "lang" }) { language ->
            val selected = language.tag == state.selectedLanguage
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(WorkDimens.CardRadius))
                    .background(if (selected) colors.soft else colors.paper)
                    .safeClickable { onLanguage(language.tag) }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(language.nativeName, style = MaterialTheme.typography.titleMedium, color = colors.ink)
                    Text("${language.englishName} · ${language.region}", color = colors.mut)
                }
                if (language.tag != "en") {
                    Text("EN", style = KickerStyle, color = colors.mut, modifier = Modifier.padding(end = 8.dp))
                }
                Box(
                    Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(if (selected) ElectricLime else colors.line),
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) Icon(Icons.Filled.Check, contentDescription = null, tint = DeepBrand)
                }
            }
        }
    }
    WorkPrimaryButton("Continue", onNext)
}

@Composable
private fun ColumnScope.SlideStep(
    kicker: String,
    title: String,
    body: String,
    content: @Composable () -> Unit,
) {
    val colors = workColors()
    Text(kicker, style = KickerStyle, color = colors.mut)
    Spacer(Modifier.height(8.dp))
    Text(title, style = MaterialTheme.typography.headlineMedium, color = colors.ink)
    Spacer(Modifier.height(8.dp))
    Text(body, color = colors.mut)
    Spacer(Modifier.height(16.dp))
    content()
    Spacer(Modifier.weight(1f))
}

@Composable
private fun ColumnScope.TradeStep(
    state: OnboardingUiState,
    onTrade: (String) -> Unit,
    onSkip: () -> Unit,
    onStartFirst: () -> Unit,
) {
    val colors = workColors()
    Text("TRADE SETUP", style = KickerStyle, color = colors.mut)
    Spacer(Modifier.height(8.dp))
    Text("What work do you document?", style = MaterialTheme.typography.headlineMedium, color = colors.ink)
    Spacer(Modifier.height(12.dp))
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.weight(1f),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(state.trades, key = { it }, contentType = { "trade" }) { trade ->
            val selected = trade == state.selectedTrade
            Column(
                Modifier
                    .clip(RoundedCornerShape(WorkDimens.CardRadius))
                    .background(if (selected) colors.soft else colors.paper)
                    .safeClickable { onTrade(trade) }
                    .padding(16.dp),
            ) {
                Text(trade, style = MaterialTheme.typography.titleMedium, color = colors.ink)
            }
        }
    }
    WorkSecondaryButton("Skip", onSkip, Modifier.fillMaxWidth())
    Spacer(Modifier.height(8.dp))
    WorkPrimaryButton("Start first report", onStartFirst)
}
