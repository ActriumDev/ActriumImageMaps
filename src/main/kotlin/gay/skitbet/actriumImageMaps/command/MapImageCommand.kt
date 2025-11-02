package gay.skitbet.actriumImageMaps.command

import com.sun.imageio.plugins.bmp.BMPMetadata
import gay.skitbet.actriumImageMaps.ActriumImageMaps
import gay.skitbet.actriumImageMaps.images.ImageCache
import gay.skitbet.actriumImageMaps.images.UrlImageSource
import gay.skitbet.actriumImageMaps.maps.ImageMapManager
import gay.skitbet.actriumImageMaps.maps.PersistentImageMap
import gay.skitbet.actriumImageMaps.renderer.ImageMapRenderer
import gay.skitbet.actriumImageMaps.utils.ImageUtils
import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.Material
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.MapMeta
import org.bukkit.map.MapView
import org.bukkit.persistence.PersistentDataType
import java.util.concurrent.CompletableFuture
import kotlin.math.ceil

class MapImageCommand(
    private val plugin: ActriumImageMaps,
    private val mapManager: ImageMapManager
) : CommandExecutor {
    override fun onCommand(
        sender: CommandSender,
        command: Command,
        label: String,
        args: Array<String>
    ): Boolean {
        if (sender !is Player) {
            sender.sendMessage("Only players cn use this command!")
            return true;
        }

        val player: Player = sender;

        if (args.isEmpty()) {
            sender.sendMessage("Usage: /mapimage <url>")
            return true;
        }

        val url = args[0]

        var multiMode = false
        var modePart: String? = null
        val multiIndex = args.indexOfFirst { it.startsWith("--multi", ignoreCase = true) }

        if (multiIndex != -1) {
            multiMode = true
            val arg = args[multiIndex]
            modePart = if (arg.contains("=")) {
                // --multi=auto or --multi=5x5
                arg.substringAfter("=")
            } else if (args.size > multiIndex + 1) {
                // --multi auto or --multi 5x5
                args[multiIndex + 1]
            } else null
        }

        sender.sendMessage("Fetching image...")

        plugin.server.scheduler.runTaskAsynchronously(plugin, Runnable {
            try {
                val image = UrlImageSource(url).fetchImage()
                    ?: throw Exception("Could not fetch iamge from URL.")

                plugin.server.scheduler.runTask(plugin, Runnable {
                    if (!multiMode) {
                        val resized = ImageUtils.resizeToMap(image)
                        val view = mapManager.createImageMap(resized, url, sender.world)

                        val item = ItemStack(Material.FILLED_MAP)
                        val meta = item.itemMeta as MapMeta
                        meta.mapView = view
                        meta.lore = listOf("${ChatColor.GREEN}Created By: ${player.name}")
                        item.itemMeta = meta

                        sender.inventory.addItem(item)
                        sender.sendMessage("${ChatColor.GREEN}Single map created!")
                        return@Runnable
                    }
                    // ---------- Muti Map ------------
                    var width = 0
                    var height = 0
                    var auto = false
                    if (modePart.equals("auto", true)) {
                        auto = true
                        width = ceil(image.width / 128.0).toInt()
                        height = ceil(image.height / 128.0).toInt()
                    } else if (!modePart.isNullOrBlank()) {
                        var split = modePart.lowercase().split("x", "x").filter {it.isNotBlank()}
                        if (split.size == 2) {
                            width = split[0].toIntOrNull() ?: 1
                            height = split[1].toIntOrNull() ?: 1
                        } else {
                            sender.sendMessage("${ChatColor.RED}Invalid multi format. use --multi auto or --multi WxH")
                            return@Runnable
                        }
                    } else {
                        sender.sendMessage("${ChatColor.RED}Usage: /mapimage <url> --multi auto|WxH")
                        return@Runnable
                    }

                    val item = ItemStack(Material.FILLED_MAP)
                    val meta = item.itemMeta as MapMeta
                    meta.setDisplayName("${ChatColor.GOLD}Multi-Frame Image Map Placer")

                    val loreLines = mutableListOf<String>()
                    loreLines += "${ChatColor.YELLOW}Place this in the bottom-left of item frame grid!"
                    loreLines += if (auto) {
                        "${ChatColor.GRAY}Auto Size: ${ChatColor.WHITE}${width}x${height} frames"
                    } else {
                        "${ChatColor.GRAY}Manual Size: ${ChatColor.WHITE}${width}x${height} frames"
                    }

                    loreLines += "${ChatColor.GREEN}Created By: ${player.name}"
                    meta.lore = loreLines

                    val data = meta.persistentDataContainer
                    data.set(plugin.IMAGE_KEY, PersistentDataType.STRING, url)
                    data.set(plugin.MULTI_KEY, PersistentDataType.BYTE, 1)
                    data.set(plugin.AUTO_KEY, PersistentDataType.BYTE, if (auto) 1 else 0)
                    data.set(plugin.WIDTH_KEY, PersistentDataType.INTEGER, width)
                    data.set(plugin.HEIGHT_KEY, PersistentDataType.INTEGER, height)

                    item.itemMeta = meta
                    sender.inventory.addItem(item)
                    sender.sendMessage("${ChatColor.GREEN}Multi-frame map placer created!" +
                            "Place it in the bottom-right of  ${width}x${height} grid.")
                })
            } catch (ex: Exception) {
                sender.sendMessage("${ChatColor.RED}Failed to fetch image: ${ex.message}")
            }
        })

        return true
    }
}