package ar.edu.itba.paw.persistenceinterface;

import ar.edu.itba.paw.models.FootballEventStat;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserStats;
import ar.edu.itba.paw.models.UserTennisStats;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface UserDao {
    Optional<User> create(final String username, final String password, String language);

    Optional<User> createInvitedUser(final String fullName, final String email);

   Optional<User> findById(final UUID id);

    Optional<User> findByUsername(String username);

    boolean updateUserDetails(UUID id, String encode, String firstName, String lastName);

    boolean updateUserDetailsWithoutPassword(UUID id, String firstName, String lastName, String language);

    boolean updatePassword(UUID id, String encode);

    String getLanguage(UUID id);

    UserStats getFootballStatsByUserId(UUID id);

    UserTennisStats getTennisStatsByUserId(UUID id);

    int getMyTotalSessions(UUID id);

    int getMyTotalEvents(UUID id);
}
