package brcomkassin.collections.configuration

import brcomkassin.collections.common.CollectionType
import brcomkassin.collections.configuration.adapter.CollectionConfigurationSectionAdapter
import brcomkassin.collections.configuration.model.CollectionConfiguration
import brcomkassin.collections.configuration.model.CollectionStageConfiguration
import org.bukkit.plugin.Plugin

class CollectionConfigurationManager(val plugin: Plugin) : ICollectionConfigurationManager {

    val collections: Map<String, CollectionConfiguration> by lazy {
        val collectionsSection = plugin.config.getConfigurationSection("collections")

        if (collectionsSection == null) {
            plugin.logger.warning("Configuration section 'collections' not found in config.yml")
            return@lazy emptyMap()
        }

        val loadedCollections = mutableMapOf<String, CollectionConfiguration>()

        for (categoryKey in collectionsSection.getKeys(false)) {
            val categoryType = try {
                CollectionType.of(categoryKey)
            } catch (e: IllegalArgumentException) {
                plugin.logger.warning("Invalid category '$categoryKey' in config.yml. Skipping.")
                continue
            }

            val categorySection = collectionsSection.getConfigurationSection(categoryKey) ?: continue
            for (collectionId in categorySection.getKeys(false)) {
                val specificCollectionSection = categorySection.getConfigurationSection(collectionId) ?: continue
                val config = CollectionConfigurationSectionAdapter.adapt(collectionId, categoryType, specificCollectionSection)
                loadedCollections[config.id] = config
            }
        }

        plugin.logger.info("Loaded ${loadedCollections.size} collections.")
        loadedCollections
    }

    override fun get(type: String): CollectionConfiguration? {
        return collections[type]
    }

    override fun getAll(): List<CollectionConfiguration> {
        return collections.values.toList()
    }

    override fun getStage(
        type: String,
        stage: Int
    ): CollectionStageConfiguration? {
        val collection = get(type)
        return collection?.stages?.firstOrNull { it.stage == stage }
    }
}
