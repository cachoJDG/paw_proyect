package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.persistenceinterface.UserDao;
import org.apache.commons.logging.Log;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.PropertyResolver;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.support.KeyHolder;


import javax.sql.DataSource;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;


@Repository
public class UserDaoImpl implements UserDao {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserDaoImpl.class);
    private final SimpleJdbcInsert insertUser;
    private final JdbcTemplate jdbcTemplate;
    private final PropertyResolver propertyResolver;


    @Autowired
    public UserDaoImpl(final DataSource dataSource, PropertyResolver propertyResolver) {
        jdbcTemplate = new JdbcTemplate(dataSource);
        insertUser = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("user_accounts")
                .usingGeneratedKeyColumns("u_id");
        this.propertyResolver = propertyResolver;
    }

    //Should receive all fields (password... y toda la bola)
    @Override
    public Optional<User> create(final String username, final String password, String language) {

        Optional<User> u = findByUsername(username);
        if (u.isPresent()){
            return Optional.empty();
        }
        // Generate UUID in Java code instead of relying on database
        UUID userId = UUID.randomUUID();
        // Include the UUID in the insert values
        Map<String, Object> values = Map.of(
                "mail", username,
                "password", password,
                "u_id", userId.toString(),
                "u_language", language
        );
        // Execute insert with explicit UUID
        insertUser.execute(values);

        // Return the new user with the UUID we generated
        return Optional.of(new User(username, userId, password, null, null, null, null, language, 0));
    }

    @Override
    public Optional<User> createInvitedUser(String name, String email) {
        if (findByUsername(email).isPresent()) {
            return Optional.empty();
        }
        UUID id = UUID.randomUUID();
        // valores mínimos para un invitado
        Map<String,Object> values = Map.of(
                "mail",       email,
                "firstname",   name,
                "password",   "",
                "u_id",       id.toString(),
                "u_language", "en",
                "is_guest",   true
        );
        insertUser.execute(values);



        return Optional.of(new User(
                email,
                id,
                "",
                name,
                null,
                null,
                null,
                "en",
                0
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
        Optional<User> u = jdbcTemplate.query("SELECT * FROM user_accounts WHERE mail = ?",new Object[]{username} ,PersistanceUtils.USER_MAPPER).stream().findFirst();
        return u;
    }

    @Override
    public boolean updateUserDetails(UUID id, String password, String firstName, String lastName, String gender, LocalDate birthDate) {
        String sql = "UPDATE user_accounts SET password = ?, firstname = ?, lastname = ?, gender = ?, birthdate = ? WHERE u_id = ?";

        try {
            jdbcTemplate.update(sql,password, firstName,lastName,gender,birthDate,id);
            return true;
        } catch (Exception e) {
            return false;
        }

    }

    // Update sin password
    @Override
    public boolean updateUserDetailsWithoutPassword(UUID id,
                                     String firstName,
                                     String lastName,
                                     String gender,
                                     String u_language) {

        final String sql =
                "UPDATE user_accounts " +
                        "SET firstname = ?, lastname = ?, gender = ?, u_language = ? " +
                        "WHERE u_id = ?";

        LOGGER.info("Changing details for user {}", id);
            jdbcTemplate.update(sql,
                    firstName,
                    lastName,
                    gender,
                    u_language,
                    id);
            return true;

    }

    @Override
    public boolean updatePassword(UUID id, String password) {
        String sql = "UPDATE user_accounts SET password = ? WHERE u_id = ?";

        try {
            jdbcTemplate.update(sql,password,id);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String getLanguage(UUID id) {
        String sql = "SELECT u_language FROM user_accounts WHERE u_id = ?";
        String userLanguage = jdbcTemplate.queryForObject(sql, new Object[]{id}, String.class);
        return userLanguage;
    }

}
