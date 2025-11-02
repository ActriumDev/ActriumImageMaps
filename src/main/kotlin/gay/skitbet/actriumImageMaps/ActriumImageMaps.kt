package gay.skitbet.actriumImageMaps

import gay.skitbet.actriumImageMaps.command.MapImageCommand
import gay.skitbet.actriumImageMaps.listeners.PlayerListeners
import gay.skitbet.actriumImageMaps.maps.ImageMapManager
import org.bukkit.NamespacedKey
import org.bukkit.plugin.java.JavaPlugin
import java.io.File

class ActriumImageMaps : JavaPlugin() {

    val IMAGE_KEY = NamespacedKey(this, "image_url")
    val MULTI_KEY = NamespacedKey(this, "multi_image")
    val AUTO_KEY = NamespacedKey(this, "auto_image")
    val WIDTH_KEY = NamespacedKey(this, "width_image")
    val HEIGHT_KEY = NamespacedKey(this, "height_image")

    lateinit var mapManager: ImageMapManager

    override fun onEnable() {
        mapManager = ImageMapManager(File(dataFolder, "maps"))
        mapManager.restoreAll()

        server.pluginManager.registerEvents(PlayerListeners(this, mapManager), this)

        getCommand("mapimage")?.setExecutor(MapImageCommand(this, mapManager))

    }

    override fun onDisable() {
        // Plugin shutdown logic
    }
}
