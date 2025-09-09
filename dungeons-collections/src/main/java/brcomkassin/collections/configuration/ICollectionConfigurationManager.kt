package brcomkassin.collections.configuration

import brcomkassin.collections.configuration.model.CollectionConfiguration
import brcomkassin.collections.configuration.model.CollectionStageConfiguration
import brcomkassin.collections.dao.enums.CollectionType

interface ICollectionConfigurationManager {

    fun get(type: CollectionType): CollectionConfiguration?

    fun getAll(): List<CollectionConfiguration>

    fun getStage(type: CollectionType, stageLevel: Int): CollectionStageConfiguration?

}
