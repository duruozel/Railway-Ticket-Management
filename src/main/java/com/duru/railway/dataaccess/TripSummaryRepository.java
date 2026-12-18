package com.duru.railway.dataaccess;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.duru.railway.model.TripSummary;

/*
 * trip_summary_view'ı okur.
 * View bir JPA entity'si olmadığı için burada düz SQL kullanıyoruz (JdbcTemplate).
 */
@Repository
public class TripSummaryRepository {

    private final JdbcTemplate jdbcTemplate;

    public TripSummaryRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // En çok gelir getiren seferler önce
    public List<TripSummary> findTopByRevenue(int limit) {
        String sql = """
                SELECT * FROM trip_summary_view
                ORDER BY revenue DESC, sold_seats DESC, departure_time
                LIMIT ?
                """;

        return jdbcTemplate.query(sql, (row, rowNumber) -> new TripSummary(
                row.getLong("trip_id"),
                row.getString("train_name"),
                row.getString("train_number"),
                row.getString("departure_station"),
                row.getString("arrival_station"),
                row.getTimestamp("departure_time").toLocalDateTime(),
                row.getTimestamp("arrival_time").toLocalDateTime(),
                row.getBigDecimal("ticket_price"),
                row.getLong("total_seats"),
                row.getLong("sold_seats"),
                row.getLong("confirmed_tickets"),
                row.getBigDecimal("revenue")), limit);
    }
}
