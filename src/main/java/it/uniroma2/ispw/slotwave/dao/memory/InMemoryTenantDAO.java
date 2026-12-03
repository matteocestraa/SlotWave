package it.uniroma2.ispw.slotwave.dao.memory;

import it.uniroma2.ispw.slotwave.dao.TenantDAO;
import it.uniroma2.ispw.slotwave.model.Tenant;

import java.util.List;
import java.util.Optional;

public class InMemoryTenantDAO implements TenantDAO {
    private final InMemoryStore<Tenant> store;

    public InMemoryTenantDAO(InMemoryStore<Tenant> store) {
        this.store = store;
    }

    @Override
    public Optional<Tenant> findById(String id) {
        return store.findById(id);
    }

    @Override
    public List<Tenant> findAll() {
        return store.findWhere(t -> true, Tenant::getName);
    }

    @Override
    public void save(Tenant tenant) {
        store.save(tenant);
    }
}
