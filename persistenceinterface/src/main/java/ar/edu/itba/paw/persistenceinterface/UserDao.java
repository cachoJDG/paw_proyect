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

    boolean registerGuest(UUID userId, String rawPassword);

    Optional<User> updateUserDetailsWithoutPassword(UUID id, String firstName, String lastName, String language, Long imageId);

    boolean updatePassword(UUID id, String encode);

    String getLanguage(UUID id);

    List<VerifyRequestModel> getAllMailRequests();

    Optional<ProfileStats> getProfileStatsByUserId(UUID id, Sports sport);
}
