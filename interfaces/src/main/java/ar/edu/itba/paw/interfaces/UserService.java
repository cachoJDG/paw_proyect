package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.User;

import java.util.Optional;

public interface UserService {
    User createUser(String username);
    Optional<User> findUserById(long id);

    User register(String username);
}
