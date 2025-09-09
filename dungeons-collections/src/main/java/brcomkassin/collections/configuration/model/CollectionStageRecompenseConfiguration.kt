package brcomkassin.collections.configuration.model

data class CollectionStageRecompenseConfiguration(val name: String, val execute: String) {
}

typealias CollectionStageRecompensesConfiguration = List<CollectionStageRecompenseConfiguration>
