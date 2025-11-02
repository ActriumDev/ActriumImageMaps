package gay.skitbet.actriumImageMaps.renderer

import org.bukkit.map.MapCanvas
import org.bukkit.map.MapPalette
import java.awt.image.BufferedImage

class ImageMapRenderer(image: BufferedImage) : BaseMapRenderer(image) {
    override fun draw(canvas: MapCanvas) {
        canvas.drawImage(0, 0, image)
    }

}