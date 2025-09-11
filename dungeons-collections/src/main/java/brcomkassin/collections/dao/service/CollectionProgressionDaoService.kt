package brcomkassin.collections.dao.service

import brcomkassin.collections.dao.cache.ICollectionProgressionCache
import brcomkassin.collections.dao.model.CollectionProgressionModel
import brcomkassin.collections.dao.repositories.ICollectionProgressionRepository

class CollectionProgressionDaoService(
    private val repository: ICollectionProgressionRepository,
    private val cache: ICollectionProgressionCache) : ICollectionProgressionDaoService {

    init {
        repository.setup()
    }

    override suspend fun merge(collectionProgressionModel: CollectionProgressionModel) {
        repository.save(collectionProgressionModel)
        cache.put(collectionProgressionModel)
    }

    override suspend fun mergeAll(collectionProgressionModels: List<CollectionProgressionModel>) {
        repository.saveAll(collectionProgressionModels)
        cache.putAll(collectionProgressionModels)
    }

    override suspend fun find(playerId: String): List<CollectionProgressionModel> {
        return cache.find(playerId) ?: repository.find(playerId).let { progressionsFromRepo ->
            cache.putAll(progressionsFromRepo)
            progressionsFromRepo
        }
    }

    override suspend fun invalidate(playerId: String) {
        cache.remove(playerId)
    }

    override suspend fun deleteByPlayerId(playerId: String) {
        repository.deleteByPlayerId(playerId)
        cache.remove(playerId)
    }

    override suspend fun deleteByCollectionReference(collectionReference: String) {
        repository.deleteByCollectionReference(collectionReference)
    }
}
