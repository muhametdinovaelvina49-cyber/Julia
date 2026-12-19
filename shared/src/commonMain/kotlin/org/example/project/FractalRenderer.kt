
package org.example.project

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.awt.Color
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO
import kotlin.math.min

object FractalRenderer {

    suspend fun render(
        width: Int,
        height: Int,
        viewport: JuliaViewport
    ): ImageBitmap {

        val image = BufferedImage(
            width,
            height,
            BufferedImage.TYPE_INT_ARGB
        )

        val context = currentCoroutineContext()

        for (py in 0 until height) {

            if (py % 8 == 0) {
                context.ensureActive()
            }

            for (px in 0 until width) {

                val (x, y) = JuliaSet.pixelToComplex(
                    px.toDouble(),
                    py.toDouble(),
                    width,
                    height,
                    viewport
                )

                val iterations = JuliaSet.iterations(x, y)

                val color = if (
                    iterations >= JuliaSet.MAX_ITERATIONS
                ) {
                    Color.BLACK.rgb
                } else {
                    val hue = (
                            0.82f + (iterations * 0.008f) % 0.12f
                            ).toFloat()

                    Color.HSBtoRGB( hue, 0.65f, 1.0f)


                }

                image.setRGB(px, py, color)
            }
        }

        context.ensureActive()

        val output = ByteArrayOutputStream()

        ImageIO.write(image, "png", output)

        return org.jetbrains.skia.Image
            .makeFromEncoded(output.toByteArray())
            .toComposeImageBitmap()
    }
}
