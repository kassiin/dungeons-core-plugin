package brcomkassin.collections.api

import brcomkassin.collections.common.CollectionType
import brcomkassin.collections.dao.model.CollectionProgression
import org.bukkit.entity.Player

interface IPlayerCollectionsService {

    suspend fun addExperience(player: Player, collectionKey: String, amount: Double): CollectionProgression

    suspend fun removeExperience(player: Player, collectionKey: String, amount: Double): CollectionProgression

    suspend fun getExperience(player: Player, collectionKey: String): Double

    suspend fun getStage(player: Player, collectionKey: String): Int

    suspend fun getProgression(player: Player, collectionKey: String): CollectionProgression?

    suspend fun getAllProgressions(player: Player): List<CollectionProgression>

    suspend fun getProgressionsByCategory(player: Player, category: CollectionType): List<CollectionProgression>

}
