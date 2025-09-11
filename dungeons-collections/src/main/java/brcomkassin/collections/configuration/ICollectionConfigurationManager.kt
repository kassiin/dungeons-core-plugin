package brcomkassin.collections.configuration

import brcomkassin.collections.configuration.model.CollectionConfiguration
import brcomkassin.collections.configuration.model.CollectionStageConfiguration

interface ICollectionConfigurationManager {

    fun get(id: String): CollectionConfiguration?

    fun getAll(): Set<CollectionConfiguration>

    fun getStage(id: String, stage: Int): CollectionStageConfiguration?

}
