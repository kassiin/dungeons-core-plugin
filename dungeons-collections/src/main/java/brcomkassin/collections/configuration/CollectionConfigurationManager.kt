package brcomkassin.collections.configuration

import brcomkassin.collections.CollectionsPlugin
import brcomkassin.collections.configuration.adapter.CollectionConfigurationSectionAdapter
import brcomkassin.collections.configuration.model.CollectionConfiguration
import brcomkassin.collections.configuration.model.CollectionStageConfiguration
import brcomkassin.collections.dao.enums.CollectionType

class CollectionConfigurationManager : ICollectionConfigurationManager {

    val collections: Map<String, CollectionConfiguration> by lazy {
        val plugin = CollectionsPlugin.getInstance()
        val collectionsSection = plugin.config.getConfigurationSection("collections")

        if (collectionsSection == null) {
            plugin.logger.warning("Configuration section 'collections' not found in config.yml")
            return@lazy emptyMap()
        }

        collectionsSection.getKeys(false).associateWith { collectionId ->
            val specificCollectionSection = collectionsSection.getConfigurationSection(collectionId)
                ?: throw IllegalStateException("Configuration section for '$collectionId' is null, but the key exists.")
            CollectionConfigurationSectionAdapter.adapt(specificCollectionSection)
        }
    }

    override fun get(type: CollectionType): CollectionConfiguration? {
        return collections[type.name.lowercase()]
    }

    override fun getAll(): List<CollectionConfiguration> {
        return collections.values.toList()
    }

    override fun getStage(
        type: CollectionType,
        stageLevel: Int
    ): CollectionStageConfiguration? {
        val collection = get(type)
        return collection?.stages?.firstOrNull { it.tier == stageLevel }
    }
}