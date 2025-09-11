package brcomkassin.collections.dao.model

data class CollectionProgressionModel(
    val id: String,
    val collectionType: String,
    val collectionReference: String,
    var experience: Double,
    val playerId: String
)
