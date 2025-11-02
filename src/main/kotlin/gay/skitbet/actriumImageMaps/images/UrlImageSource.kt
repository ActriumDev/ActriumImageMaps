package gay.skitbet.actriumImageMaps.images

import java.awt.image.BufferedImage
import java.net.URL
import javax.imageio.ImageIO

class UrlImageSource(private val url: String?) : ImageSource {
    override fun fetchImage(): BufferedImage? {
        return try {
            ImageIO.read(URL(url))
        } catch (e: Exception) {
            null
        }
    }
}