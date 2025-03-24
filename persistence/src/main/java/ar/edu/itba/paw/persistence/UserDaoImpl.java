package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;


import javax.sql.DataSource;
import java.util.List;
import java.util.Map;
import java.util.Optional;


@Repository
public class UserDaoImpl implements UserDao {

    private final SimpleJdbcInsert insertUser;
    private final JdbcTemplate jdbcTemplate;
    private static final RowMapper<User> USER_MAPPER = (rs, rowNum) -> new User(rs.getLong("id"), rs.getString("username"));

    @Autowired
    public UserDaoImpl(final DataSource dataSource) {
        jdbcTemplate = new JdbcTemplate(dataSource);
        insertUser = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("users")
                .usingGeneratedKeyColumns("id");
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS users ("
        + "id SERIAL PRIMARY KEY, "
        + "username varchar (100)"
        + ")");
    }

    @Override
    public User create(final String username) {
        Map<String, Object> values = Map.of("username", username);
        Number key = insertUser.executeAndReturnKey(values);
        System.out.println("KEY" + key);
        return new User(key.longValue(), username);
    }




    @Override
    public Optional<User> findById(final long id) {
        return  jdbcTemplate.query("SELECT * FROM users WHERE Id =? ",new Object[] {id}, USER_MAPPER).stream().findFirst();
    }

    public Optional<User> findByUsername(final String username) {
        return jdbcTemplate.query("SELECT * FROM users WHERE username =?",new Object[]{username} ,USER_MAPPER).stream().findFirst();
    }

}
