package brcomkassin.collections.dao.service

import brcomkassin.collections.dao.model.CollectionProgression
import brcomkassin.collections.dao.model.CollectionProgressions
import java.util.UUID

interface ICollectionProgressionDaoService {
    suspend fun merge(collectionProgression: CollectionProgression)
    suspend fun mergeAll(collectionProgressions: CollectionProgressions)
    suspend fun find(playerUuid: UUID): CollectionProgressions?
    suspend fun invalidate(playerUuid: UUID)
    suspend fun delete(playerUuid: UUID)
}