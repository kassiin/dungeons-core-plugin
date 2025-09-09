package brcomkassin.collections.configuration

import brcomkassin.collections.configuration.model.CollectionConfiguration
import brcomkassin.collections.configuration.model.CollectionStageConfiguration

interface ICollectionConfigurationManager {

    fun get(type: String): CollectionConfiguration?

    fun getAll(): List<CollectionConfiguration>

    fun getStage(type: String, stage: Int): CollectionStageConfiguration?

}
