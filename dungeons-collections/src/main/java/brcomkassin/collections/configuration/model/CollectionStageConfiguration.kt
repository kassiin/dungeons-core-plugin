package brcomkassin.collections.configuration.model

data class CollectionStageConfiguration(
    val stage: Int,
    val experienceRequired: Double,
    val rewards: CollectionStageRecompensesConfiguration
)
