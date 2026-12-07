package com.volunteer.dao;

import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Functional interface for binding typed parameters to a JDBC {@link PreparedStatement}.
 */
@FunctionalInterface
public interface StatementBinder {

    /**
     * Binds positional parameters on the supplied {@link PreparedStatement}.
     */
    void bind(PreparedStatement ps) throws SQLException;
}
