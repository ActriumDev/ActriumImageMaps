package gay.skitbet.actriumImageMaps.images

import java.awt.image.BufferedImage

interface ImageSource {
    fun fetchImage(): BufferedImage?
}