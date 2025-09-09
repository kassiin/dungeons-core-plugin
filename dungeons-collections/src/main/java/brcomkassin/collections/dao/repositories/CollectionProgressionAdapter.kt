package brcomkassin.collections.dao.repositories

import brcomkassin.collections.dao.enums.CollectionType
import brcomkassin.collections.dao.model.CollectionProgression
import brcomkassin.collections.database.SqlAdapter
import java.sql.ResultSet
import java.util.UUID

object CollectionProgressionAdapter : SqlAdapter<CollectionProgression> {

    override fun adapt(x: ResultSet): CollectionProgression {
       return CollectionProgression(
           x.getString("id"),
           CollectionType.valueOf(
               x.getString("type")),
           x.getDouble("experience"),
           UUID.fromString(
               x.getString("player_id"))
       )
    }
}
