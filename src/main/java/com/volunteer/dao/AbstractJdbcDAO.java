package com.volunteer.dao;

import com.volunteer.exception.DatabaseException;
import com.volunteer.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Abstract template-method base class for JDBC DAOs.
 * Centralizes try-with-resources lifecycle management for Connections, PreparedStatements,
 * and ResultSets while translating low-level {@link SQLException}s into {@link DatabaseException}.
 *
 * @param <T>  entity type
 * @param <ID> primary key type
 */
public abstract class AbstractJdbcDAO<T, ID> implements BaseDAO<T, ID> {

    protected Optional<T> queryForObject(String sql, StatementBinder binder, RowMapper<T> mapper, String errorContext)
            throws DatabaseException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (binder != null) {
                binder.bind(ps);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.ofNullable(mapper.mapRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseException(errorContext + ": " + e.getMessage(), e);
        }
    }

    protected List<T> queryForList(String sql, StatementBinder binder, RowMapper<T> mapper, String errorContext)
            throws DatabaseException {
        List<T> results = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (binder != null) {
                binder.bind(ps);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapper.mapRow(rs));
                }
            }
            return results;
        } catch (SQLException e) {
            throw new DatabaseException(errorContext + ": " + e.getMessage(), e);
        }
    }

    protected int executeUpdate(String sql, StatementBinder binder, String errorContext) throws DatabaseException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (binder != null) {
                binder.bind(ps);
            }
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException(errorContext + ": " + e.getMessage(), e);
        }
    }

    protected long executeInsertAndReturnKey(String sql, StatementBinder binder, String errorContext)
            throws DatabaseException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (binder != null) {
                binder.bind(ps);
            }
            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new DatabaseException(errorContext + ": no rows affected.");
            }
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
            return -1L;
        } catch (SQLException e) {
            throw new DatabaseException(errorContext + ": " + e.getMessage(), e);
        }
    }
}
