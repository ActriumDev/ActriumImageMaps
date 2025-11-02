package gay.skitbet.actriumImageMaps.renderer

import org.bukkit.entity.Player
import org.bukkit.map.MapCanvas
import org.bukkit.map.MapRenderer
import org.bukkit.map.MapView
import java.awt.image.BufferedImage

abstract class BaseMapRenderer(protected val image: BufferedImage) : MapRenderer() {
    private var rendered = false

    override fun render(map: MapView, canvas: MapCanvas, player: Player) {
        if (!rendered) {
            draw(canvas)
            rendered = true
        }
    }

    protected abstract fun draw(canvas: MapCanvas)
}