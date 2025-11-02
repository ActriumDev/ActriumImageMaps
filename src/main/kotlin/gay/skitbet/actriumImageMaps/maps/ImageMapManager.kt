package gay.skitbet.actriumImageMaps.maps

import gay.skitbet.actriumImageMaps.renderer.ImageMapRenderer
import gay.skitbet.actriumImageMaps.utils.ImageUtils
import org.bukkit.Bukkit
import org.bukkit.World
import org.bukkit.map.MapView
import java.awt.image.BufferedImage
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import javax.imageio.ImageIO

class ImageMapManager(private val folder: File) {
    private val maps = ConcurrentHashMap<Int, PersistentImageMap>()

    init { if (!folder.exists()) folder.mkdirs() }

    fun createImageMap(image: BufferedImage, url: String, world: World): MapView {
        val view = Bukkit.createMap(world)
        val id = view.id
        val map = PersistentImageMap(id, url, world.name)
        map.saveImage(image, folder)
        maps[id] = map

        view.renderers.clear()
        view.addRenderer(ImageMapRenderer(image))
        return view
    }

    fun createMultiImageMap(image: BufferedImage, url: String, world: World, cols: Int, rows: Int): List<MapView> {
        val tiles = ImageUtils.splitImageToGrid(image, cols, rows)
        val groupId = System.currentTimeMillis().toInt()
        val views = mutableListOf<MapView>()

        var index = 0
        for (y in 0 until rows) {
            for (x in 0 until cols) {
                val tile = tiles[index++]
                val view = Bukkit.createMap(world)
                val map = PersistentImageMap(view.id, url, world.name, groupId, x, y)
                map.saveImage(tile, folder)
                saveMetaData(map)
                maps[view.id] = map

                view.renderers.clear()
                view.addRenderer(ImageMapRenderer(tile))
                views.add(view)
            }
        }
        return views
    }

    fun saveMetaData(map: PersistentImageMap) {
        val file = File(folder, "${map.id}.json")
        file.writeText("${map.url};${map.world}")
    }

    fun restoreAll() {
        folder.listFiles { f -> f.name.endsWith(".png") }?.forEach { file ->
            val id = file.nameWithoutExtension.toIntOrNull() ?: return@forEach
            val dataFile = File(folder, "$id.json")
            if (!dataFile.exists()) return@forEach
            val (url, worldName) = dataFile.readText().split(";", limit = 2)
            val world = Bukkit.getWorld(worldName) ?: return@forEach
            val image = ImageIO.read(file)
            val map = Bukkit.getMap(id) ?: return@forEach

            map.renderers.clear()
            map.addRenderer(ImageMapRenderer(image))
            maps[id] = PersistentImageMap(id, url, worldName)
        }
    }
}
