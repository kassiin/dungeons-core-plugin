package brcomkassin.collections.api


import brcomkassin.collections.common.CollectionType
import brcomkassin.collections.configuration.CollectionConfigurationManager
import brcomkassin.collections.configuration.model.CollectionConfiguration

class CollectionRegistryService(
    private val configManager: CollectionConfigurationManager
) : ICollectionRegistryService {

    override fun doesCollectionExist(collectionKey: String): Boolean {
        return configManager.get(collectionKey) != null
    }

    override fun getCollection(collectionKey: String): CollectionConfiguration? {
        return configManager.get(collectionKey)
    }

    override fun getCollectionsByCategory(category: CollectionType): List<CollectionConfiguration> {
        return configManager.getAll().filter { it.type == category }
    }

    override fun getAllCollections(): List<CollectionConfiguration> {
        return configManager.getAll()
    }
}