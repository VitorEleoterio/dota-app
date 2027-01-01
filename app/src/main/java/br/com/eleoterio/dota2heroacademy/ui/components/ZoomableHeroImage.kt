package br.com.eleoterio.dota2heroacademy.ui.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import kotlin.math.hypot

@Composable
fun ZoomableHeroImage(
    model: Any?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    PinchZoomContainer(modifier = modifier, resetKey = model) {
        AsyncImage(
            model = model,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun PinchZoomContainer(
    modifier: Modifier = Modifier,
    resetKey: Any? = Unit,
    content: @Composable () -> Unit
) {
    var scale by remember(resetKey) { mutableFloatStateOf(1f) }
    var translation by remember(resetKey) { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .clipToBounds()
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    var previousCentroid: Offset? = null
                    var previousDistance = 0f
                    do {
                        val event = awaitPointerEvent()
                        val pointers = event.changes.filter { it.pressed }
                        if (pointers.size >= 2) {
                            val centroid = pointers.map { it.position }.reduce(Offset::plus) / pointers.size.toFloat()
                            val distance = pointers.indices.sumOf { index ->
                                val first = pointers[index].position
                                val second = pointers[(index + 1) % pointers.size].position
                                hypot((first.x - second.x).toDouble(), (first.y - second.y).toDouble())
                            }.toFloat() / pointers.size
                            if (previousDistance > 0f) {
                                val nextScale = (scale * distance / previousDistance).coerceIn(1f, 4f)
                                scale = nextScale
                                val pan = centroid - (previousCentroid ?: centroid)
                                translation = if (nextScale <= 1f) Offset.Zero else Offset(
                                    x = (translation.x + pan.x).coerceIn(-size.width * (nextScale - 1f) / 2f, size.width * (nextScale - 1f) / 2f),
                                    y = (translation.y + pan.y).coerceIn(-size.height * (nextScale - 1f) / 2f, size.height * (nextScale - 1f) / 2f)
                                )
                                pointers.forEach { it.consume() }
                            }
                            previousCentroid = centroid
                            previousDistance = distance
                        } else {
                            previousCentroid = null
                            previousDistance = 0f
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationX = translation.x
                translationY = translation.y
            }
    ) { content() }
}
