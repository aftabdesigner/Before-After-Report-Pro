package com.beforeafterreport.core.designsystem.brand

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.beforeafterreport.core.designsystem.theme.DeepBrand
import com.beforeafterreport.core.designsystem.theme.ElectricLime

data class BrandMotionProgress(
    val fold: Float = 1f,
    val rule1: Float = 1f,
    val rule2: Float = 1f,
    val tick: Float = 1f,
)

@Composable
fun BrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 33.dp,
    progress: BrandMotionProgress = BrandMotionProgress(),
    contentDescription: String = "PDF Work Report",
) {
    Canvas(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(percent = 23)),
    ) {
        val scale = this.size.minDimension / 288f
        withTransform({
            scale(scale, scale, pivot = Offset.Zero)
        }) {
            drawRect(DeepBrand, size = androidx.compose.ui.geometry.Size(288f, 288f))
            val page = Path().apply {
                moveTo(82f, 49f)
                lineTo(164f, 49f)
                lineTo(164f, 89f)
                cubicTo(164f, 98.94f, 172.06f, 107f, 182f, 107f)
                lineTo(224f, 107f)
                lineTo(224f, 221f)
                cubicTo(224f, 230.94f, 215.94f, 239f, 206f, 239f)
                lineTo(82f, 239f)
                cubicTo(72.06f, 239f, 64f, 230.94f, 64f, 221f)
                lineTo(64f, 67f)
                cubicTo(64f, 57.06f, 72.06f, 49f, 82f, 49f)
                close()
            }
            drawPath(page, Color.White)
            withTransform({
                val foldScale = progress.fold.coerceIn(0.05f, 1f)
                scale(foldScale, foldScale, pivot = Offset(173f, 99f))
            }) {
                val fold = Path().apply {
                    moveTo(173f, 49f)
                    quadraticBezierTo(177f, 49f, 180f, 52f)
                    lineTo(221f, 93f)
                    quadraticBezierTo(224f, 96f, 224f, 99f)
                    lineTo(183f, 99f)
                    quadraticBezierTo(173f, 99f, 173f, 89f)
                    close()
                }
                drawPath(fold, ElectricLime)
            }
            drawRevealedLine(87f, 87f, 149f, 87f, 14f, progress.rule1)
            drawRevealedLine(87f, 115f, 127f, 115f, 14f, progress.rule2)
            val tick = Path().apply {
                moveTo(104f, 174f)
                lineTo(133f, 205f)
                lineTo(191f, 139f)
            }
            drawRevealedPath(tick, 24f, progress.tick)
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawRevealedLine(
    x1: Float,
    y1: Float,
    x2: Float,
    y2: Float,
    width: Float,
    progress: Float,
) {
    val path = Path().apply {
        moveTo(x1, y1)
        lineTo(x2, y2)
    }
    drawRevealedPath(path, width, progress)
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawRevealedPath(
    path: Path,
    width: Float,
    progress: Float,
) {
    val measure = PathMeasure()
    measure.setPath(path, false)
    val dest = Path()
    measure.getSegment(0f, measure.length * progress.coerceIn(0f, 1f), dest, true)
    drawPath(
        dest,
        DeepBrand,
        style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
}
