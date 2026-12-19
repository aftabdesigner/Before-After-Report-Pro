package com.beforeafterreport.core.designsystem.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.beforeafterreport.core.designsystem.R
import com.beforeafterreport.core.designsystem.theme.DeepBrand
import com.beforeafterreport.core.designsystem.theme.ElectricLime
import com.beforeafterreport.core.designsystem.theme.KickerStyle
import com.beforeafterreport.core.designsystem.theme.WorkDimens
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun BeforeAfterDivider(
    beforeModel: Any?,
    afterModel: Any?,
    modifier: Modifier = Modifier,
    initialSplit: Float = 0.5f,
    beforeFallback: Color = Color(0xFF6E7F78),
    afterFallback: Color = Color(0xFF1F6B4A),
    autoSweep: Boolean = false,
    sweepDurationMs: Int = 1600,
    reducedMotion: Boolean = false,
) {
    var split by remember { mutableFloatStateOf(initialSplit.coerceIn(0.08f, 0.92f)) }
    var userControlled by remember { mutableStateOf(false) }
    val sweep = rememberInfiniteTransition(label = "divider-sweep")
    val sweepProgress by sweep.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(sweepDurationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "divider-sweep-progress",
    )
    LaunchedEffect(autoSweep, reducedMotion, userControlled, sweepProgress) {
        if (autoSweep && !reducedMotion && !userControlled) {
            split = (0.5f + 0.22f * sin(2.0 * Math.PI * sweepProgress).toFloat()).coerceIn(0.08f, 0.92f)
        }
    }
    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(21.dp))
            .clipToBounds()
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { userControlled = true },
                ) { change, _ ->
                    change.consume()
                    split = (change.position.x / size.width.toFloat()).coerceIn(0.08f, 0.92f)
                }
            },
    ) {
        val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val splitPx = widthPx * split
        Box(Modifier.fillMaxSize().background(afterFallback)) {
            if (afterModel != null) {
                AsyncImage(
                    model = afterModel,
                    contentDescription = stringResource(R.string.after),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
        }
        Box(
            Modifier
                .fillMaxHeight()
                .width(with(LocalDensity.current) { splitPx.toDp() })
                .clipToBounds()
                .background(beforeFallback),
        ) {
            if (beforeModel != null) {
                AsyncImage(
                    model = beforeModel,
                    contentDescription = stringResource(R.string.before),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
        }
        Box(
            Modifier
                .offset { IntOffset(splitPx.roundToInt() - 1, 0) }
                .width(2.dp)
                .fillMaxHeight()
                .background(ElectricLime),
        )
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        (splitPx - WorkDimens.DividerKnob.toPx() / 2f).roundToInt(),
                        ((constraints.maxHeight - WorkDimens.DividerKnob.toPx()) / 2f).roundToInt(),
                    )
                }
                .size(WorkDimens.DividerKnob)
                .clip(CircleShape)
                .background(ElectricLime),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_chevrons_left_right),
                contentDescription = stringResource(R.string.compare),
                tint = DeepBrand,
                modifier = Modifier.size(22.dp),
            )
        }
        Text(
            stringResource(R.string.before).uppercase(),
            color = Color.White,
            style = KickerStyle,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
                .clip(RoundedCornerShape(50))
                .background(DeepBrand)
                .padding(horizontal = 10.dp, vertical = 6.dp),
        )
        Text(
            stringResource(R.string.after).uppercase(),
            color = DeepBrand,
            style = KickerStyle,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .clip(RoundedCornerShape(50))
                .background(ElectricLime)
                .padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
}
