package com.error404.repository;

import com.error404.database.Database;
import com.error404.model.ErrorActivity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ErrorActivityRepository {

    public void insertEvent(int reportId, String eventType, String note) throws SQLException {
        String sql = "INSERT INTO error_activity (report_id, event_type, note) VALUES (?, ?, ?)";
        Connection conn = Database.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reportId);
            ps.setString(2, eventType);
            ps.setString(3, note);
            ps.executeUpdate();
        }
    }

    public List<ErrorActivity> findByReportId(int reportId) throws SQLException {
        String sql = """
                SELECT a.id,
                       a.report_id,
                       a.event_type,
                       a.note,
                       a.occurred_at,
                       r.error_code,
                       r.title AS report_title
                  FROM error_activity a
            INNER JOIN error_reports r ON a.report_id = r.id
                 WHERE a.report_id = ?
              ORDER BY a.occurred_at ASC
                """;
        List<ErrorActivity> events = new ArrayList<>();
        Connection conn = Database.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reportId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ErrorActivity e = new ErrorActivity();
                    e.setId(rs.getInt("id"));
                    e.setReportId(rs.getInt("report_id"));
                    e.setEventType(rs.getString("event_type"));
                    e.setNote(rs.getString("note"));
                    e.setOccurredAt(rs.getString("occurred_at"));
                    e.setErrorCode(rs.getString("error_code"));
                    e.setReportTitle(rs.getString("report_title"));
                    events.add(e);
                }
            }
        }
        return events;
    }
}
