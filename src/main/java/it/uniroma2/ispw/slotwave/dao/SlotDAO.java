package it.uniroma2.ispw.slotwave.dao;

import it.uniroma2.ispw.slotwave.model.Slot;

import java.util.List;
import java.util.Optional;

public interface SlotDAO {
    Optional<Slot> findById(String id);

    List<Slot> findByResource(String resourceId);

    void save(Slot slot);
}
