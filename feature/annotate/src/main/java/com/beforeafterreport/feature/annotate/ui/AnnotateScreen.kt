package com.beforeafterreport.feature.annotate.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import com.beforeafterreport.core.designsystem.R
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.beforeafterreport.core.designsystem.component.ErrorState
import com.beforeafterreport.feature.annotate.model.AnnotationShape
import com.beforeafterreport.feature.annotate.model.AnnotationType
import com.beforeafterreport.feature.annotate.model.NormPoint

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnnotateScreen(
    state: AnnotateUiState,
    onBack: () -> Unit,
    onTool: (AnnotationType) -> Unit,
    onComparison: (Float) -> Unit,
    onPendingText: (String) -> Unit,
    onAddShape: (AnnotationShape) -> Unit,
    onUndo: () -> Unit,
    onClear: () -> Unit,
    onSave: () -> Unit,
    onRedo: () -> Unit = {},
    onDiscard: () -> Unit = onBack,
) {
    Scaffold(
        contentWindowInsets = com.beforeafterreport.core.designsystem.component.standaloneContentInsets(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.annotate_side, state.side.lowercase())) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        if (state.missingPhoto) {
            ErrorState(
                title = "No photo to annotate",
                message = "Capture or import a photo first.",
                modifier = Modifier.padding(padding),
                actionLabel = "Back",
                onAction = onBack,
            )
            return@Scaffold
        }
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(12.dp),
        ) {
            AnnotationCanvas(
                photoPath = state.photoPath,
                shapes = state.shapes,
                tool = state.tool,
                pendingText = state.pendingText,
                onAddShape = onAddShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(vertical = 8.dp)) {
                AnnotationType.entries.forEach { type ->
                    FilterChip(selected = state.tool == type, onClick = { onTool(type) }, label = { Text(type.name.lowercase()) })
                }
            }
            if (state.tool == AnnotationType.TEXT) {
                OutlinedTextField(
                    value = state.pendingText,
                    onValueChange = onPendingText,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.callout_text)) },
                )
            }
            Text(stringResource(R.string.before_after_comparison))
            Slider(value = state.comparison, onValueChange = onComparison)
            ComparisonPreview(state.beforePath, state.afterPath, state.comparison)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onUndo, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.undo)) }
                OutlinedButton(onClick = onRedo, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.redo)) }
                OutlinedButton(onClick = onDiscard, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.discard)) }
                Button(onClick = onSave, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.save)) }
            }
        }
    }
}

@Composable
private fun AnnotationCanvas(
    photoPath: String?,
    shapes: List<AnnotationShape>,
    tool: AnnotationType,
    pendingText: String,
    onAddShape: (AnnotationShape) -> Unit,
    modifier: Modifier = Modifier,
) {
    var size by remember { mutableStateOf(IntSize.Zero) }
    var start by remember { mutableStateOf<Offset?>(null) }
    var current by remember { mutableStateOf<Offset?>(null) }
    var highlight by remember { mutableStateOf(listOf<Offset>()) }

    Box(modifier.onSizeChanged { size = it }) {
        AsyncImage(
            model = photoPath,
            contentDescription = "Photo",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(tool, pendingText, size) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            start = offset
                            current = offset
                            highlight = listOf(offset)
                        },
                        onDrag = { change, _ ->
                            current = change.position
                            if (tool == AnnotationType.HIGHLIGHT) {
                                highlight = highlight + change.position
                            }
                        },
                        onDragEnd = {
                            val s = start
                            val e = current
                            if (s != null && e != null && size.width > 0 && size.height > 0) {
                                fun norm(o: Offset) = NormPoint(o.x / size.width, o.y / size.height)
                                val shape = when (tool) {
                                    AnnotationType.HIGHLIGHT -> AnnotationShape(tool, highlight.map(::norm))
                                    AnnotationType.TEXT -> AnnotationShape(
                                        type = tool,
                                        points = listOf(norm(s)),
                                        text = pendingText.ifBlank { "Note" },
                                    )
                                    else -> AnnotationShape(tool, listOf(norm(s), norm(e)))
                                }
                                onAddShape(shape)
                            }
                            start = null
                            current = null
                            highlight = emptyList()
                        },
                    )
                },
        ) {
            fun toOffset(p: NormPoint) = Offset(p.x * size.width, p.y * size.height)
            shapes.forEach { shape ->
                val color = Color(shape.colorArgb)
                when (shape.type) {
                    AnnotationType.ARROW -> {
                        if (shape.points.size >= 2) {
                            drawLine(color, toOffset(shape.points[0]), toOffset(shape.points[1]), strokeWidth = shape.strokeWidth, cap = StrokeCap.Round)
                        }
                    }
                    AnnotationType.CIRCLE -> {
                        if (shape.points.size >= 2) {
                            val a = toOffset(shape.points[0])
                            val b = toOffset(shape.points[1])
                            drawOval(
                                color = color,
                                topLeft = Offset(minOf(a.x, b.x), minOf(a.y, b.y)),
                                size = Size(kotlin.math.abs(b.x - a.x), kotlin.math.abs(b.y - a.y)),
                                style = Stroke(width = shape.strokeWidth),
                            )
                        }
                    }
                    AnnotationType.HIGHLIGHT -> {
                        val path = Path()
                        shape.points.forEachIndexed { index, point ->
                            val o = toOffset(point)
                            if (index == 0) path.moveTo(o.x, o.y) else path.lineTo(o.x, o.y)
                        }
                        drawPath(path, color.copy(alpha = 0.55f), style = Stroke(width = 14f, cap = StrokeCap.Round))
                    }
                    AnnotationType.TEXT -> {
                        if (shape.points.isNotEmpty()) {
                            drawCircle(color, radius = 6f, center = toOffset(shape.points[0]))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ComparisonPreview(before: String?, after: String?, split: Float) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(96.dp),
    ) {
        AsyncImage(model = after ?: before, contentDescription = "After", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Box(Modifier.fillMaxWidth(split).height(96.dp)) {
            AsyncImage(model = before, contentDescription = "Before", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignatureScreen(
    state: SignatureUiState,
    onBack: () -> Unit,
    onStart: (NormPoint) -> Unit,
    onMove: (NormPoint) -> Unit,
    onClear: () -> Unit,
    onSave: () -> Unit,
) {
    var size by remember { mutableStateOf(IntSize.Zero) }
    Scaffold(
        contentWindowInsets = com.beforeafterreport.core.designsystem.component.standaloneContentInsets(),
        topBar = {
            TopAppBar(
                title = { Text(if (state.role == "TECH") "Technician signature" else "Client signature") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .onSizeChanged { size = it }
                    .pointerInput(size) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                if (size.width > 0 && size.height > 0) {
                                    onStart(NormPoint(offset.x / size.width, offset.y / size.height))
                                }
                            },
                            onDrag = { change, _ ->
                                if (size.width > 0 && size.height > 0) {
                                    onMove(NormPoint(change.position.x / size.width, change.position.y / size.height))
                                }
                            },
                        )
                    },
            ) {
                drawRect(Color.White)
                state.strokes.forEach { stroke ->
                    for (i in 1 until stroke.size) {
                        val a = stroke[i - 1]
                        val b = stroke[i]
                        drawLine(
                            Color.Black,
                            Offset(a.x * size.width, a.y * size.height),
                            Offset(b.x * size.width, b.y * size.height),
                            strokeWidth = 6f,
                            cap = StrokeCap.Round,
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                OutlinedButton(onClick = onClear, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.clear)) }
                Button(onClick = onSave, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.save_signature)) }
            }
        }
    }
}
