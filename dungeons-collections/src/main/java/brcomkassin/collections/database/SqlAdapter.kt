package brcomkassin.collections.database

import brcomkassin.collections.common.Adapter
import java.sql.ResultSet

interface SqlAdapter<T> : Adapter<ResultSet, T>