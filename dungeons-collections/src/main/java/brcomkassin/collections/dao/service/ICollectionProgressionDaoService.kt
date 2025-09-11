package brcomkassin.collections.dao.service

import brcomkassin.collections.dao.model.CollectionProgressionModel

interface ICollectionProgressionDaoService {
    suspend fun merge(collectionProgressionModel: CollectionProgressionModel)
    suspend fun mergeAll(collectionProgressionModels: List<CollectionProgressionModel>)
    suspend fun find(playerId: String): List<CollectionProgressionModel>
    suspend fun invalidate(playerId: String)
    suspend fun deleteByPlayerId(playerId: String)
    suspend fun deleteByCollectionReference(collectionReference: String)
}
