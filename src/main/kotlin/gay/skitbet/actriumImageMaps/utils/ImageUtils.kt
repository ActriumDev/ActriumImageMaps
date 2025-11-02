package gay.skitbet.actriumImageMaps.utils

import java.awt.Image
import java.awt.image.BufferedImage

object ImageUtils {

    fun resizeToMap(image: BufferedImage, width: Int = 128, height: Int = 128): BufferedImage {
        val resized = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
        val g = resized.createGraphics()
        g.drawImage(image.getScaledInstance(width, height, Image.SCALE_SMOOTH), 0, 0, null)
        g.dispose()
        return resized
    }

    fun splitImageToGrid(image: BufferedImage, cols: Int, rows: Int): List<BufferedImage> {
        val parts = mutableListOf<BufferedImage>()

        val widths = IntArray(cols) { 128 }
        val heights = IntArray(rows) { 128 }

        widths[cols - 1] = image.width - 128 * (cols - 1)
        heights[rows - 1] = image.height - 128 * (rows - 1)

        for (y in 0 until rows) {
            for (x in 0 until cols) {
                val sub = image.getSubimage(
                    x * 128,
                    y * 128,
                    widths[x],
                    heights[y]
                )
                parts.add(sub)
            }
        }
        return parts
    }
}
