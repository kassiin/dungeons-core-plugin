package brcomkassin.collections.util

import dev.lone.itemsadder.api.CustomBlock
import dev.lone.itemsadder.api.CustomCrop
import org.bukkit.block.Block

object ItemsAdderUtil {

    fun getCustomBlockId(block: Block): String? {
        return CustomBlock.byAlreadyPlaced(block)?.namespacedID
    }

    fun getCustomCropSeed(block: Block): String? {
        val customCrop = CustomCrop.byAlreadyPlaced(block) ?: return null
        return (if (customCrop.isFullyGrown) {
            // Usar o namespacedID da seed em vez da crop
            customCrop.seed?.namespacedID
        } else {
            null
        })
    }

    fun isCustomCropFullyGrown(block: Block): Boolean {
        val customCrop = CustomCrop.byAlreadyPlaced(block) ?: return false
        return customCrop.isFullyGrown
    }
}