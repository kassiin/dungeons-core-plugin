package brcomkassin.collections.listener

import brcomkassin.collections.api.ICollectionProgressionService
import brcomkassin.collections.api.ICollectionRegistryService
import brcomkassin.collections.util.BlockValidationUtil
import brcomkassin.collections.util.ItemsAdderUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.bukkit.GameMode
import org.bukkit.block.Block
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent

class BlockBreakListener(
    private val collectionProgressionService: ICollectionProgressionService,
    private val registryService: ICollectionRegistryService,
    private val scope: CoroutineScope
) : Listener {

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onBlockBreak(event: BlockBreakEvent) {
        if (event.player.gameMode == GameMode.CREATIVE) return

        val player = event.player
        val block = event.block
        val material = block.type

        val collections = findCollectionsForBlock(block)

        collections.forEach { collection ->
            scope.launch {
                collectionProgressionService.addExperience(player, collection.id, 1.0)
            }
        }
    }

    private fun findCollectionsForBlock(block: Block): List<brcomkassin.collections.configuration.model.CollectionConfiguration> {
        val material = block.type
        val foundCollections = mutableListOf<brcomkassin.collections.configuration.model.CollectionConfiguration>()

        ItemsAdderUtil.getCustomBlockId(block)?.let { customId ->
            val collection = registryService.getCollectionByCustomId(customId)
            if (collection != null) {
                foundCollections.add(collection)
            }
        }

        ItemsAdderUtil.getCustomCropSeed(block)?.let { customId ->
            val collection = registryService.getCollectionByCustomId(customId)
            if (collection != null) {
                foundCollections.add(collection)
            }
        }

        if (foundCollections.isEmpty()) {
            if (BlockValidationUtil.isValidBlock(material, block)) {
                val collection = registryService.getCollectionByVanillaMaterial(material)
                if (collection != null) {
                    foundCollections.add(collection)
                }
            }
        }

        return foundCollections
    }
}