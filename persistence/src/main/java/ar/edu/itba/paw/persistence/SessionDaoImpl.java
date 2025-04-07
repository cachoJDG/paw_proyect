package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Session;
import ar.edu.itba.paw.models.SessionDetails;
import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.persistenceinterface.SessionDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

@Repository
public class SessionDaoImpl implements SessionDao {

    private final SimpleJdbcInsert insertSession;
    private final SimpleJdbcInsert joinSession;
    private final JdbcTemplate jdbcTemplate;


    private static final RowMapper<SessionDetails> SESSION_DETAILS_MAPPER
        = ((rs, rowNum) -> new SessionDetails(new Session(
            rs.getObject("creator_id", UUID.class),
            rs.getString("description"),
            rs.getString("location"),
            Sports.valueOf(rs.getString("sport")),
            rs.getObject("s_id", UUID.class),
            LocalDate.parse(rs.getDate("date_created").toString()),
            rs.getShort("max_participants")),
            new User(rs.getString("mail"), rs.getObject("u_id", UUID.class), rs.getString("password"), rs.getString("firstname"), rs.getString("lastname"), rs.getDate("birthdate"), rs.getString("gender"), rs.getString("u_language"), rs.getObject("image_id", UUID.class))));

    private static final RowMapper<UUID> USER_SESSION_MAPPER =
            (rs, rowNum) -> rs.getObject("u_id", UUID.class);

    private static final RowMapper<UUID> SESSION_ID_MAPPER =
            (rs, rowNum) -> rs.getObject("s_id", UUID.class);


    @Override
    public Optional<SessionDetails> findSessionDetailsById(UUID s_id) {
        return jdbcTemplate.query("SELECT * FROM sport_session join user_accounts ON sport_session.creator_id = user_accounts.u_id WHERE s_id =? ",new Object[] {s_id}, SESSION_DETAILS_MAPPER).stream().findFirst();
    }

    @Override
    public Optional<Session> findSessionById(UUID s_id) {
        return jdbcTemplate.query("SELECT * FROM sport_session WHERE s_id =? ",new Object[] {s_id}, PersistanceUtils.SESSION_MAPPER).stream().findFirst();
    }

    @Override
    public Optional<Session> create(UUID creatorId, String description, String location, Sports sport,  short maxPlayers) {
        Map<String, Object> values = Map.of("creator_id", creatorId,
                "description", description,
                "location", location,
                "sport", sport,
                "max_participants", maxPlayers,
                "date_created", LocalDate.now());
        Object keyObj = insertSession.executeAndReturnKey(values);
        UUID sessionId = (UUID) keyObj;  // ✅ Cast correcto
        return Optional.of(new Session(creatorId,description,location,sport,sessionId, LocalDate.now(), maxPlayers));
    }

    @Override
    public List<SessionDetails> getAllSession() {
        return jdbcTemplate.query("SELECT * FROM sport_session JOIN user_accounts ON sport_session.creator_id = user_accounts.u_id", SESSION_DETAILS_MAPPER);
    }

    @Override
    public boolean joinSession(UUID userId, UUID sessionId) {
        Map<String, Object> values = Map.of("u_id", userId,
                "s_id", sessionId);
        return joinSession.execute(values) != 0;
    }

    @Override
    public boolean isUserJoinedInSession(UUID userId, UUID sessionId) {
        return jdbcTemplate.query("SELECT * FROM users_per_session WHERE u_id = ? AND s_id = ?", new Object[]{userId, sessionId}, USER_SESSION_MAPPER).stream().findFirst().isPresent();
    }

    //Not that sure how mapper works
    @Override
    public List<UUID> getUserSessionsIDs(UUID userId) {
        return jdbcTemplate.query("SELECT s_id FROM users_per_session WHERE u_id = ?", new Object[]{userId}, SESSION_ID_MAPPER);
    }

    @Override
    public List<User> getSesionParticipants(UUID sessionId) {
        return jdbcTemplate.query("SELECT * FROM user_accounts as u WHERE EXISTS (" +
                "SELECT * from users_per_session as s WHERE u.u_id = s.u_id AND s.s_id = ? )",new Object[]{sessionId}, PersistanceUtils.USER_MAPPER);
    }

    @Override
    public User getSessionCreator(UUID sessionId) {
        return jdbcTemplate.query("SELECT * FROM user_accounts as u WHERE EXISTS (" +
                "SELECT * from sport_session as s WHERE u.u_id = s.creator_id AND s.s_id = ? )",new Object[]{sessionId}, PersistanceUtils.USER_MAPPER).stream().findFirst().orElse(null);
    }

    @Autowired
    public SessionDaoImpl(final DataSource dataSource) {
        jdbcTemplate = new JdbcTemplate(dataSource);
        insertSession = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("sport_session")
                .usingGeneratedKeyColumns("s_id");

        joinSession = new SimpleJdbcInsert(jdbcTemplate);
        joinSession.withTableName("users_per_session")
                .usingColumns("u_id", "s_id");

    }

}
