package com.minecraftcitiesnetwork.health.database.sqlite;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.format.DateTimeParseException;

@MappedTypes(Instant.class)
public class InstantAsTextHandler extends BaseTypeHandler<Instant> {

    @Override
    public void setNonNullParameter(PreparedStatement ps,
                                    int i,
                                    Instant parameter,
                                    JdbcType jdbcType) throws SQLException {
        ps.setString(i, parameter.toString());
    }

    @Override
    public Instant getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return parse(rs.getString(columnName));
    }

    @Override
    public Instant getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return parse(rs.getString(columnIndex));
    }

    @Override
    public Instant getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return parse(cs.getString(columnIndex));
    }

    private static Instant parse(String raw) throws SQLException {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (!trimmed.isEmpty() && trimmed.chars().allMatch(Character::isDigit)) {
            try {
                return Instant.ofEpochMilli(Long.parseLong(trimmed));
            } catch (NumberFormatException ex) {
                throw new SQLException("Cannot parse Instant: " + raw, ex);
            }
        }
        try {
            return Instant.parse(trimmed);
        } catch (DateTimeParseException ex) {
            throw new SQLException("Cannot parse Instant: " + raw, ex);
        }
    }
}
