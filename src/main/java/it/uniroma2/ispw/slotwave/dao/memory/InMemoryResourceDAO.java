package it.uniroma2.ispw.slotwave.dao.memory;

import it.uniroma2.ispw.slotwave.dao.ResourceDAO;
import it.uniroma2.ispw.slotwave.model.Resource;

import java.util.List;
import java.util.Optional;

public class InMemoryResourceDAO implements ResourceDAO {
    private final InMemoryStore<Resource> store;

    public InMemoryResourceDAO(InMemoryStore<Resource> store) {
        this.store = store;
    }

    @Override
    public Optional<Resource> findById(String id) {
        return store.findById(id);
    }

    @Override
    public List<Resource> findAll() {
        return store.findWhere(r -> true, Resource::getName);
    }

    @Override
    public List<Resource> findByTenant(String tenantId) {
        return store.findWhere(r -> r.getTenantId().equals(tenantId), Resource::getName);
    }

    @Override
    public void save(Resource resource) {
        store.save(resource);
    }
}
