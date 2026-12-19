package com.beforeafterreport.app.ui.splash

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.beforeafterreport.core.common.motion.MotionPolicy
import com.beforeafterreport.core.designsystem.R
import com.beforeafterreport.core.designsystem.brand.BrandMark
import com.beforeafterreport.core.designsystem.brand.BrandMotionProgress
import com.beforeafterreport.core.designsystem.theme.ElectricLime
import com.beforeafterreport.core.designsystem.theme.KickerStyle
import com.beforeafterreport.core.designsystem.theme.WordmarkStyle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val SplashForest = Color(0xFF082B29)

@Composable
fun BrandMotionSplash(
    replayKey: Int = 0,
    subtitle: String = stringResource(R.string.splash_subtitle),
    applySystemInsets: Boolean = true,
) {
    val context = LocalContext.current
    val scaleSetting = Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f,
    )
    val reduced = MotionPolicy.reducedMotion(scaleSetting)

    val arriveY = remember { Animatable(if (reduced) 0f else 18f) }
    val arriveScale = remember { Animatable(if (reduced) 1f else 0.76f) }
    val arriveRotate = remember { Animatable(if (reduced) 0f else -8f) }
    var fold by remember { mutableFloatStateOf(if (reduced) 1f else 0.05f) }
    var rule1 by remember { mutableFloatStateOf(if (reduced) 1f else 0f) }
    var rule2 by remember { mutableFloatStateOf(if (reduced) 1f else 0f) }
    var tick by remember { mutableFloatStateOf(if (reduced) 1f else 0f) }
    val titleAlpha = remember { Animatable(if (reduced) 1f else 0f) }
    val titleY = remember { Animatable(if (reduced) 0f else 10f) }
    val subtitleAlpha = remember { Animatable(if (reduced) 1f else 0f) }
    val subtitleY = remember { Animatable(if (reduced) 0f else 10f) }
    val load = remember { Animatable(if (reduced) 1f else 0f) }

    LaunchedEffect(replayKey, reduced) {
        if (reduced) {
            arriveY.snapTo(0f)
            arriveScale.snapTo(1f)
            arriveRotate.snapTo(0f)
            fold = 1f
            rule1 = 1f
            rule2 = 1f
            tick = 1f
            titleAlpha.snapTo(1f)
            titleY.snapTo(0f)
            subtitleAlpha.snapTo(1f)
            subtitleY.snapTo(0f)
            load.snapTo(1f)
            return@LaunchedEffect
        }
        arriveY.snapTo(18f)
        arriveScale.snapTo(0.76f)
        arriveRotate.snapTo(-8f)
        fold = 0.05f
        rule1 = 0f
        rule2 = 0f
        tick = 0f
        titleAlpha.snapTo(0f)
        titleY.snapTo(10f)
        subtitleAlpha.snapTo(0f)
        subtitleY.snapTo(10f)
        load.snapTo(0f)

        launch {
            arriveY.animateTo(0f, tween(540, easing = EaseOut))
        }
        launch {
            arriveRotate.animateTo(0f, tween(540, easing = EaseOut))
        }
        launch {
            arriveScale.animateTo(
                1f,
                keyframes {
                    durationMillis = 540
                    0.76f at 0
                    1.035f at 378
                    1f at 540
                },
            )
        }
        launch {
            delay(310)
            val start = 0.05f
            val steps = 18
            repeat(steps) { index ->
                fold = start + (1f - start) * ((index + 1) / steps.toFloat())
                delay(20)
            }
            fold = 1f
        }
        launch {
            delay(410)
            animateProgress(350) { rule1 = it }
        }
        launch {
            delay(540)
            animateProgress(350) { rule2 = it }
        }
        launch {
            delay(720)
            animateProgress(500) { tick = it }
        }
        launch {
            delay(800)
            launch { titleAlpha.animateTo(1f, tween(470, easing = EaseOut)) }
            titleY.animateTo(0f, tween(470, easing = EaseOut))
        }
        launch {
            delay(1000)
            launch { subtitleAlpha.animateTo(1f, tween(470, easing = EaseOut)) }
            subtitleY.animateTo(0f, tween(470, easing = EaseOut))
        }
        launch {
            load.animateTo(1f, tween(1800, easing = LinearEasing))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SplashForest)
            .then(if (applySystemInsets) Modifier.statusBarsPadding().navigationBarsPadding() else Modifier)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .offset(y = arriveY.value.dp)
                .scale(arriveScale.value)
                .rotate(arriveRotate.value)
                .size(100.dp)
                .shadow(13.dp, RoundedCornerShape(percent = 23), ambientColor = Color(0x70001F1F), spotColor = Color(0x70001F1F))
                .border(1.dp, Color(0x26FFFFFF), RoundedCornerShape(percent = 23))
                .clip(RoundedCornerShape(percent = 23)),
        ) {
            BrandMark(
                size = 100.dp,
                progress = BrandMotionProgress(fold, rule1, rule2, tick),
            )
        }
        Spacer(Modifier.height(22.dp))
        Text(
            stringResource(R.string.app_name),
            color = Color.White,
            style = WordmarkStyle.copy(fontSize = 32.sp, lineHeight = 36.sp),
            modifier = Modifier
                .alpha(titleAlpha.value)
                .offset(y = titleY.value.dp),
        )
        Text(
            subtitle,
            style = KickerStyle.copy(letterSpacing = 2.sp, fontSize = 10.sp),
            color = Color(0xFFD3E7DF),
            modifier = Modifier
                .alpha(subtitleAlpha.value)
                .offset(y = subtitleY.value.dp),
        )
        Spacer(Modifier.height(24.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0x33FFFFFF)),
        ) {
            Box(
                Modifier
                    .fillMaxWidth(load.value)
                    .height(6.dp)
                    .background(ElectricLime),
            )
        }
    }
}

private suspend fun animateProgress(durationMs: Int, onValue: (Float) -> Unit) {
    val steps = (durationMs / 16).coerceAtLeast(1)
    repeat(steps) { index ->
        onValue((index + 1) / steps.toFloat())
        delay(16)
    }
    onValue(1f)
}
