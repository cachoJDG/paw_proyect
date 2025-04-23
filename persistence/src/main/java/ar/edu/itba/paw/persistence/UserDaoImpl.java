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
    public Optional<User> create(final String username, final String password) {
        Map<String, Object> values = Map.of("mail", username,"password", password);
        Optional<User> u = findByUsername(username);
        if(u.isPresent()){
            return Optional.empty();
        }

        KeyHolder keyHolder = insertUser.executeAndReturnKeyHolder(values);

        // Extraemos la clave generada desde el mapa de claves
        UUID uuidKey = (UUID) keyHolder.getKeys().get("u_id");

        return Optional.of(new User(username, uuidKey, password, null, null, null, null, null, 0, false));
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

    @Override
    public Optional<User> createAnonymous(String firstName, String lastName) {
        // Se me estarian duplicando todos los juanes por ejemplo

        Map<String, Object> values = Map.of(
                "firstname", firstName,
                "lastname", lastName,
                "is_anonymous", "true"
        );

        KeyHolder keyHolder = insertUser.executeAndReturnKeyHolder(values);

        UUID uuidKey = (UUID) keyHolder.getKeys().get("u_id");

        return Optional.of(new User(
                null,             // mail
                uuidKey,          // u_id
                null,             // password
                firstName,
                lastName,
                null,             // gender
                null,             // language
                null,             // birthdate
                0,             // image_id TODO Preguntar que deberia pasarle
                true              // is_anonymous
        ));
    }


}
