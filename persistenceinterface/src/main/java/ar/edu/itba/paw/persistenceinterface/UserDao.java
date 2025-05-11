package ar.edu.itba.paw.persistenceinterface;

import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.profile.ProfileFootballStats;
import ar.edu.itba.paw.models.profile.ProfileStats;
import ar.edu.itba.paw.models.profile.ProfileTennisStats;
import ar.edu.itba.paw.models.VerifyRequestModel;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserDao {

    Optional<User> create(final String username, final String password, String language, String firstName, String lastName);

    VerifyRequestModel createVerificationRequest(final UUID userId);

    Optional<VerifyRequestModel> getVerificationRequest(final UUID requestId);

    void deleteVerificationRequest(final UUID requestId);

    void verifyUser(final UUID requestId);

    Optional<User> findByEmail(String email);

    Optional<User> createInvitedUser( final String email);

    Optional<User> findById(final UUID id);

    Optional<User> findByUsername(String username);

    Optional<User> findGuestByMail(String mail);

    boolean registerGuest(UUID userId, String rawPassword);

    boolean updateUserDetails(UUID id, String encode, String firstName, String lastName);

    boolean updateUserDetailsWithoutPassword(UUID id, String firstName, String lastName, String language);

    boolean updatePassword(UUID id, String encode);

    String getLanguage(UUID id);


    Optional<ProfileStats> getProfileStatsByUserId(UUID id, Sports sport);

    @Deprecated
    Optional<ProfileFootballStats> getFootballStatsByUserId(UUID id);

    @Deprecated
    Optional<ProfileTennisStats> getTennisStatsByUserId(UUID id);

    int getMyTotalSessions(UUID id);

    int getMyTotalEvents(UUID id);

    List<VerifyRequestModel> getAllMailRequests();
}
