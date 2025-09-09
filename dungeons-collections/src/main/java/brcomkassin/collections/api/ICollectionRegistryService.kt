package brcomkassin.collections.api

import brcomkassin.collections.common.CollectionType
import brcomkassin.collections.configuration.model.CollectionConfiguration

interface ICollectionRegistryService {

    fun doesCollectionExist(collectionKey: String): Boolean

    fun getCollection(collectionKey: String): CollectionConfiguration?

    fun getCollectionsByCategory(category: CollectionType): List<CollectionConfiguration>

    fun getAllCollections(): List<CollectionConfiguration>
}