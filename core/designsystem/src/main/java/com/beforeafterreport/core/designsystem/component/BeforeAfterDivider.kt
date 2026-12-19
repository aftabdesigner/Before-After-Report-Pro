package com.beforeafterreport.core.designsystem.component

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.beforeafterreport.core.designsystem.theme.DeepBrand
import com.beforeafterreport.core.designsystem.theme.ElectricLime
import com.beforeafterreport.core.designsystem.theme.KickerStyle
import com.beforeafterreport.core.designsystem.theme.WorkDimens
import kotlin.math.roundToInt

@Composable
fun BeforeAfterDivider(
    beforeModel: Any?,
    afterModel: Any?,
    modifier: Modifier = Modifier,
    initialSplit: Float = 0.5f,
    beforeFallback: Color = Color(0xFF6E7F78),
    afterFallback: Color = Color(0xFF1F6B4A),
) {
    var split by remember { mutableFloatStateOf(initialSplit.coerceIn(0.08f, 0.92f)) }
    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(WorkDimens.HeroRadius))
            .clipToBounds()
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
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
                    contentDescription = "After",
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
                    contentDescription = "Before",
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
            Text("↔", color = DeepBrand, style = KickerStyle)
        }
        Text(
            "BEFORE",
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
            "AFTER",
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
