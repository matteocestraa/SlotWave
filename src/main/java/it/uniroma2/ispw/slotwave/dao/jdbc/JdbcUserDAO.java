package it.uniroma2.ispw.slotwave.dao.jdbc;

import it.uniroma2.ispw.slotwave.dao.UserDAO;
import it.uniroma2.ispw.slotwave.model.Role;
import it.uniroma2.ispw.slotwave.model.User;

import java.util.List;
import java.util.Optional;

public class JdbcUserDAO extends AbstractJdbcDAO<User> implements UserDAO {
    private static final String COLUMNS = "SELECT id, email, full_name, password_hash, role, tenant_id, priority_score FROM users";

    public JdbcUserDAO(JdbcConnectionProvider provider) {
        super(provider);
    }

    @Override
    protected RowMapper<User> mapper() {
        return rs -> new User(rs.getString("id"), rs.getString("email"), rs.getString("full_name"),
                rs.getString("password_hash"), Role.valueOf(rs.getString("role")), rs.getString("tenant_id"),
                rs.getInt("priority_score"));
    }

    @Override
    public Optional<User> findById(String id) {
        return queryOne(COLUMNS + " WHERE id = ?", id);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return queryOne(COLUMNS + " WHERE LOWER(email) = LOWER(?)", email);
    }

    @Override
    public List<User> findAll() {
        return query(COLUMNS + " ORDER BY email");
    }

    @Override
    public void save(User u) {
        update("INSERT INTO users (id, email, full_name, password_hash, role, tenant_id, priority_score) VALUES (?, ?, ?, ?, ?, ?, ?) "
                        + "ON DUPLICATE KEY UPDATE full_name = VALUES(full_name), password_hash = VALUES(password_hash), priority_score = VALUES(priority_score)",
                u.getId(), u.getEmail(), u.getFullName(), u.getPasswordHash(), u.getRole().name(), u.getTenantId(), u.getPriorityScore());
    }
}
