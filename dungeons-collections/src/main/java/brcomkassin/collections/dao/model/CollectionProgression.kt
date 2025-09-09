package brcomkassin.collections.dao.model

import brcomkassin.collections.common.CollectionType
import java.util.UUID

data class CollectionProgression(
    val id: String,
    val collectionType: CollectionType,
    val collectionKey: String,
    var experience: Double,
    val playerUuid: UUID
)

typealias CollectionProgressions = MutableList<CollectionProgression>
