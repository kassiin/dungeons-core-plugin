package brcomkassin.collections.database

import java.sql.ResultSet

@FunctionalInterface
interface SqlAdapter<T> {
    fun adapt(result: ResultSet): T
}