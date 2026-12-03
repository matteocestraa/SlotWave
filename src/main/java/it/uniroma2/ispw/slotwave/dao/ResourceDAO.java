package it.uniroma2.ispw.slotwave.dao;

import it.uniroma2.ispw.slotwave.model.Resource;

import java.util.List;
import java.util.Optional;

public interface ResourceDAO {
    Optional<Resource> findById(String id);

    List<Resource> findAll();

    List<Resource> findByTenant(String tenantId);

    void save(Resource resource);
}
