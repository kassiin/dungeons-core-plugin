package brcomkassin.collections.dao.cache

import brcomkassin.collections.dao.model.CollectionProgressionModel

interface ICollectionProgressionCache {
    fun put(collectionProgressionModel: CollectionProgressionModel?)
    fun putAll(collectionProgressionModels: List<CollectionProgressionModel>) = collectionProgressionModels.forEach { put(it) }
    fun find(playerId: String): List<CollectionProgressionModel>?
    fun remove(playerId: String)
}
