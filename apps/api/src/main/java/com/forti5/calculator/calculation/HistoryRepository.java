package com.forti5.calculator.calculation;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

@Repository
public class HistoryRepository {
    private final JdbcTemplate jdbcTemplate;

    public HistoryRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.jdbcTemplate.execute("""
                create table if not exists calculation_history (
                    id integer primary key autoincrement,
                    expression text not null,
                    result text not null,
                    mode text not null,
                    angle_unit text not null,
                    created_at text not null
                )
                """);
    }

    public HistoryEntry save(String expression, String result, CalculatorMode mode, AngleUnit angleUnit) {
        Instant createdAt = Instant.now();
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    "insert into calculation_history(expression, result, mode, angle_unit, created_at) values (?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            statement.setString(1, expression);
            statement.setString(2, result);
            statement.setString(3, mode.name());
            statement.setString(4, angleUnit.name());
            statement.setString(5, createdAt.toString());
            return statement;
        }, keyHolder);

        return new HistoryEntry(
                Objects.requireNonNull(keyHolder.getKey()).longValue(),
                expression,
                result,
                mode,
                angleUnit,
                createdAt
        );
    }

    public List<HistoryEntry> findRecent(int limit) {
        return jdbcTemplate.query(
                "select id, expression, result, mode, angle_unit, created_at from calculation_history order by id desc limit ?",
                (rs, rowNum) -> new HistoryEntry(
                        rs.getLong("id"),
                        rs.getString("expression"),
                        rs.getString("result"),
                        CalculatorMode.valueOf(rs.getString("mode")),
                        AngleUnit.valueOf(rs.getString("angle_unit")),
                        Instant.parse(rs.getString("created_at"))
                ),
                limit
        );
    }

    public void clear() {
        jdbcTemplate.update("delete from calculation_history");
    }
}

