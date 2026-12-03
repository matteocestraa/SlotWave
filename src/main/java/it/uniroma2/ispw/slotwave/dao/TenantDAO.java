package it.uniroma2.ispw.slotwave.dao;

import it.uniroma2.ispw.slotwave.model.Tenant;

import java.util.List;
import java.util.Optional;

public interface TenantDAO {
    Optional<Tenant> findById(String id);

    List<Tenant> findAll();

    void save(Tenant tenant);
}
