package ar.edu.itba.paw.persistenceinterface;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserStats;
import ar.edu.itba.paw.models.UserTennisStats;

import java.util.Optional;
import java.util.UUID;

public interface UserDao {

    Optional<User> create(final String username, final String password, String language, String firstName, String lastName);

    Optional<User> createInvitedUser( final String email);

    Optional<User> findById(final UUID id);

    Optional<User> findByUsername(String username);

    Optional<User> findGuestByMail(String mail);

    boolean registerGuest(UUID userId, String rawPassword);

    boolean updateUserDetails(UUID id, String encode, String firstName, String lastName);

    boolean updateUserDetailsWithoutPassword(UUID id, String firstName, String lastName, String language);

    boolean updatePassword(UUID id, String encode);

    String getLanguage(UUID id);

    UserStats getFootballStatsByUserId(UUID id);

    UserTennisStats getTennisStatsByUserId(UUID id);

    int getMyTotalSessions(UUID id);

    int getMyTotalEvents(UUID id);
}
