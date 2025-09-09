package brcomkassin.collections.dao.repositories

import brcomkassin.collections.dao.model.CollectionProgression
import brcomkassin.collections.dao.model.CollectionProgressions
import java.util.UUID

interface ICollectionProgressionRepository {
    fun setup()
    suspend fun save(collectionProgression: CollectionProgression)
    suspend fun saveAll(collectionProgressions: CollectionProgressions) = collectionProgressions.forEach { save(it) }
    suspend fun find(playerUuid: UUID): CollectionProgressions?
    suspend fun delete(playerUuid: UUID)
}
