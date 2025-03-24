package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.User;

import java.util.Optional;

public interface UserDao {
    User create(final String username);
   Optional<User> findById(final long id);
}
