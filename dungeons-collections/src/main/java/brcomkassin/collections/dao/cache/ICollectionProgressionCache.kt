package brcomkassin.collections.dao.cache

import brcomkassin.collections.dao.model.CollectionProgression
import brcomkassin.collections.dao.model.CollectionProgressions
import java.util.UUID

interface ICollectionProgressionCache {
    suspend fun put(collectionProgression: CollectionProgression?)
    suspend fun putAll(collectionProgressions: CollectionProgressions) = collectionProgressions.forEach { put(it) }
    suspend fun find(playerUuid: UUID): CollectionProgressions?
    suspend fun remove(playerUuid: UUID)
}
