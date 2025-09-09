package brcomkassin.collections.api

import brcomkassin.collections.dao.service.CollectionProgressionDaoService
import org.bukkit.entity.Player

class PlayerCollectionApi(val service: CollectionProgressionDaoService) : IPlayerCollectionApi {

    override fun get(player: Player): PlayerCollection {
    }

    override fun flush(playerCollection: PlayerCollection) {
        TODO("Not yet implemented")
    }
}