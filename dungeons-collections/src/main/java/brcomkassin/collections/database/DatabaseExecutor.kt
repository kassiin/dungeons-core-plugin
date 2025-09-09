package brcomkassin.collections.database

import java.sql.PreparedStatement
import java.sql.SQLException
import javax.sql.DataSource

class DatabaseExecutor(val source: DataSource) : IDatabaseExecutor {

    override fun executeWrite(sql: String, statement: ((PreparedStatement) -> Unit?)?) {
        try {
            source.connection.use {
                it.prepareStatement(sql).use { s ->
                    statement?.invoke(s)
                    s.executeUpdate()
                }
            }
        } catch (exception: SQLException) {
            throw SQLException("Can't executeWrite fun on DatabaseExecutor", exception)
        }
    }

    override fun <T> executeRead(
        sql: String,
        adapter: SqlAdapter<T>,
        statement: ((PreparedStatement) -> Unit?)?
    ): T {
        try {
            source.connection.use {
                it.prepareStatement(sql).use { s ->
                    statement?.invoke(s)
                    return adapter
                        .adapt(
                            s.executeQuery()
                        )
                }
            }
        } catch (exception: SQLException) {
            throw SQLException("Can't executeRead fun on DatabaseExecutor", exception)
        }
    }
}
