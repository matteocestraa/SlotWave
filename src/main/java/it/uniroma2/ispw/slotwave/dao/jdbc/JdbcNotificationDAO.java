package it.uniroma2.ispw.slotwave.dao.jdbc;

import it.uniroma2.ispw.slotwave.dao.NotificationDAO;
import it.uniroma2.ispw.slotwave.model.Notification;

import java.time.LocalDateTime;
import java.util.List;

public class JdbcNotificationDAO extends AbstractJdbcDAO<Notification> implements NotificationDAO {
    public JdbcNotificationDAO(JdbcConnectionProvider provider) {
        super(provider);
    }

    @Override
    protected RowMapper<Notification> mapper() {
        return rs -> new Notification(rs.getString("id"), rs.getString("user_id"), rs.getString("message"),
                rs.getObject("created_at", LocalDateTime.class), rs.getBoolean("is_read"));
    }

    @Override
    public List<Notification> findByUser(String userId) {
        return query("SELECT id, user_id, message, created_at, is_read FROM notifications WHERE user_id = ? ORDER BY created_at DESC",
                userId);
    }

    @Override
    public void save(Notification n) {
        update("INSERT INTO notifications (id, user_id, message, created_at, is_read) VALUES (?, ?, ?, ?, ?) "
                        + "ON DUPLICATE KEY UPDATE is_read = VALUES(is_read)",
                n.getId(), n.getUserId(), n.getMessage(), n.getCreatedAt(), n.isRead());
    }
}
