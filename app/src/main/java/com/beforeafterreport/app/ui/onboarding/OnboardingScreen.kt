package com.beforeafterreport.app.ui.onboarding

import android.provider.Settings
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.beforeafterreport.core.common.locale.LanguageFlags
import com.beforeafterreport.core.common.media.BundledPhotos
import com.beforeafterreport.core.common.motion.MotionPolicy
import com.beforeafterreport.core.designsystem.R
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
    onCompanyName: (String) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSkip: () -> Unit,
    onStartFirst: () -> Unit,
) {
    val colors = workColors()
    val context = LocalContext.current
    val reduced = MotionPolicy.reducedMotion(
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f),
    )
    Column(
        Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 16.dp),
    ) {
        when (state.step) {
            0 -> LanguageStep(state, onQuery, onLanguage, onNext, onSkip)
            1 -> SlideStep(
                kicker = stringResource(R.string.onboarding_kicker_compare),
                title = stringResource(R.string.onboarding_slide_1_title),
                body = stringResource(R.string.onboarding_slide_1_body),
                step = 1,
            ) {
                BeforeAfterDivider(
                    beforeModel = BundledPhotos.drivewayBefore,
                    afterModel = BundledPhotos.drivewayAfter,
                    modifier = Modifier.fillMaxWidth().height(240.dp),
                    autoSweep = true,
                    sweepDurationMs = 1600,
                    reducedMotion = reduced,
                )
            }
            2 -> SlideStep(
                kicker = stringResource(R.string.onboarding_kicker_markup),
                title = stringResource(R.string.onboarding_slide_2_title),
                body = stringResource(R.string.onboarding_slide_2_body),
                step = 2,
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(WorkDimens.HeroRadius)),
                ) {
                    AsyncImage(
                        model = BundledPhotos.detailingAfter,
                        contentDescription = stringResource(R.string.after),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                    Canvas(Modifier.fillMaxSize()) {
                        val path = Path().apply {
                            moveTo(size.width * 0.76f, size.height * 0.30f)
                            cubicTo(
                                size.width * 0.60f, size.height * 0.08f,
                                size.width * 0.16f, size.height * 0.13f,
                                size.width * 0.12f, size.height * 0.45f,
                            )
                            cubicTo(
                                size.width * 0.08f, size.height * 0.78f,
                                size.width * 0.50f, size.height * 0.90f,
                                size.width * 0.76f, size.height * 0.61f,
                            )
                            cubicTo(
                                size.width * 0.97f, size.height * 0.38f,
                                size.width * 0.74f, size.height * 0.16f,
                                size.width * 0.42f, size.height * 0.21f,
                            )
                        }
                        drawPath(path, ElectricLime, style = Stroke(width = 8f, cap = StrokeCap.Round))
                    }
                }
            }
            3 -> SlideStep(
                kicker = stringResource(R.string.onboarding_kicker_sign),
                title = stringResource(R.string.onboarding_slide_3_title),
                body = stringResource(R.string.onboarding_slide_3_body),
                step = 3,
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
                            .padding(16.dp),
                    ) {
                        Text(stringResource(R.string.app_name).uppercase(), color = DeepBrand, style = KickerStyle)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AsyncImage(
                                model = BundledPhotos.gardenBefore,
                                contentDescription = stringResource(R.string.before),
                                modifier = Modifier.weight(1f).height(72.dp).clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop,
                            )
                            AsyncImage(
                                model = BundledPhotos.gardenAfter,
                                contentDescription = stringResource(R.string.after),
                                modifier = Modifier.weight(1f).height(72.dp).clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Canvas(Modifier.fillMaxWidth().height(36.dp)) {
                            val path = Path().apply {
                                moveTo(8f, 24f)
                                quadraticTo(50f, 2f, 42f, 16f)
                                quadraticTo(34f, 30f, 25f, 34f)
                                quadraticTo(89f, -8f, 66f, 14f)
                                quadraticTo(74f, 22f, 87f, 23f)
                            }
                            drawPath(path, DeepBrand, style = Stroke(width = 3f, cap = StrokeCap.Round))
                            drawLine(DeepBrand, Offset(35f, 32f), Offset(size.width - 12f, 26f), strokeWidth = 2f)
                        }
                    }
                }
            }
            else -> TradeStep(state, onTrade, onCompanyName, onSkip, onStartFirst, onPrevious)
        }
        if (state.step in 1..3) {
            Spacer(Modifier.height(12.dp))
            StepDots(state.step)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WorkSecondaryButton(stringResource(R.string.previous), onPrevious, Modifier.weight(1f))
                WorkSecondaryButton(stringResource(R.string.skip), onSkip, Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            WorkPrimaryButton(
                if (state.step == 3) stringResource(R.string.choose_trade_cta) else stringResource(R.string.continue_label),
                onNext,
            )
        }
    }
}

