
package org.example.project

import kotlin.math.max
import kotlin.math.min

data class JuliaViewport(
    val centerX: Double = 0.0,
    val centerY: Double = 0.0,
    val zoom: Double = 1.0
)

object JuliaSet {

    const val MAX_ITERATIONS = 300

    const val C_REAL = -0.7
    const val C_IMAGINARY = 0.27015

    fun pixelToComplex(
        px: Double,
        py: Double,
        width: Int,
        height: Int,
        viewport: JuliaViewport
    ): Pair<Double, Double> {

        val scale = 4.0 / (min(width, height) * viewport.zoom)

        val x = viewport.centerX + (px - width / 2.0) * scale
        val y = viewport.centerY + (height / 2.0 - py) * scale

        return Pair(x, y)
    }

    fun iterations(
        x0: Double,
        y0: Double
    ): Double {

        var x = x0
        var y = y0
        var iteration = 0

        while (x * x + y * y <= 4.0 &&
            iteration < MAX_ITERATIONS
        ) {

            val newX = x * x - y * y + C_REAL
            val newY = 2.0 * x * y + C_IMAGINARY

            x = newX
            y = newY

            iteration++
        }

        if (iteration == MAX_ITERATIONS) {
            return MAX_ITERATIONS.toDouble()
        }

        val magnitude = x * x + y * y

        return iteration + 1.0 -
                kotlin.math.ln(
                    kotlin.math.ln(kotlin.math.sqrt(magnitude))
                ) / kotlin.math.ln(2.0)
    }

    fun zoomAt(
        viewport: JuliaViewport,
        px: Double,
        py: Double,
        width: Int,
        height: Int,
        factor: Double
    ): JuliaViewport {

        val (oldX, oldY) = pixelToComplex(
            px, py, width, height, viewport
        )

        val newZoom = (viewport.zoom * factor)
            .coerceIn(0.5, 1000000.0)

        val scale = 4.0 / (min(width, height) * newZoom)

        val newCenterX = oldX - (px - width / 2.0) * scale
        val newCenterY = oldY - (height / 2.0 - py) * scale

        return JuliaViewport(
            newCenterX,
            newCenterY,
            newZoom
        )
    }

    fun zoomToSelection(
        viewport: JuliaViewport,
        left: Double,
        top: Double,
        right: Double,
        bottom: Double,
        width: Int,
        height: Int
    ): JuliaViewport {

        val l = min(left, right).coerceIn(0.0, width.toDouble())
        val r = max(left, right).coerceIn(0.0, width.toDouble())
        val t = min(top, bottom).coerceIn(0.0, height.toDouble())
        val b = max(top, bottom).coerceIn(0.0, height.toDouble())

        val selectionWidth = r - l
        val selectionHeight = b - t

        if (selectionWidth < 4.0 || selectionHeight < 4.0) {
            return viewport
        }

        val centerX = (l + r) / 2.0
        val centerY = (t + b) / 2.0

        val (newCenterX, newCenterY) = pixelToComplex(
            centerX,
            centerY,
            width,
            height,
            viewport
        )

        val factor = min(
            width / selectionWidth,
            height / selectionHeight
        )

        return JuliaViewport(
            newCenterX,
            newCenterY,
            (viewport.zoom * factor).coerceIn(0.5, 1000000.0)
        )
    }
}
