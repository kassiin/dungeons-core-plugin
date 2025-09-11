package brcomkassin.collections.api

import brcomkassin.collections.configuration.model.CollectionConfiguration

data class CollectionProgression(
    val collectionConfiguration: CollectionConfiguration,
    val stage: Int,
    val experience: Double
)
