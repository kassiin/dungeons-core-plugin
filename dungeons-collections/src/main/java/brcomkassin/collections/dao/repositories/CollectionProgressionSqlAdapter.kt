package brcomkassin.collections.dao.repositories

import brcomkassin.collections.dao.model.CollectionProgressionModel
import brcomkassin.collections.database.SqlAdapter
import java.sql.ResultSet

object CollectionProgressionSqlAdapter : SqlAdapter<CollectionProgressionModel> {

    override fun adapt(result: ResultSet): CollectionProgressionModel {
       return CollectionProgressionModel(
           result.getString("id"),
           result.getString("collection_type"),
           result.getString("collection_reference"),
           result.getDouble("experience"),
           result.getString("player_id")
       )
    }
}
