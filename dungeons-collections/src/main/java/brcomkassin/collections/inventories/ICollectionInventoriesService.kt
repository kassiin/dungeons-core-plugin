package brcomkassin.collections.inventories

import brcomkassin.collections.common.CollectionType
import brcomkassin.collections.configuration.model.CollectionConfiguration
import org.bukkit.entity.Player

interface ICollectionInventoriesService {

    fun openMainMenu(player: Player)

    fun openCollectionList(player: Player, type: CollectionType, page: Int = 0)

    fun openCollectionStages(player: Player, collection: CollectionConfiguration, page: Int = 0)
}