package gay.skitbet.actriumImageMaps.maps

import org.bukkit.Bukkit
import org.bukkit.map.MapView
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

data class PersistentImageMap(
    val id: Int,
    val url: String,
    val world: String,
    val parentId: Int? = null,
    val tileX: Int = 0,
    val tileY: Int = 0,
) {
    fun saveImage(image: BufferedImage, folder: File) {
        val file = File(folder, "${id}.png")
        ImageIO.write(image, "png", file)
    }

    fun loadImage(folder: File): BufferedImage? {
        val file = File(folder, "$id.png")
        return if (file.exists()) ImageIO.read(file) else null
    }

    fun getView(): MapView? = Bukkit.getMap(id)
}
