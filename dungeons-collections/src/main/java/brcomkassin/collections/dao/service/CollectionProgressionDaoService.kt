package brcomkassin.collections.dao.service

import brcomkassin.collections.dao.cache.ICollectionProgressionCache
import brcomkassin.collections.dao.model.CollectionProgression
import brcomkassin.collections.dao.model.CollectionProgressions
import brcomkassin.collections.dao.repositories.ICollectionProgressionRepository
import java.util.UUID

class CollectionProgressionDaoService(
    private val repository: ICollectionProgressionRepository,
    private val cache: ICollectionProgressionCache) {

    init {
        repository.setup()
    }

    suspend fun merge(collectionProgression: CollectionProgression) {
        repository.save(collectionProgression)
        cache.put(collectionProgression)
    }

    suspend fun mergeAll(collectionProgressions: CollectionProgressions) {
        repository.saveAll(collectionProgressions)
        cache.putAll(collectionProgressions)
    }

    suspend fun find(playerUuid: UUID): CollectionProgressions? {
        return cache.find(playerUuid) ?: repository.find(playerUuid)?.let { progressionsFromRepo ->
            cache.putAll(progressionsFromRepo)
            progressionsFromRepo
        }
    }
    suspend fun invalidate(playerUuid: UUID) {
        cache.remove(playerUuid)
    }

    suspend fun delete(playerUuid: UUID) {
        repository.delete(playerUuid)
        cache.remove(playerUuid)
    }
}
