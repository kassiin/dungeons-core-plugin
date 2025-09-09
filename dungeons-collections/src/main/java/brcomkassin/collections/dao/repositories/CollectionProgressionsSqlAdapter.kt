package brcomkassin.collections.dao.repositories

import brcomkassin.collections.dao.model.CollectionProgression
import brcomkassin.collections.dao.model.CollectionProgressions
import brcomkassin.collections.database.SqlAdapter
import java.sql.ResultSet

object CollectionProgressionsSqlAdapter : SqlAdapter<CollectionProgressions> {

    override fun adapt(x: ResultSet): CollectionProgressions {
        val list = mutableListOf<CollectionProgression>()
        while (x.next()) {
            val collectionProgression = CollectionProgressionSqlAdapter.adapt(x)
            list.add(collectionProgression)
        }
        return list
    }
}
