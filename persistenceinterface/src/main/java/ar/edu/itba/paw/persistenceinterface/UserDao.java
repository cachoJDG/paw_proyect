package ar.edu.itba.paw.persistenceinterface;

import ar.edu.itba.paw.models.User;

import java.util.Optional;

public interface UserDao {
    Optional<User> create(final String username);
   Optional<User> findById(final long id);

    Optional<User> findByUsername(String username);
}
