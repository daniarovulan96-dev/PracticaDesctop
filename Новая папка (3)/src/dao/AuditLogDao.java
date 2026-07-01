package dao;

import db.Database;
import model.AuditLog;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class AuditLogDao {

    public void insert(Integer userId, String action, String result) throws SQLException {
        String sql = "INSERT INTO audit_log (user_id, action, result) VALUES (?, ?, ?)";
        try (PreparedStatement ps = Database.getConnection().prepareStatement(sql)) {
            if (userId != null) {
                ps.setInt(1, userId);
            } else {
                ps.setNull(1, java.sql.Types.INTEGER);
            }
            ps.setString(2, action);
            ps.setString(3, result);
            ps.executeUpdate();
        }
    }

    public List<AuditLog> findAll() throws SQLException {
        String sql = """
                SELECT a.id, a.user_id, a.action, a.`timestamp`, a.result, u.fullname AS user_fullname
                FROM audit_log a
                LEFT JOIN users u ON u.id = a.user_id
                ORDER BY a.id DESC
                """;
        List<AuditLog> logs = new ArrayList<>();
        try (PreparedStatement ps = Database.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                AuditLog log = new AuditLog();
                log.setId(rs.getInt("id"));
                int uid = rs.getInt("user_id");
                log.setUserId(rs.wasNull() ? null : uid);
                log.setAction(rs.getString("action"));
                Timestamp ts = rs.getTimestamp("timestamp");
                if (ts != null) {
                    log.setTimestamp(ts.toLocalDateTime());
                }
                log.setResult(rs.getString("result"));
                log.setUserFullname(rs.getString("user_fullname"));
                logs.add(log);
            }
        }
        return logs;
    }
}
