package it.uniroma2.ispw.slotwave.dao.jdbc;

import it.uniroma2.ispw.slotwave.dao.ResourceDAO;
import it.uniroma2.ispw.slotwave.model.PolicyType;
import it.uniroma2.ispw.slotwave.model.Resource;

import java.util.List;
import java.util.Optional;

public class JdbcResourceDAO extends AbstractJdbcDAO<Resource> implements ResourceDAO {
    private static final String COLUMNS = "SELECT id, tenant_id, name, type, policy_type, confirmation_minutes FROM resources";

    public JdbcResourceDAO(JdbcConnectionProvider provider) {
        super(provider);
    }

    @Override
    protected RowMapper<Resource> mapper() {
        return rs -> new Resource(rs.getString("id"), rs.getString("tenant_id"), rs.getString("name"), rs.getString("type"),
                PolicyType.valueOf(rs.getString("policy_type")), rs.getInt("confirmation_minutes"));
    }

    @Override
    public Optional<Resource> findById(String id) {
        return queryOne(COLUMNS + " WHERE id = ?", id);
    }

    @Override
    public List<Resource> findAll() {
        return query(COLUMNS + " ORDER BY name");
    }

    @Override
    public List<Resource> findByTenant(String tenantId) {
        return query(COLUMNS + " WHERE tenant_id = ? ORDER BY name", tenantId);
    }

    @Override
    public void save(Resource r) {
        update("INSERT INTO resources (id, tenant_id, name, type, policy_type, confirmation_minutes) VALUES (?, ?, ?, ?, ?, ?) "
                        + "ON DUPLICATE KEY UPDATE policy_type = VALUES(policy_type), confirmation_minutes = VALUES(confirmation_minutes)",
                r.getId(), r.getTenantId(), r.getName(), r.getType(), r.getPolicyType().name(), r.getConfirmationWindowMinutes());
    }
}
