package com.error404.repository;

import com.error404.database.Database;
import com.error404.model.ErrorReport;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ErrorReportRepository {

    private static final String BASE_SELECT = """
            SELECT r.id,
                   r.error_code,
                   r.title,
                   r.description,
                   r.category_id,
                   c.name  AS category_name,
                   r.severity,
                   r.status,
                   r.created_at
              FROM error_reports r
        INNER JOIN categories c ON r.category_id = c.id
        """;

    private ErrorReport mapRow(ResultSet rs) throws SQLException {
        ErrorReport r = new ErrorReport();
        r.setId(rs.getInt("id"));
        r.setErrorCode(rs.getString("error_code"));
        r.setTitle(rs.getString("title"));
        r.setDescription(rs.getString("description"));
        r.setCategoryId(rs.getInt("category_id"));
        r.setCategoryName(rs.getString("category_name"));
        r.setSeverity(rs.getString("severity"));
        r.setStatus(rs.getString("status"));
        r.setCreatedAt(rs.getString("created_at"));
        return r;
    }

    public int insert(ErrorReport report) throws SQLException {
        String sql = """
                INSERT INTO error_reports
                    (error_code, title, description, category_id, severity, status)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        Connection conn = Database.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, report.getErrorCode());
            ps.setString(2, report.getTitle());
            ps.setString(3, report.getDescription());
            ps.setInt(4,    report.getCategoryId());
            ps.setString(5, report.getSeverity());
            ps.setString(6, report.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    report.setId(generatedId);
                    return generatedId;
                }
            }
        }
        throw new SQLException("Insert succeeded but no generated key was returned.");
    }

    public List<ErrorReport> findAll() throws SQLException {
        String sql = BASE_SELECT + " ORDER BY r.id DESC";
        List<ErrorReport> reports = new ArrayList<>();
        Connection conn = Database.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                reports.add(mapRow(rs));
            }
        }
        return reports;
    }

    public ErrorReport findById(int id) throws SQLException {
        String sql = BASE_SELECT + " WHERE r.id = ?";
        Connection conn = Database.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public List<ErrorReport> findByTitleOrCode(String query) throws SQLException {
        String sql = BASE_SELECT
                + " WHERE r.title LIKE ? OR r.error_code LIKE ?"
                + " ORDER BY r.id DESC";
        String pattern = "%" + query + "%";
        List<ErrorReport> reports = new ArrayList<>();
        Connection conn = Database.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) reports.add(mapRow(rs));
            }
        }
        return reports;
    }

    public List<ErrorReport> findByFilters(String severity, String status) throws SQLException {
        boolean filterSeverity = severity != null && !severity.isBlank();
        boolean filterStatus   = status   != null && !status.isBlank();

        StringBuilder sql = new StringBuilder(BASE_SELECT);
        if (filterSeverity && filterStatus) {
            sql.append(" WHERE r.severity = ? AND r.status = ?");
        } else if (filterSeverity) {
            sql.append(" WHERE r.severity = ?");
        } else if (filterStatus) {
            sql.append(" WHERE r.status = ?");
        }
        sql.append(" ORDER BY r.id DESC");

        List<ErrorReport> reports = new ArrayList<>();
        Connection conn = Database.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int i = 1;
            if (filterSeverity) ps.setString(i++, severity);
            if (filterStatus)   ps.setString(i,   status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) reports.add(mapRow(rs));
            }
        }
        return reports;
    }

    public void update(ErrorReport report) throws SQLException {
        String sql = """
                UPDATE error_reports
                   SET error_code  = ?,
                       title       = ?,
                       description = ?,
                       category_id = ?,
                       severity    = ?,
                       status      = ?
                 WHERE id = ?
                """;
        Connection conn = Database.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, report.getErrorCode());
            ps.setString(2, report.getTitle());
            ps.setString(3, report.getDescription());
            ps.setInt(4,    report.getCategoryId());
            ps.setString(5, report.getSeverity());
            ps.setString(6, report.getStatus());
            ps.setInt(7,    report.getId());
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new SQLException("Update failed: report id=" + report.getId() + " not found.");
            }
        }
    }

    public void delete(int id) throws SQLException {
        Connection conn = Database.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM error_reports WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public boolean existsByErrorCode(String errorCode, int excludeId) throws SQLException {
        Connection conn = Database.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM error_reports WHERE error_code = ? AND id != ?")) {
            ps.setString(1, errorCode);
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public ErrorReport getRandom() throws SQLException {
        return getRandomExcluding(0);
    }

    public ErrorReport getRandomExcluding(int excludeId) throws SQLException {
        String sql = BASE_SELECT
                + " WHERE r.id != ?"
                + " ORDER BY RANDOM() LIMIT 1";
        Connection conn = Database.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        if (excludeId == 0) return null;
        return getRandom();
    }

    public int countTotal() throws SQLException {
        return runCount("SELECT COUNT(*) FROM error_reports");
    }

    public int countUnresolved() throws SQLException {
        return runCount("SELECT COUNT(*) FROM error_reports WHERE status != 'Resolved'");
    }

    public int countCritical() throws SQLException {
        return runCount("SELECT COUNT(*) FROM error_reports WHERE severity IN ('Critical', 'Reality Collapse')");
    }

    private int runCount(String sql) throws SQLException {
        Connection conn = Database.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }
}
