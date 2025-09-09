package brcomkassin.collections.configuration.adapter

import brcomkassin.collections.common.CollectionType
import brcomkassin.collections.configuration.model.*
import org.bukkit.configuration.ConfigurationSection

object CollectionConfigurationSectionAdapter {

    fun adapt(id: String, type: CollectionType, section: ConfigurationSection): CollectionConfiguration {
        val settings = parseSettings(section.getConfigurationSection("general")
            ?: throw IllegalArgumentException("Section 'general' not found for collection '$id'"))

        val stages = section.getConfigurationSection("stages")?.let { parseStages(it) } ?: emptyList()

        return CollectionConfiguration(
            id = id,
            type = type,
            settings = settings,
            stages = stages
        )
    }

    private fun parseSettings(settingsSection: ConfigurationSection): CollectionSettingsConfiguration {
        return CollectionSettingsConfiguration(
            displayName = settingsSection.getString("display-name", "Unnamed")!!,
            iconModelId = settingsSection.getString("icon-model-id", "")!!,
            iconMaterial = settingsSection.getString("icon-material", "STONE")!!
        )
    }

    private fun parseStages(stagesSection: ConfigurationSection): List<CollectionStageConfiguration> {
        return stagesSection.getKeys(false).mapNotNull { stageKey ->
            val stageSection = stagesSection.getConfigurationSection(stageKey) ?: return@mapNotNull null

            val level = romanToInt(stageKey)
            if (level == 0) return@mapNotNull null

            CollectionStageConfiguration(
                stage = level,
                experienceRequired = stageSection.getDouble("experience-required"),
                rewards = parseRewards(stageSection.getMapList("rewards"))
            )
        }.sortedBy { it.stage }
    }

    private fun parseRewards(rewardsList: List<Map<*, *>>): CollectionStageRecompensesConfiguration {
        return rewardsList.map { rewardMap ->
            CollectionStageRecompenseConfiguration(
                name = rewardMap["name"] as? String ?: "",
                execute = rewardMap["execute"] as? String ?: ""
            )
        }
    }

    private fun romanToInt(roman: String): Int = when (roman.uppercase()) {
        "I" -> 1; "II" -> 2; "III" -> 3; "IV" -> 4; "V" -> 5
        "VI" -> 6; "VII" -> 7; "VIII" -> 8; "IX" -> 9; "X" -> 10
        else -> roman.toIntOrNull() ?: 0
    }
}