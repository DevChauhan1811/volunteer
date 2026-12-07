package com.volunteer.dao;

import com.volunteer.exception.DatabaseException;
import com.volunteer.model.Organization;
import com.volunteer.model.enums.AccountStatus;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Organization entity profiles.
 * Extends {@link AbstractJdbcDAO} to reuse try-with-resources JDBC lifecycle
 * management and functional {@link RowMapper} / {@link StatementBinder} contracts.
 */
public class OrganizationDAO extends AbstractJdbcDAO<Organization, Long> {

    private static final String BASE_SELECT = """
        SELECT o.id AS org_id, o.user_id, o.organization_name, o.description AS org_desc, o.contact_information,
               u.full_name, u.email, u.password_hash, u.account_status, u.created_at, u.updated_at
        FROM organizations o
        JOIN users u ON o.user_id = u.id
    """;

    private final RowMapper<Organization> rowMapper = this::mapResultSetToOrganization;

    @Override
    public Organization create(Organization org) throws DatabaseException {
        String sql = "INSERT INTO organizations (user_id, organization_name, description, contact_information) VALUES (?, ?, ?, ?)";
        long generatedId = executeInsertAndReturnKey(sql, ps -> {
            ps.setLong(1, org.getId());
            ps.setString(2, org.getOrganizationName());
            ps.setString(3, org.getDescription());
            ps.setString(4, org.getContactInformation());
        }, "Failed to persist organization profile");
        if (generatedId > 0) {
            org.setOrganizationId(generatedId);
        }
        return org;
    }

    @Override
    public Optional<Organization> findById(Long id) throws DatabaseException {
        return queryForObject(
                BASE_SELECT + " WHERE o.id = ?",
                ps -> ps.setLong(1, id),
                rowMapper,
                "Failed finding organization by ID " + id
        );
    }

    public Optional<Organization> findByUserId(Long userId) throws DatabaseException {
        return queryForObject(
                BASE_SELECT + " WHERE o.user_id = ?",
                ps -> ps.setLong(1, userId),
                rowMapper,
                "Failed finding organization for user ID " + userId
        );
    }

    @Override
    public List<Organization> findAll() throws DatabaseException {
        return queryForList(
                BASE_SELECT + " ORDER BY o.organization_name ASC",
                null,
                rowMapper,
                "Failed retrieving organizations"
        );
    }

    @Override
    public boolean update(Organization org) throws DatabaseException {
        String sql = "UPDATE organizations SET organization_name = ?, description = ?, contact_information = ? WHERE id = ?";
        return executeUpdate(sql, ps -> {
            ps.setString(1, org.getOrganizationName());
            ps.setString(2, org.getDescription());
            ps.setString(3, org.getContactInformation());
            ps.setLong(4, org.getOrganizationId());
        }, "Failed updating organization") > 0;
    }

    @Override
    public boolean deleteById(Long id) throws DatabaseException {
        return executeUpdate(
                "DELETE FROM organizations WHERE id = ?",
                ps -> ps.setLong(1, id),
                "Failed deleting organization"
        ) > 0;
    }

    private Organization mapResultSetToOrganization(ResultSet rs) throws SQLException {
        Organization org = new Organization();
        org.setId(rs.getLong("user_id"));
        org.setOrganizationId(rs.getLong("org_id"));
        org.setFullName(rs.getString("full_name"));
        org.setEmail(rs.getString("email"));
        org.setPasswordHash(rs.getString("password_hash"));
        org.setAccountStatus(AccountStatus.fromString(rs.getString("account_status")));
        org.setOrganizationName(rs.getString("organization_name"));
        org.setDescription(rs.getString("org_desc"));
        org.setContactInformation(rs.getString("contact_information"));

        Timestamp c = rs.getTimestamp("created_at");
        if (c != null) org.setCreatedAt(c.toLocalDateTime());
        Timestamp u = rs.getTimestamp("updated_at");
        if (u != null) org.setUpdatedAt(u.toLocalDateTime());

        return org;
    }
}
