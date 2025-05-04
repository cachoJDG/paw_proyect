package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.User;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface UserService {
    Optional<User> createUser(String username, String password);

    Optional<User> findUserById(UUID id);

    Optional<User> findUserByUsername(String username);

    boolean updateUserDetails(UUID id, String password, String firstName, String lastName, String gender, LocalDate birthDate);

    /** Actualiza sólo los datos personales (sin contraseña). */
    boolean updateUserDetailsWithoutPassword(UUID id, String firstName, String lastName, String gender, String language);

    /** Cambia la contraseña. */
    boolean updatePassword(UUID id, String newPassword);

    String getLanguage(UUID id);

    Optional<User> createInvitedUser(String fullName, String email);

}
