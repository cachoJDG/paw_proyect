package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.FootballEventStat;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserStats;
import ar.edu.itba.paw.models.UserTennisStats;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface UserService {
    Optional<User> createUser(String username, String password, String firstName, String lastName);

    Optional<User> findUserById(UUID id);

    Optional<User> findUserByUsername(String username);

    Optional<User> findGuestByMail(String mail);

    User registerGuest(UUID userId, String rawPassword);


    boolean updateUserDetails(UUID id, String password, String firstName, String lastName);

    /** Actualiza sólo los datos personales (sin contraseña). */
    boolean updateUserDetailsWithoutPassword(UUID id, String firstName, String lastName, String language);

    /** Cambia la contraseña. */
    boolean updatePassword(UUID id, String newPassword);

    String getLanguage(UUID id);

    Optional<User> createInvitedUser( String email);

    UserStats getFootballStatsByUserId(UUID id);

    UserTennisStats getTennisStatsByUserId(UUID id);

    int getMyTotalSessions(UUID id);

    int getMyTotalEvents(UUID id);
}
