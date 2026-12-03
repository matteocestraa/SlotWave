package it.uniroma2.ispw.slotwave.dao.memory;

import it.uniroma2.ispw.slotwave.dao.WaitlistDAO;
import it.uniroma2.ispw.slotwave.model.WaitlistEntry;
import it.uniroma2.ispw.slotwave.model.WaitlistState;

import java.util.List;
import java.util.Optional;

public class InMemoryWaitlistDAO implements WaitlistDAO {
    private final InMemoryStore<WaitlistEntry> store;

    public InMemoryWaitlistDAO(InMemoryStore<WaitlistEntry> store) {
        this.store = store;
    }

    @Override
    public Optional<WaitlistEntry> findById(String id) {
        return store.findById(id);
    }

    @Override
    public List<WaitlistEntry> findBySlot(String slotId) {
        return store.findWhere(e -> e.getSlotId().equals(slotId), WaitlistEntry::getJoinedAt);
    }

    @Override
    public List<WaitlistEntry> findByUser(String userId) {
        return store.findWhere(e -> e.getUserId().equals(userId), WaitlistEntry::getJoinedAt);
    }

    @Override
    public List<WaitlistEntry> findByState(WaitlistState state) {
        return store.findWhere(e -> e.getState() == state, WaitlistEntry::getJoinedAt);
    }

    @Override
    public void save(WaitlistEntry entry) {
        store.save(entry);
    }
}
