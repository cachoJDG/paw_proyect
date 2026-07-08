package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.PaginatedResult;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.VerifyRequestModel;
import ar.edu.itba.paw.models.profile.ProfileStats;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserService {
    User createUser(String username, String password, String firstName, String lastName);

    PaginatedResult<User> findUsers(String firstName,
                                    String lastName,
                                    String mail,
                                    UUID userId,
                                    Long joinedInSessionId,
                                    UUID friendsWithUserId,
                                    UUID friendRequestSentByUserId,
                                    UUID friendRequestReceivedByUserId,
                                    Long eventId,
                                    int page, int pageSize);

    User verifyUser(UUID requestId, UUID userId);

    User findUserById(UUID id);

    Optional<User> findByIdOptional(UUID id);


    Optional<VerifyRequestModel> getVerificationRequest(UUID requestId);

    void resendVerificationMail(String email);

    User findUserByUsername(String username);

    Optional<User> findByUsernameOptional(String username);

    User findUserByEmail(String email);

    User findGuestByMail(String mail);

    User findUserByRequestId(UUID requestId);

    void deleteTokenPasswordChange(UUID requestId);

    boolean isTokenValid(UUID requestId);

    void changePasswordWithRequestToken(String password, UUID requestId);

    void registerGuest(UUID userId, String rawPassword, long sessionId);

    void updateUserDetails(UUID id, String password, String firstName, String lastName, String language);

    /**
     * Actualiza sólo los datos personales (sin contraseña).
     */
    void updateUserDetailsWithoutPassword(UUID id, String firstName, String lastName, String language, Long imageId);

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
