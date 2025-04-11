package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.User;

import java.util.Optional;
import java.util.UUID;

public interface UserService {
    Optional<User> createUser(String username, String password);
    Optional<User> findUserById(UUID id);

    Optional<User> findUserByUsername(String username);
}
