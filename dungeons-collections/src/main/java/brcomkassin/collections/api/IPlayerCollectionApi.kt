package brcomkassin.collections.api

import org.bukkit.entity.Player

interface IPlayerCollectionApi {

    fun get(player: Player): PlayerCollection

    fun flush(playerCollection: PlayerCollection)

}
