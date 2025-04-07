package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.persistenceinterface.UserDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;


import javax.sql.DataSource;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;


@Repository
public class UserDaoImpl implements UserDao {

    private final SimpleJdbcInsert insertUser;
    private final JdbcTemplate jdbcTemplate;


    @Autowired
    public UserDaoImpl(final DataSource dataSource) {
        jdbcTemplate = new JdbcTemplate(dataSource);
        insertUser = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("user_accounts")
                .usingGeneratedKeyColumns("u_id");
    }

    //Should receive all fields (password... y toda la bola)
    @Override
    public Optional<User> create(final String username) {
        Map<String, Object> values = Map.of("mail", username);
        Object keyObj = insertUser.executeAndReturnKey(values);

        UUID uuidKey = (UUID) keyObj;  // casteás correctamente a UUID

        System.out.println("UUID: " + uuidKey);

        return Optional.of(new User(username, uuidKey, null, null, null, null, null, null, null));
    }




    @Override
    public Optional<User> findById(final UUID id) {
        return jdbcTemplate.query("SELECT * FROM user_accounts WHERE u_id =? ",new Object[] {id}, PersistanceUtils.USER_MAPPER).stream().findFirst();
    }

    @Override
    public Optional<User> findByUsername(final String username) {
        return jdbcTemplate.query("SELECT * FROM user_accounts WHERE mail =?",new Object[]{username} ,PersistanceUtils.USER_MAPPER).stream().findFirst();
    }

}
