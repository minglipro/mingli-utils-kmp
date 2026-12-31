package com.mingliqiye.utils.mybatis.typehandler

import com.mingliqiye.utils.mybatis.CallType
import com.mingliqiye.utils.mybatis.QuickBaseTypeHandler
import com.mingliqiye.utils.mybatis.QuickBaseTypeHandlerValueGetter
import com.mingliqiye.utils.time.DateTime
import com.mingliqiye.utils.time.toDateTime
import com.mingliqiye.utils.time.toSqlTimestamp
import org.apache.ibatis.type.JdbcType
import org.apache.ibatis.type.MappedTypes
import java.sql.PreparedStatement
import java.sql.Types

/**
 * DateTime类型处理器，用于在数据库和Java对象之间转换DateTime类型
 */
@MappedTypes(DateTime::class)
class DateTimeTypeHandler : QuickBaseTypeHandler<DateTime>() {
    /**
     * 从 JDBC 数据源读取 Timestamp 并转换为 [DateTime]，数据库值为 null 时返回 null。
     */
    override fun getValue(vg: QuickBaseTypeHandlerValueGetter, ct: CallType, ci: Int?, cn: String?): DateTime? {
        val data = (
            when (ct) {
                CallType.RESULTSET_INDEX -> vg.resultSet!!.getTimestamp(ci!!)
                CallType.RESULTSET_NAME -> vg.resultSet!!.getTimestamp(cn!!)
                CallType.CALLABLE_STATEMENT_INDEX -> vg.callableStatement!!.getTimestamp(ci!!)
            }
            )
        if (data == null) {
            return null
        }
        return data.toDateTime()
    }

    /**
     * 将 [DateTime] 以 Timestamp 形式写入 PreparedStatement，参数为 null 时写入 TIMESTAMP 类型的 NULL。
     */
    override fun setValue(ps: PreparedStatement, index: Int, parameter: DateTime?, jdbcType: JdbcType?) {
        if (parameter == null) {
            ps.setNull(index, Types.TIMESTAMP)
            return
        }
        ps.setTimestamp(index, parameter.toSqlTimestamp())
    }
}
