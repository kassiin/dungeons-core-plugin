package brcomkassin.collections.configuration

import brcomkassin.collections.common.CollectionType
import brcomkassin.collections.configuration.adapter.CollectionConfigurationSectionAdapter
import brcomkassin.collections.configuration.model.CollectionConfiguration
import brcomkassin.collections.configuration.model.CollectionStageConfiguration
import org.bukkit.plugin.Plugin

class CollectionConfigurationManager(private val plugin: Plugin) : ICollectionConfigurationManager {

    private val collections: Map<String, CollectionConfiguration> by lazy {
        val collectionsSection = plugin.config.getConfigurationSection("collections")
            ?: return@lazy emptyMap<String, CollectionConfiguration>().also {
                plugin.logger.warning("Configuration section 'collections' not found in config.yml")
            }

        val list = mutableMapOf<String, CollectionConfiguration>()

        for (categoryKey in collectionsSection.getKeys(false)) {
            val categoryType = try {
                CollectionType.of(categoryKey)
            } catch (_: IllegalArgumentException) {
                plugin.logger.warning("Invalid category '$categoryKey' in config.yml. Skipping.")
                continue
            }

            val categorySection = collectionsSection.getConfigurationSection(categoryKey) ?: continue
            for (collectionId in categorySection.getKeys(false)) {
                val specificCollectionSection = categorySection.getConfigurationSection(collectionId) ?: continue
                try {
                    val config = CollectionConfigurationSectionAdapter.adapt(collectionId, categoryType, specificCollectionSection)
                    list[config.id.lowercase()] = config
                } catch (e: Exception) {
                    plugin.logger.severe("Failed to load collection '$collectionId' in category '$categoryKey': ${e.message}")
                }
            }
        }
        plugin.logger.info("Loaded ${list.size} collections.")
        list
    }

    override fun get(id: String): CollectionConfiguration? = collections[id.lowercase()]

    override fun getAll(): Set<CollectionConfiguration> = collections.values.toSet()

    override fun getStage(id: String, stage: Int): CollectionStageConfiguration? {
        return get(id)?.stages?.firstOrNull { it.stage == stage }
    }
}