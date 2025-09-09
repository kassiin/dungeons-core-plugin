package brcomkassin.collections.dao.model

import brcomkassin.collections.dao.enums.CollectionType
import java.util.UUID

data class CollectionProgression(
    val id: String,
    val type: CollectionType,
    var experience: Double,
    val playerUuid: UUID
)

typealias CollectionProgressions = MutableList<CollectionProgression>
