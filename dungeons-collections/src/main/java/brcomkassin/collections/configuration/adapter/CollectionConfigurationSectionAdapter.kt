package brcomkassin.collections.configuration.adapter

import brcomkassin.collections.common.CollectionType
import brcomkassin.collections.configuration.model.*
import dev.lone.itemsadder.api.CustomStack
import org.bukkit.Material
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.inventory.ItemStack

object CollectionConfigurationSectionAdapter {

    fun adapt(id: String, type: CollectionType, section: ConfigurationSection): CollectionConfiguration {
        val settings = parseSettings(section.getConfigurationSection("settings")
            ?: throw IllegalArgumentException("Section 'settings' not found for collection '$id'"))

        @Suppress("UNCHECKED_CAST")
        val stagesList = section.getList("stages") as? List<Map<*, *>> ?: emptyList()
        val stages = parseStages(stagesList)

        return CollectionConfiguration(
            id = id,
            type = type,
            settings = settings,
            stages = stages
        )
    }

    private fun parseSettings(settingsSection: ConfigurationSection): CollectionSettingsConfiguration {
        val displayName = settingsSection.getString("display-name", "Unnamed")!!
        val iconText = settingsSection.getString("icon-material", "STONE")!!

        val iconStack: ItemStack = run {
            CustomStack.getInstance(iconText)?.itemStack?.let { return@run it }
            Material.getMaterial(iconText.uppercase())?.let { return@run ItemStack(it) }
            ItemStack(Material.STONE)
        }

        val blockType = settingsSection.getString("block-type")
        val entityType = settingsSection.getString("entity-type")
        val itemType = settingsSection.getString("item-type")

        return CollectionSettingsConfiguration(
            displayName = displayName,
            icon = iconStack,
            blockType = blockType,
            entityType = entityType,
            itemType = itemType
        )
    }

    private fun parseStages(stagesList: List<Map<*, *>>): List<CollectionStageConfiguration> {
        return stagesList.mapIndexedNotNull { index, stageMap ->
            val stage = index + 1
            val experienceRequired = (stageMap["experience-required"] as? Number)?.toDouble() ?: return@mapIndexedNotNull null

            @Suppress("UNCHECKED_CAST")
            val rewardsMap = stageMap["rewards"] as? List<Map<*, *>> ?: emptyList()

            CollectionStageConfiguration(
                stage = stage,
                experienceRequired = experienceRequired,
                rewards = parseRewards(rewardsMap)
            )
        }
    }

    private fun parseRewards(rewardsList: List<Map<*, *>>): List<CollectionStageRecompenseConfiguration> {
        return rewardsList.map { rewardMap ->
            CollectionStageRecompenseConfiguration(
                name = rewardMap["name"] as? String ?: "Unnamed Reward",
                execute = rewardMap["execute"] as? String ?: ""
            )
        }
    }
}