@Composable
private fun StepDots(step: Int) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        repeat(3) { index ->
            Box(
                Modifier
                    .padding(horizontal = 4.dp)
                    .size(if (index + 1 == step) 10.dp else 8.dp)
                    .clip(CircleShape)
                    .background(if (index + 1 == step) ElectricLime else Color(0xFFD9E3DC)),
            )
        }
    }
}

@Composable
private fun ColumnScope.LanguageStep(
    state: OnboardingUiState,
    onQuery: (String) -> Unit,
    onLanguage: (String) -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit,
) {
    val colors = workColors()
    Text(stringResource(R.string.language_kicker), style = KickerStyle, color = colors.mut)
    Spacer(Modifier.height(8.dp))
    Text(stringResource(R.string.choose_language), style = MaterialTheme.typography.headlineMedium, color = colors.ink)
    Spacer(Modifier.height(12.dp))
    BeforeAfterDivider(
        beforeModel = BundledPhotos.drivewayBefore,
        afterModel = BundledPhotos.drivewayAfter,
        modifier = Modifier.fillMaxWidth().height(120.dp),
    )
    Spacer(Modifier.height(12.dp))
    OutlinedTextField(
        value = state.query,
        onValueChange = onQuery,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(stringResource(R.string.search_languages)) },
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
                Image(
                    painter = painterResource(LanguageFlags.drawableRes(language.flagKey)),
                    contentDescription = language.englishName,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    contentScale = ContentScale.Crop,
                )
                Spacer(Modifier.size(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(language.nativeName, style = MaterialTheme.typography.titleMedium, color = colors.ink)
                    Text("${language.englishName} · ${language.region}", color = colors.mut)
                }
                if (!language.translated) {
                    Text(stringResource(R.string.english_fallback), style = KickerStyle, color = colors.mut, modifier = Modifier.padding(end = 8.dp))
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
    WorkSecondaryButton(stringResource(R.string.skip), onSkip, Modifier.fillMaxWidth())
    Spacer(Modifier.height(8.dp))
    WorkPrimaryButton(stringResource(R.string.continue_label), onNext)
}

@Composable
private fun ColumnScope.SlideStep(
    kicker: String,
    title: String,
    body: String,
    step: Int,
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
    onCompanyName: (String) -> Unit,
    onSkip: () -> Unit,
    onStartFirst: () -> Unit,
    onPrevious: () -> Unit,
) {
    val colors = workColors()
    Text(stringResource(R.string.trade_setup), style = KickerStyle, color = colors.mut)
    Spacer(Modifier.height(8.dp))
    Text(stringResource(R.string.choose_trade), style = MaterialTheme.typography.headlineMedium, color = colors.ink)
    Spacer(Modifier.height(12.dp))
    OutlinedTextField(
        value = state.companyName,
        onValueChange = onCompanyName,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(stringResource(R.string.company_name_optional)) },
        singleLine = true,
        shape = RoundedCornerShape(WorkDimens.InputRadius),
    )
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
                Icon(
                    painter = painterResource(tradeIcon(trade)),
                    contentDescription = trade,
                    tint = DeepBrand,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.height(8.dp))
                Text(trade, style = MaterialTheme.typography.titleMedium, color = colors.ink)
            }
        }
    }
    WorkSecondaryButton(stringResource(R.string.previous), onPrevious, Modifier.fillMaxWidth())
    Spacer(Modifier.height(8.dp))
    WorkSecondaryButton(stringResource(R.string.skip), onSkip, Modifier.fillMaxWidth())
    Spacer(Modifier.height(8.dp))
    WorkPrimaryButton(stringResource(R.string.start_first_report), onStartFirst)
}

private fun tradeIcon(trade: String): Int = when (trade.lowercase()) {
    "pressure washing" -> R.drawable.ic_trade_wash
    "auto detailing" -> R.drawable.ic_trade_car
    "landscaping" -> R.drawable.ic_trade_yard
    "cleaning" -> R.drawable.ic_trade_clean
    "hvac service" -> R.drawable.ic_trade_hvac
    "roofing" -> R.drawable.ic_trade_roof
    "remodeling" -> R.drawable.ic_trade_remodel
    "pest control" -> R.drawable.ic_trade_pest
    "handyman" -> R.drawable.ic_trade_handyman
    else -> R.drawable.ic_trade_other
}
