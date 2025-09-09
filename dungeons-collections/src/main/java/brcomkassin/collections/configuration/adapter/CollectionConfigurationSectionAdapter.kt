package brcomkassin.collections.configuration.adapter

import brcomkassin.collections.configuration.model.CollectionConfiguration
import brcomkassin.collections.configuration.model.CollectionStageConfiguration
import brcomkassin.collections.configuration.model.CollectionStageRecompenseConfiguration
import org.bukkit.configuration.ConfigurationSection

object CollectionConfigurationSectionAdapter : ConfigurationSectionAdapter<CollectionConfiguration> {

    override fun adapt(x: ConfigurationSection): CollectionConfiguration {
        val generalSection = x.getConfigurationSection("general")
            ?: throw IllegalArgumentException("A seção 'general' não foi encontrada para a coleção '${x.name}'")

        val displayName = generalSection.getString("display-name") ?: "Nome Indefinido"
        val iconModelId = generalSection.getInt("icon-model-id") // Suporta icon-model-id

        val stagesSection = x.getConfigurationSection("stages")
        val stages = if (stagesSection != null) {
            parseStages(stagesSection)
        } else {
            emptyList()
        }

        return CollectionConfiguration(displayName, iconModelId, stages)
    }

    private fun parseStages(stagesSection: ConfigurationSection): List<CollectionStageConfiguration> {
        return stagesSection.getKeys(false).mapNotNull { tierKey ->
            val stageSection = stagesSection.getConfigurationSection(tierKey) ?: return@mapNotNull null
            val tier = tierKey.toIntOrNull() ?: return@mapNotNull null

            val experienceRequired = stageSection.getDouble("experience-required")
            val rewardsList = stageSection.getMapList("rewards")
            val rewards = parseRewards(rewardsList)

            CollectionStageConfiguration(tier, experienceRequired, rewards)
        }.sortedBy { it.tier }
    }

    private fun parseRewards(rewardsList: List<Map<*, *>>): List<CollectionStageRecompenseConfiguration> {
        return rewardsList.map { rewardMap ->
            val name = rewardMap["name"] as? String ?: ""
            val execute = rewardMap["execute"] as? String ?: ""
            CollectionStageRecompenseConfiguration(name, execute)
        }
    }
}

