package brcomkassin.collections.configuration.model

import brcomkassin.collections.common.CollectionType

data class CollectionConfiguration(
    val id: String,
    val type: CollectionType,
    val settings: CollectionSettingsConfiguration,
    val stages: List<CollectionStageConfiguration>
)
