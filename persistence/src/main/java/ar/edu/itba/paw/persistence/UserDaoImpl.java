package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.event.EventStat;
import ar.edu.itba.paw.models.event.UserWithEventStats;
import ar.edu.itba.paw.models.profile.ProfileFootballStats;
import ar.edu.itba.paw.models.profile.ProfileStats;
import ar.edu.itba.paw.models.profile.ProfileTennisStats;
import ar.edu.itba.paw.models.VerifyRequestModel;
import ar.edu.itba.paw.persistence.helper.SportsDatabaseHelper;
import ar.edu.itba.paw.persistenceinterface.UserDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;


import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;


@Repository
public class UserDaoImpl implements UserDao {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserDaoImpl.class);
    private final SimpleJdbcInsert insertUser;
    private final SimpleJdbcInsert insertMailVerificationRequest;
    private final JdbcTemplate jdbcTemplate;



    @Autowired
    public UserDaoImpl(final DataSource dataSource) {
        jdbcTemplate = new JdbcTemplate(dataSource);
        insertUser = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("user_accounts");
                //.usingGeneratedKeyColumns("u_id");

        insertMailVerificationRequest = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("mail_verification_requests");

                //.usingColumns("u_id", "expires_at");


    }

    //Should receive all fields (password... y toda la bola)
    @Override
    public Optional<User> create(final String username, final String password, String language, String firstName, String lastName) {

        // Generate UUID in Java code instead of relying on database
        UUID userId = UUID.randomUUID();
        // Include the UUID in the insert values
        Map<String, Object> values = Map.of(
                "mail", username,
                "password", password,
                "u_id", userId.toString(),
                "u_language", language,
                "firstname", firstName,
                "lastname", lastName,
                "is_guest", false,
                "is_verified", false
        );
        // Execute insert with explicit UUID
        LOGGER.info("Inserting user {}", username);
        insertUser.execute(values);

        // Return the new user with the UUID we generated
        return Optional.of(new User(username, userId, password, firstName, lastName, language, 0,false,false));
    }

    @Override
    public VerifyRequestModel createVerificationRequest(UUID userId) {
        jdbcTemplate.update("DELETE FROM mail_verification_requests WHERE u_id = ?", userId);

        UUID verificationRequestId = UUID.randomUUID();
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(10);

        insertMailVerificationRequest.execute(Map.of(
                "u_id", userId.toString(),
                "expires_at", expiresAt,
                "verification_code", verificationRequestId.toString()
        ));
        return new VerifyRequestModel(verificationRequestId, userId,expiresAt.toString());
    }



    @Override
    public Optional<VerifyRequestModel> getVerificationRequest(UUID requestId) {
        String sql = "SELECT * FROM mail_verification_requests WHERE verification_code = ?";
        return jdbcTemplate.query(sql,new Object[]{requestId},
                (rs,rw) -> {
                return new VerifyRequestModel(rs.getObject("verification_code", UUID.class),
                        rs.getObject("u_id", UUID.class),
                        rs.getString("expires_at")
                        );
                }).stream().findFirst();
    }

    @Override
    public void deleteVerificationRequest(UUID requestId) {
        String sql = "DELETE FROM mail_verification_requests WHERE verification_code = ?";
        jdbcTemplate.update(sql, requestId);
    }

    @Override
    public void verifyUser(UUID requestId) {
        String sql = "UPDATE user_accounts SET is_verified = true WHERE u_id = (" +
                "SELECT u_id FROM mail_verification_requests WHERE verification_code = ?)";
        jdbcTemplate.update(sql, requestId);
    }
    @Override
    public Optional<User> findByEmail(String email) {
        String sql = "SELECT * FROM user_accounts WHERE mail = ?";
        return jdbcTemplate.query(sql, new Object[]{email}, PersistanceUtils.USER_MAPPER).stream().findFirst();
    }

    /// yo aca le estoy poniendo el is_verified en true xq se supone que te mandaron
    /// un mail y vas a registrar el usuario desde ese mail. asi que ya deberias estar verified
    @Override
    public Optional<User> createInvitedUser( String email) {
        if (findByUsername(email).isPresent()) {
            return Optional.empty();
        }
        UUID id = UUID.randomUUID();
        // valores mínimos para un invitado
        Map<String,Object> values = Map.of(
                "mail",       email,
                "password",   "",
                "u_id",       id.toString(),
                "u_language", "en",
                "is_guest",   true,
                "is_verified", true
        );
        insertUser.execute(values);




        return Optional.of(new User(
                email,
                id,
                "",
                email,
                null,
                "en",
                0,
                true,
                true
        ));
    }

    @Override
    public Optional<User> findById(final UUID id) {
        return jdbcTemplate.query(
                "SELECT * FROM user_accounts WHERE u_id = ?",
                ps -> ps.setObject(1, id),
                PersistanceUtils.USER_MAPPER
        ).stream().findFirst();    }

    @Override
    public Optional<User> findByUsername(final String username) {
        return jdbcTemplate.query("SELECT * FROM user_accounts WHERE mail = ?",new Object[]{username} ,PersistanceUtils.USER_MAPPER).stream().findFirst();
    }

    @Override
    public Optional<User> findGuestByMail(String mail) {
        return jdbcTemplate.query("SELECT * FROM user_accounts WHERE mail = ? AND is_guest = true",new Object[]{mail} ,PersistanceUtils.USER_MAPPER).stream().findFirst();
    }

    @Override
    public boolean registerGuest(UUID userId, String hashedPassword) {
        final String sql = "UPDATE user_accounts SET password = ?, is_guest = false WHERE u_id = ?";
        return jdbcTemplate.update(sql, hashedPassword, userId) == 1;
    }

    @Override
    public boolean updateUserDetails(UUID id, String password, String firstName, String lastName) {
        String sql = "UPDATE user_accounts SET password = ?, firstname = ?, lastname = ? WHERE u_id = ?";
        return jdbcTemplate.update(sql,password, firstName,lastName,id) == 1;
    }

    // Update sin password
    @Override
    public boolean updateUserDetailsWithoutPassword(UUID id,
                                                 String firstName,
                                                 String lastName,
                                                 String uLanguage) {

        final String sql =
                "UPDATE user_accounts " +
                        "SET firstname = ?, lastname = ?, u_language = ? " +
                        "WHERE u_id = ?";

        LOGGER.info("Changing details for user {}", id);


        return jdbcTemplate.update(sql,
                firstName,
                lastName,
                uLanguage,
                id) == 1;

    }

    @Override
    public boolean updatePassword(UUID id, String password) {
        String sql = "UPDATE user_accounts SET password = ? WHERE u_id = ?";
            return jdbcTemplate.update(sql,password,id) > 0;
    }

    public String getLanguage(UUID id) {
        String sql = "SELECT u_language FROM user_accounts WHERE u_id = ?";
        return jdbcTemplate.queryForObject(sql, new Object[]{id}, String.class);
    }

    @Override
    public Optional<ProfileStats> getProfileStatsByUserId(UUID id, Sports sport) {
        SportsDatabaseHelper helper = SportsDatabaseHelper.forSport(sport);
        String sql =String.format("SELECT * FROM %s WHERE u_id = ?",helper.getProfileStatsTableName());
        return jdbcTemplate.query(sql,
                ps -> ps.setObject(1, id),
                (rs, rowNum) -> helper.getProfileStats().mapRow(rs, rowNum)).stream().findFirst();

    }

    /// TODO hacer generico y que devuelva optional
    @Override
    public Optional<ProfileFootballStats> getFootballStatsByUserId(UUID id){
        String sql = "SELECT * " +
                "FROM user_futbol_stats " +
                "WHERE u_id = ?";
        try {
            return Optional.ofNullable(jdbcTemplate.queryForObject(sql, new Object[]{id}, PersistanceUtils.FOOTBALL_STAT_ROW_MAPPER));
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    /// TODO hacer generico y que devuelva optional
    @Override
    public Optional<ProfileTennisStats> getTennisStatsByUserId(UUID id) {
        String sql = "SELECT * FROM user_tennis_stats WHERE u_id = ?";
        try {
            return Optional.ofNullable(jdbcTemplate.queryForObject(sql, new Object[]{id}, PersistanceUtils.TENNIS_STAT_ROW_MAPPER));
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    /// TODO te puede tirar nullPointer. yo personalmente prefiero que la funcion
    /// devuelva Integer y chequear si es null
    @Override
    public int getMyTotalSessions(UUID id) {
        String sql = "SELECT COUNT(*) FROM users_per_session WHERE u_id = ?";
        return jdbcTemplate.queryForObject(sql, new Object[]{id}, Integer.class);
    }

    /// TODO nombre de la funcion no se me hace muy claro que devuelve int.
    @Override
    public int getMyTotalEvents(UUID id) {
        String sql = "SELECT COUNT(*) FROM (" +
                "SELECT ev_id FROM event_tennis_stats WHERE u_id = ? " +
                "UNION " +
                "SELECT ev_id FROM event_futbol_stats WHERE u_id = ?" +
                ") AS total_events";

        return jdbcTemplate.queryForObject(sql, new Object[]{id, id}, Integer.class);
    }

    @Override
    public List<VerifyRequestModel> getAllMailRequests() {
        String sql = "SELECT * FROM mail_verification_requests";
        return jdbcTemplate.query(sql,
                (rs,rw) -> {
                    return new VerifyRequestModel(rs.getObject("verification_code", UUID.class),
                            rs.getObject("u_id", UUID.class),
                            rs.getString("expires_at")
                    );
                });
    }
}
