package gay.skitbet.actriumImageMaps.images

import java.awt.image.BufferedImage
import java.util.concurrent.ConcurrentHashMap

object ImageCache {
    private val cache = ConcurrentHashMap<String, BufferedImage>()

    fun get(url: String?): BufferedImage? = cache[url]

    fun put(url: String, image: BufferedImage) {
        cache[url] = image
    }
}