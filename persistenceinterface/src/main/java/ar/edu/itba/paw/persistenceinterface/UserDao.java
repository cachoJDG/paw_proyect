package ar.edu.itba.paw.persistenceinterface;

import ar.edu.itba.paw.models.User;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface UserDao {
    Optional<User> create(final String username, final String password, String language);

    Optional<User> createInvitedUser(final String fullName, final String email);

   Optional<User> findById(final UUID id);

    Optional<User> findByUsername(String username);

    boolean updateUserDetails(UUID id, String encode, String firstName, String lastName, String gender, LocalDate birthDate);

    boolean updateUserDetailsWithoutPassword(UUID id, String firstName, String lastName, String gender, String language);

    boolean updatePassword(UUID id, String encode);

    String getLanguage(UUID id);
}
