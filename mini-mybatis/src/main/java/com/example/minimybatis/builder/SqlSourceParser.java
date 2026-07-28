package com.example.minimybatis.builder;

import com.example.minimybatis.mapping.BoundSql;
import com.example.minimybatis.mapping.ParameterMapping;

import java.util.ArrayList;
import java.util.List;

/**
 * SQL 占位符解析器。
 */
public class SqlSourceParser {
    /**
     * 解析包含 #{param} 的原始 SQL。
     *
     * @param rawSql 原始 SQL
     * @return 解析后的 BoundSql
     */
    public BoundSql parse(String rawSql) {
        StringBuilder jdbcSql = new StringBuilder();
        List<ParameterMapping> parameterMappings = new ArrayList<>();
        int index = 0;
        while (index < rawSql.length()) {
            int start = rawSql.indexOf("#{", index);
            if (start == -1) {
                jdbcSql.append(rawSql.substring(index));
                break;
            }
            int end = rawSql.indexOf("}", start);
            if (end == -1) {
                throw new IllegalArgumentException("Missing } in SQL placeholder: " + rawSql);
            }
            jdbcSql.append(rawSql, index, start);
            jdbcSql.append("?");
            String propertyName = rawSql.substring(start + 2, end).trim();
            parameterMappings.add(new ParameterMapping(parameterMappings.size() + 1, propertyName));
            index = end + 1;
        }
        return new BoundSql(normalizeSql(jdbcSql.toString()), parameterMappings);
    }

    /**
     * 压缩 SQL 空白字符，方便日志和断言阅读。
     *
     * @param sql SQL
     * @return 压缩后的 SQL
     */
    private String normalizeSql(String sql) {
        return sql.replaceAll("\\s+", " ").trim();
    }
}
