package brcomkassin.collections.configuration.model

import brcomkassin.collections.dao.enums.CollectionType

data class CollectionConfiguration(val name: String, val iconModelId: Int, val stages: List<CollectionStageConfiguration>)
