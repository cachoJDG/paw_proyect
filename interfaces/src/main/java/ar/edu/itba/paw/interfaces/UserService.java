package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.PaginatedResult;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.profile.ProfileStats;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserService {
    void createUser(String username, String password, String firstName, String lastName);

    PaginatedResult<User> findUsers(String firstName,
                                    String lastName,
                                    String mail,
                                    UUID userId,
                                    Long joinedInSessionId,
                                    UUID friendsWithUserId,
                                    int page, int pageSize);

    User verifyUser(UUID requestId);

    User findUserById(UUID id);

    Optional<User> findByIdOptional(UUID id);

    void resendVerificationMail(String email);

    User findUserByUsername(String username);

    Optional<User> findByUsernameOptional(String username);

    User findUserByEmail(String email);

    User findGuestByMail(String mail);

    User findUserByRequestId(UUID requestId);

    void deleteTokenPasswordChange(UUID requestId);

    boolean isTokenValid(UUID requestId);

    boolean isTokenAndPasswordValid(String password, String repeatPassword, UUID requestId);

    void registerGuest(UUID userId, String rawPassword, long sessionId);

    void updateUserDetails(UUID id, String password, String firstName, String lastName, String language);

    /**
     * Actualiza sólo los datos personales (sin contraseña).
     */
    void updateUserDetailsWithoutPassword(UUID id, String firstName, String lastName, String language);

    /**
     * Cambia la contraseña.
     */
    void updatePasswordOLD(UUID id, String newPassword);

    boolean updatePasswordOLD(String password, String repeatPassword, UUID requestId);

    String getLanguage(UUID id);

    User createInvitedUser(String email);

    Optional<ProfileStats> getFootballStatsByUserId(UUID id);

    Optional<ProfileStats> getTennisStatsByUserId(UUID id);

    int getNumberOfSessionsJoined(UUID id);

    int getNumberOfEventsJoined(UUID id);

    void createTokenPasswordChange(String email);

    List<User> getFriends(UUID id, int page, int pageSize);

    boolean isProfileOwner(UUID profileId, UUID loggedUserId);

    boolean updatePasswordWithCheck(UUID id, String password, String oldPassword);

    //boolean updatePassword(UUID optLoggedId, UUID id, String oldPassword, String password, String email);
}
