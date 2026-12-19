
package org.example.project

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.onSizeChanged
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.min

@Composable
fun JuliaCanvas() {

    var viewport by remember {
        mutableStateOf(JuliaViewport())
    }

    var image by remember {
        mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null)
    }

    var canvasSize by remember {
        mutableStateOf(IntSize.Zero)
    }

    var selection by remember {
        mutableStateOf<Rect?>(null)
    }

    var dragStart by remember {
        mutableStateOf<Offset?>(null)
    }

    LaunchedEffect(viewport, canvasSize) {

        val width = canvasSize.width
        val height = canvasSize.height

        if (width <= 0 || height <= 0) return@LaunchedEffect

        image = withContext(Dispatchers.Default) {
            FractalRenderer.render(width, height, viewport)
        }
    }

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged {
                canvasSize = it
            }
            .pointerInput(canvasSize, viewport) {

                awaitPointerEventScope {

                    while (true) {

                        val event = awaitPointerEvent()

                        if (event.type == PointerEventType.Scroll) {

                            val change = event.changes.firstOrNull()
                                ?: continue

                            val factor = if (change.scrollDelta.y < 0) {
                                1.2
                            } else {
                                1.0 / 1.2
                            }

                            viewport = JuliaSet.zoomAt(
                                viewport,
                                change.position.x.toDouble(),
                                change.position.y.toDouble(),
                                canvasSize.width,
                                canvasSize.height,
                                factor
                            )

                            change.consume()
                        }
                    }
                }
            }
            .pointerInput(canvasSize, viewport) {

                detectDragGestures(

                    onDragStart = { position ->
                        dragStart = position
                        selection = Rect(
                            position.x,
                            position.y,
                            position.x,
                            position.y
                        )
                    },

                    onDrag = { change, _ ->

                        dragStart?.let { start ->

                            val x1 = min(start.x, change.position.x)
                            val y1 = min(start.y, change.position.y)
                            val x2 = maxOf(start.x, change.position.x)
                            val y2 = maxOf(start.y, change.position.y)

                            selection = Rect(x1, y1, x2, y2)
                        }

                        change.consume()
                    },

                    onDragEnd = {

                        selection?.let { rect ->

                            viewport = JuliaSet.zoomToSelection(
                                viewport,
                                rect.left.toDouble(),
                                rect.top.toDouble(),
                                rect.right.toDouble(),
                                rect.bottom.toDouble(),
                                canvasSize.width,
                                canvasSize.height
                            )
                        }

                        selection = null
                        dragStart = null
                    },

                    onDragCancel = {
                        selection = null
                        dragStart = null
                    }
                )
            }
    ) {

        image?.let {

            drawImage(
                image = it,
                dstSize = IntSize(
                    size.width.toInt(),
                    size.height.toInt()
                )
            )
        }

        selection?.let { rect ->

            drawRect(
                color = Color.White,
                topLeft = Offset(rect.left, rect.top),
                size = Size(rect.width, rect.height),
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}
