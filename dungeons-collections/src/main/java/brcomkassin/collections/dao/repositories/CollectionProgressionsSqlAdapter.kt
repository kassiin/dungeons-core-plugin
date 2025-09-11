package brcomkassin.collections.dao.repositories

import brcomkassin.collections.dao.model.CollectionProgressionModel
import brcomkassin.collections.database.SqlAdapter
import java.sql.ResultSet

object CollectionProgressionsSqlAdapter : SqlAdapter<List<CollectionProgressionModel>> {

    override fun adapt(result: ResultSet): List<CollectionProgressionModel> {
        val list = mutableListOf<CollectionProgressionModel>()
        while (result.next()) {
            val collectionProgression = CollectionProgressionSqlAdapter.adapt(result)
            list.add(collectionProgression)
        }
        return list
    }
}
