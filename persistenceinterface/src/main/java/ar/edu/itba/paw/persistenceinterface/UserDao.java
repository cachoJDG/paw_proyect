package ar.edu.itba.paw.persistenceinterface;

import ar.edu.itba.paw.models.PaginatedResult;
import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.profile.ProfileStats;
import ar.edu.itba.paw.models.VerifyRequestModel;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface UserDao {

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

    Optional<User> create(final String username, final String password, String language, String firstName, String lastName);

    Optional<VerifyRequestModel> createVerificationRequest(final UUID userId);

    Optional<VerifyRequestModel> getVerificationRequest(final UUID requestId);

    boolean deleteVerificationRequest(final UUID requestId);

    boolean verifyUser(final UUID requestId);

    Optional<User> findByEmail(String email);

    Optional<User> createInvitedUser( final String email);

    Optional<User> findById(final UUID id);

    Optional<User> findGuestByMail(String mail);

    boolean registerGuest(UUID userId, String rawPassword);

    boolean updateUserDetails(UUID id, String encode, String firstName, String lastName, String language);

    boolean updateUserDetailsWithoutPassword(UUID id, String firstName, String lastName, String language, Long imageId);

    boolean updatePassword(UUID id, String encode);

    String getLanguage(UUID id);

    String getFirstName(UUID id);

    Optional<ProfileStats> getProfileStatsByUserId(UUID id, Sports sport);

    int getNumberOfSessionsJoined(UUID id);

    int getNumberOfEventsJoined(UUID id);

    List<VerifyRequestModel> getAllMailRequests();

    List<User> getFriends(UUID id, int page, int pageSize);

    List<User> getFriendsInSession(UUID id, long sessionId, int page, int pageSize);
}
