package it.uniroma2.ispw.slotwave.dao;

import it.uniroma2.ispw.slotwave.model.User;

import java.util.List;
import java.util.Optional;

public interface UserDAO {
    Optional<User> findById(String id);

    Optional<User> findByEmail(String email);

    List<User> findAll();

    void save(User user);
}
