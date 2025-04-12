package ar.edu.itba.paw.persistenceinterface;

import ar.edu.itba.paw.models.User;

import java.util.Optional;
import java.util.UUID;

public interface UserDao {
    Optional<User> create(final String username, final String password);
   Optional<User> findById(final UUID id);

    Optional<User> findByUsername(String username);
}
