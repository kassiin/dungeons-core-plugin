package brcomkassin.collections.dao.repositories

import brcomkassin.collections.dao.model.CollectionProgressionModel

interface ICollectionProgressionRepository {
    fun setup()
    suspend fun save(collectionProgressionModel: CollectionProgressionModel)
    suspend fun saveAll(collectionProgressionModels: List<CollectionProgressionModel>) = collectionProgressionModels.forEach { save(it) }
    suspend fun find(playerId: String): List<CollectionProgressionModel>
    suspend fun deleteByPlayerId(playerId: String)
    suspend fun deleteByCollectionReference(collectionReference: String)
}
