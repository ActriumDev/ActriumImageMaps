package gay.skitbet.actriumImageMaps.listeners

import gay.skitbet.actriumImageMaps.ActriumImageMaps
import gay.skitbet.actriumImageMaps.images.UrlImageSource
import gay.skitbet.actriumImageMaps.maps.ImageMapManager
import gay.skitbet.actriumImageMaps.utils.ImageUtils
import org.bukkit.ChatColor
import org.bukkit.GameMode
import org.bukkit.Material
import org.bukkit.block.BlockFace
import org.bukkit.entity.ItemFrame
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerInteractEntityEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.MapMeta
import org.bukkit.persistence.PersistentDataType
import kotlin.math.ceil

class PlayerListeners(
    private val plugin: ActriumImageMaps,
    private val mapManager: ImageMapManager
) : Listener {

    @EventHandler
    fun onPlayerInteractEntity(event: PlayerInteractEntityEvent) {
        val player = event.player
        val hand = player.inventory.itemInMainHand
        val frame = event.rightClicked as? ItemFrame ?: return

        val meta = hand.itemMeta as? MapMeta ?: return
        val data = meta.persistentDataContainer

        // Only handle multi-frame map placers
        if (data.get(plugin.MULTI_KEY, PersistentDataType.BYTE) != 1.toByte()) return
        event.isCancelled = true

        val url = data.get(plugin.IMAGE_KEY, PersistentDataType.STRING) ?: return
        val width = data.get(plugin.WIDTH_KEY, PersistentDataType.INTEGER) ?: 1
        val height = data.get(plugin.HEIGHT_KEY, PersistentDataType.INTEGER) ?: 1
        val auto = (data.get(plugin.AUTO_KEY, PersistentDataType.BYTE) ?: 0.toByte()) == 1.toByte()

        player.sendMessage("${ChatColor.GRAY}Fetching image for multi-frame map...")

        // Fetch image asynchronously
        plugin.server.scheduler.runTaskAsynchronously(plugin, Runnable {
            val image = UrlImageSource(url).fetchImage()
            if (image == null) {
                plugin.server.scheduler.runTask(plugin, Runnable {
                    player.sendMessage("${ChatColor.RED}Failed to fetch image!")
                })
                return@Runnable
            }

            val imageWidth = image.width
            val imageHeight = image.height

            val cols = if (auto) ceil(imageWidth / 128.0).toInt() else width
            val rows = if (auto) ceil(imageHeight / 128.0).toInt() else height

            val tileWidth = ceil(imageWidth.toDouble() / cols).toInt()
            val tileHeight = ceil(imageHeight.toDouble() / rows).toInt()

            val finalWidth = tileWidth * cols
            val finalHeight = tileHeight * rows

            val resizedImage = if (!auto) {
                ImageUtils.resizeToMap(image, finalWidth, finalHeight)
            } else {
                image
            }

            // Create all map views (must be on main thread)
            plugin.server.scheduler.runTask(plugin, Runnable {
                val views = mapManager.createMultiImageMap(resizedImage, url, player.world, cols, rows)
                placeMultiMap(player, frame, views, cols, rows)
                player.inventory.removeItem(hand)
                player.sendMessage("${ChatColor.GREEN}Multi-frame image placed! (${cols}x$rows)")
            })
        })
    }

    private fun placeMultiMap(
        player: org.bukkit.entity.Player,
        bottomRight: ItemFrame,
        views: List<org.bukkit.map.MapView>,
        cols: Int,
        rows: Int
    ) {
        val world = bottomRight.world
        val facing = bottomRight.facing

        for (y in 0 until rows) {
            for (x in 0 until cols) {
                // Bottom-right origin, tiles ordered correctly
                val tileIndex = (rows - 1 - y) * cols + x
                val view = views[tileIndex]

                val (dx, dy, dz) = when (facing) {
                    BlockFace.NORTH -> Triple(-x.toDouble(), y.toDouble(), 0.0)
                    BlockFace.SOUTH -> Triple(x.toDouble(), y.toDouble(), 0.0)
                    BlockFace.EAST  -> Triple(0.0, y.toDouble(), -x.toDouble())
                    BlockFace.WEST  -> Triple(0.0, y.toDouble(), x.toDouble())
                    else -> Triple(-x.toDouble(), y.toDouble(), 0.0)
                }


                val frameLoc = bottomRight.location.clone().add(dx, dy, dz)

                if (player.gameMode == GameMode.CREATIVE) {
                    val blockBehind = frameLoc.block.getRelative(facing.oppositeFace)
                    if (blockBehind.isEmpty) blockBehind.type = Material.STONE
                }

                val frame = world.getNearbyEntities(frameLoc, 0.5, 0.5, 0.5)
                    .filterIsInstance<ItemFrame>()
                    .firstOrNull()
                    ?: if (player.gameMode == GameMode.CREATIVE) {
                        world.spawn(frameLoc, ItemFrame::class.java).apply {
                            this.setFacingDirection(facing)
                        }
                    } else continue

                val mapItem = ItemStack(Material.FILLED_MAP)
                val mapMeta = mapItem.itemMeta as MapMeta
                mapMeta.mapView = view
                mapItem.itemMeta = mapMeta

                frame.setItem(mapItem, false)
            }
        }
    }
}
