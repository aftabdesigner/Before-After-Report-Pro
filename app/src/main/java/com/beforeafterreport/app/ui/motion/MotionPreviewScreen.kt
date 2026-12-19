package com.beforeafterreport.app.ui.motion

import android.provider.Settings
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.beforeafterreport.app.ui.settings.SettingsViewModel
import com.beforeafterreport.app.ui.splash.BrandMotionSplash
import com.beforeafterreport.core.common.media.BundledPhotos
import com.beforeafterreport.core.common.motion.MotionPolicy
import com.beforeafterreport.core.designsystem.R
import com.beforeafterreport.core.designsystem.component.BeforeAfterDivider
import com.beforeafterreport.core.designsystem.component.WorkPrimaryButton
import com.beforeafterreport.core.designsystem.component.WorkSecondaryButton
import com.beforeafterreport.core.designsystem.theme.DeepBrand
import com.beforeafterreport.core.designsystem.theme.ElectricLime
import com.beforeafterreport.core.designsystem.theme.KickerStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MotionPreviewRoute(
    onBack: () -> Unit,
    onReplayFirstLaunch: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    var replay by remember { mutableIntStateOf(0) }
    var tab by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    val reduced = MotionPolicy.reducedMotion(
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f),
    )
    val photos = when (tab) {
        1 -> BundledPhotos.detailingBefore to BundledPhotos.detailingAfter
        2 -> BundledPhotos.gardenBefore to BundledPhotos.gardenAfter
        else -> BundledPhotos.drivewayBefore to BundledPhotos.drivewayAfter
    }
    Scaffold(
        contentWindowInsets = com.beforeafterreport.core.designsystem.component.standaloneContentInsets(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.motion_preview)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(Modifier.fillMaxWidth().height(280.dp).clip(RoundedCornerShape(19.dp))) {
                BrandMotionSplash(
                    replayKey = replay,
                    subtitle = stringResource(R.string.splash_subtitle),
                    applySystemInsets = false,
                )
            }
            WorkSecondaryButton(stringResource(R.string.replay_logo), { replay += 1 }, Modifier.fillMaxWidth())
            BeforeAfterDivider(
                beforeModel = photos.first,
                afterModel = photos.second,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(244.dp),
                autoSweep = true,
                sweepDurationMs = 2200,
                reducedMotion = reduced,
            )
            if (tab == 1) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(16.dp)),
                ) {
                    AsyncImage(
                        model = BundledPhotos.detailingAfter,
                        contentDescription = stringResource(R.string.markup),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                    Canvas(Modifier.fillMaxSize()) {
                        val path = Path().apply {
                            moveTo(size.width * 0.76f, size.height * 0.30f)
                            cubicTo(size.width * 0.60f, size.height * 0.08f, size.width * 0.16f, size.height * 0.13f, size.width * 0.12f, size.height * 0.45f)
                            cubicTo(size.width * 0.08f, size.height * 0.78f, size.width * 0.50f, size.height * 0.90f, size.width * 0.76f, size.height * 0.61f)
                        }
                        drawPath(path, ElectricLime, style = Stroke(width = 8f, cap = StrokeCap.Round))
                    }
                }
            }
            if (tab == 2) {
                Column(
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .rotate(-6f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .padding(12.dp),
                ) {
                    Text(stringResource(R.string.app_name).uppercase(), color = DeepBrand, style = KickerStyle)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                        AsyncImage(BundledPhotos.gardenBefore, stringResource(R.string.before), Modifier.weight(1f).height(72.dp), contentScale = ContentScale.Crop)
                        AsyncImage(BundledPhotos.gardenAfter, stringResource(R.string.after), Modifier.weight(1f).height(72.dp), contentScale = ContentScale.Crop)
                    }
                    Canvas(Modifier.fillMaxWidth().height(32.dp).padding(top = 6.dp)) {
                        val path = Path().apply {
                            moveTo(8f, 20f)
                            quadraticTo(50f, 2f, 42f, 16f)
                            quadraticTo(80f, 28f, size.width - 16f, 18f)
                        }
                        drawPath(path, DeepBrand, style = Stroke(width = 3f, cap = StrokeCap.Round))
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                FilterChip(selected = tab == 0, onClick = { tab = 0 }, label = { Text(stringResource(R.string.compare)) })
                FilterChip(selected = tab == 1, onClick = { tab = 1 }, label = { Text(stringResource(R.string.markup)) })
                FilterChip(selected = tab == 2, onClick = { tab = 2 }, label = { Text(stringResource(R.string.sign_off)) })
            }
            Text(stringResource(R.string.motion_preview_hint))
            WorkPrimaryButton(stringResource(R.string.replay_first_launch), {
                viewModel.replayFirstLaunch()
                onReplayFirstLaunch()
            })
        }
    }
}
