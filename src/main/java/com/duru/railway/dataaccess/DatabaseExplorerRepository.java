package com.duru.railway.dataaccess;

import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/*
 * Veritabanının kendisini (hangi tablolar var, içlerinde ne var) okur.
 * PostgreSQL'in information_schema'sından tablo ve kolon listesini alır.
 */
@Repository
public class DatabaseExplorerRepository {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseExplorerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // public şemasındaki tüm tablolar ve view'lar
    public List<TableInfo> findAllTables() {
        String sql = """
                SELECT table_name, table_type FROM information_schema.tables
                WHERE table_schema = 'public'
                ORDER BY table_type, table_name
                """;

        return jdbcTemplate.query(sql, (row, rowNumber) -> {
            String name = row.getString("table_name");
            return new TableInfo(name, row.getString("table_type"), countRows(name));
        });
    }

    // Tablonun kolon adları, veritabanındaki sırasıyla
    public List<String> findColumns(String tableName) {
        String sql = """
                SELECT column_name FROM information_schema.columns
                WHERE table_schema = 'public' AND table_name = ?
                ORDER BY ordinal_position
                """;
        return jdbcTemplate.queryForList(sql, String.class, tableName);
    }

    public long countRows(String tableName) {
        Long count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + quote(tableName), Long.class);
        return count == null ? 0 : count;
    }

    /*
     * Sadece istenen kolonları getirir (örneğin şifre kolonu hiç okunmaz).
     * Tablo ve kolon adları SQL'e parametre olarak verilemediği için,
     * servis bunları önce information_schema'daki gerçek adlarla doğrular (SQL injection'a karşı).
     */
    public List<Map<String, Object>> findRows(String tableName, List<String> columns, int limit) {
        StringBuilder columnList = new StringBuilder();
        for (String column : columns) {
            if (columnList.length() > 0) {
                columnList.append(", ");
            }
            columnList.append(quote(column));
        }

        String sql = "SELECT " + columnList + " FROM " + quote(tableName) + " ORDER BY 1 LIMIT ?";
        return jdbcTemplate.queryForList(sql, limit);
    }

    // "users" -> "\"users\"" : adı tırnak içine alır
    private String quote(String identifier) {
        return "\"" + identifier.replace("\"", "\"\"") + "\"";
    }
}
