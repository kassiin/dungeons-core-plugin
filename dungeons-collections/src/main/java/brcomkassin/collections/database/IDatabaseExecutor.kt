package brcomkassin.collections.database

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.sql.PreparedStatement

interface IDatabaseExecutor {

    fun executeWrite(sql: String) {
        executeWrite(sql, null)
    }

    fun executeWrite(sql: String, statement: ((PreparedStatement) -> Unit?)?)

    suspend fun executeWriteAsync(sql: String) = withContext(Dispatchers.IO) {
        executeWrite(sql)
    }

    suspend fun executeWriteAsync(sql: String, statement: ((PreparedStatement) -> Unit?)?) =
        withContext(Dispatchers.IO) {
            executeWrite(sql, statement)
        }

    fun <T> executeRead(sql: String, adapter: SqlAdapter<T>): T {
        return executeRead(sql, adapter, null)
    }

    fun <T> executeRead(sql: String, adapter: SqlAdapter<T>, statement: ((PreparedStatement) -> Unit?)?): T

    suspend fun <T> executeReadAsync(sql: String, adapter: SqlAdapter<T>): T = withContext(Dispatchers.IO) {
        executeRead(sql, adapter)
    }

    suspend fun <T> executeReadAsync(sql: String, adapter: SqlAdapter<T>, statement: ((PreparedStatement) -> Unit?)?): T =
        withContext(Dispatchers.IO) {
            executeRead(sql, adapter, statement)
        }

    fun shutdown()

}
