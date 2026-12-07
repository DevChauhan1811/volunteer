package com.volunteer.dao;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Functional interface mapping a JDBC {@link ResultSet} row to a typed domain entity.
 *
 * @param <T> target domain type
 */
@FunctionalInterface
public interface RowMapper<T> {

    /**
     * Maps the current row of the {@link ResultSet} into an instance of {@code T}.
     */
    T mapRow(ResultSet rs) throws SQLException;
}
