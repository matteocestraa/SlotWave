package it.uniroma2.ispw.slotwave.dao.jdbc;

import it.uniroma2.ispw.slotwave.dao.TenantDAO;
import it.uniroma2.ispw.slotwave.model.Tenant;

import java.util.List;
import java.util.Optional;

public class JdbcTenantDAO extends AbstractJdbcDAO<Tenant> implements TenantDAO {
    public JdbcTenantDAO(JdbcConnectionProvider provider) {
        super(provider);
    }

    @Override
    protected RowMapper<Tenant> mapper() {
        return rs -> new Tenant(rs.getString("id"), rs.getString("name"));
    }

    @Override
    public Optional<Tenant> findById(String id) {
        return queryOne("SELECT id, name FROM tenants WHERE id = ?", id);
    }

    @Override
    public List<Tenant> findAll() {
        return query("SELECT id, name FROM tenants ORDER BY name");
    }

    @Override
    public void save(Tenant t) {
        update("INSERT INTO tenants (id, name) VALUES (?, ?) ON DUPLICATE KEY UPDATE name = VALUES(name)", t.getId(), t.getName());
    }
}
