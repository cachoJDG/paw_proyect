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


@Repository
public class UserDaoImpl implements UserDao {

    private final SimpleJdbcInsert insertUser;
    private final JdbcTemplate jdbcTemplate;
    private static final RowMapper<User> USER_MAPPER = (rs, rowNum) ->
            new User(rs.getString("mail"), rs.getLong("u_id"), rs.getString("password"),
                    rs.getString("firstname"), rs.getString("lastname"), rs.getDate("birthdate"), rs.getString("gender"),
                    rs.getString("u_language"), rs.getLong("image_id"));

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
        Number key = insertUser.executeAndReturnKey(values);
        System.out.println("KEY" + key);
        return Optional.of(new User( username, key.longValue(), null, null, null, null, null, null, 0));
    }




    @Override
    public Optional<User> findById(final long id) {
        return jdbcTemplate.query("SELECT * FROM user_accounts WHERE u_id =? ",new Object[] {id}, USER_MAPPER).stream().findFirst();
    }

    @Override
    public Optional<User> findByUsername(final String username) {
        return jdbcTemplate.query("SELECT * FROM user_accounts WHERE mail =?",new Object[]{username} ,USER_MAPPER).stream().findFirst();
    }

}
