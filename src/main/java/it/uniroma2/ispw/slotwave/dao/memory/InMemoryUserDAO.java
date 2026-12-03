package it.uniroma2.ispw.slotwave.dao.memory;

import it.uniroma2.ispw.slotwave.dao.UserDAO;
import it.uniroma2.ispw.slotwave.model.User;

import java.util.List;
import java.util.Optional;

public class InMemoryUserDAO implements UserDAO {
    private final InMemoryStore<User> store;

    public InMemoryUserDAO(InMemoryStore<User> store) {
        this.store = store;
    }

    @Override
    public Optional<User> findById(String id) {
        return store.findById(id);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return store.findWhere(u -> u.getEmail().equalsIgnoreCase(email)).stream().findFirst();
    }

    @Override
    public List<User> findAll() {
        return store.findWhere(u -> true, User::getEmail);
    }

    @Override
    public void save(User user) {
        store.save(user);
    }
}
