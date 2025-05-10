package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserStats;
import ar.edu.itba.paw.models.UserTennisStats;

import javax.servlet.http.HttpServletRequest;
import java.util.Optional;
import java.util.UUID;

public interface UserService {
    Optional<User> createUser(String username, String password, String firstName, String lastName);

    void verifyUser(UUID requestId);

    void resendVerificationMail(String email);

    Optional<User> findUserById(UUID id);

    Optional<User> findUserByUsername(String username);

    Optional<User> findUserByEmail(String email);

    Optional<User> findGuestByMail(String mail);

    Optional<User> findUserByRequestId(UUID requestId);

    void deleteTokenPasswordChange(UUID requestId);

    boolean isTokenValid(UUID requestId);

    boolean registerGuest(UUID userId, String rawPassword, long sessionId);

    boolean updateUserDetails(UUID id, String password, String firstName, String lastName);

    /** Actualiza sólo los datos personales (sin contraseña). */
    boolean updateUserDetailsWithoutPassword(UUID id, String firstName, String lastName, String language);

    /** Cambia la contraseña. */
    boolean updatePassword(UUID id, String newPassword);

    boolean updatePassword(String password, String repeatPassword, UUID requestId);

    String getLanguage(UUID id);

    void changeUserLocale(String language, HttpServletRequest request);

    Optional<User> createInvitedUser( String email);

    UserStats getFootballStatsByUserId(UUID id);

    UserTennisStats getTennisStatsByUserId(UUID id);

    int getMyTotalSessions(UUID id);

    int getMyTotalEvents(UUID id);

    void createTokenPasswordChange(String email);
}
