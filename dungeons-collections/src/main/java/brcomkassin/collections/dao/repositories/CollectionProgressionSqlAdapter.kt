package brcomkassin.collections.dao.repositories

import brcomkassin.collections.common.CollectionType
import brcomkassin.collections.dao.model.CollectionProgression
import brcomkassin.collections.database.SqlAdapter
import java.sql.ResultSet
import java.util.UUID

object CollectionProgressionSqlAdapter : SqlAdapter<CollectionProgression> {

    override fun adapt(x: ResultSet): CollectionProgression {
       return CollectionProgression(
           x.getString("id"),
           CollectionType.of(
               x.getString("collectionKey")
           ),
           x.getString("collectionKey"),
           x.getDouble("experience"),
           UUID.fromString(
               x.getString("player_id")
           )
       )
    }
}
