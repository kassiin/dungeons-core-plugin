package brcomkassin.collections.dao.repositories

import brcomkassin.collections.dao.model.CollectionProgression
import brcomkassin.collections.dao.model.CollectionProgressions
import brcomkassin.collections.database.SqlAdapter
import java.sql.ResultSet

object CollectionProgressionsAdapter : SqlAdapter<CollectionProgressions> {

    override fun adapt(result: ResultSet): CollectionProgressions {
        val list = mutableListOf<CollectionProgression>()
        while (result.next()) {
            val collectionProgression = CollectionProgressionAdapter.adapt(result)
            list.add(collectionProgression)
        }
        return list
    }
}
