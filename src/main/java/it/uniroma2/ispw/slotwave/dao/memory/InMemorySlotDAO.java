package it.uniroma2.ispw.slotwave.dao.memory;

import it.uniroma2.ispw.slotwave.dao.SlotDAO;
import it.uniroma2.ispw.slotwave.model.Slot;

import java.util.List;
import java.util.Optional;

public class InMemorySlotDAO implements SlotDAO {
    private final InMemoryStore<Slot> store;

    public InMemorySlotDAO(InMemoryStore<Slot> store) {
        this.store = store;
    }

    @Override
    public Optional<Slot> findById(String id) {
        return store.findById(id);
    }

    @Override
    public List<Slot> findByResource(String resourceId) {
        return store.findWhere(s -> s.getResourceId().equals(resourceId), Slot::getStart);
    }

    @Override
    public void save(Slot slot) {
        store.save(slot);
    }
}
