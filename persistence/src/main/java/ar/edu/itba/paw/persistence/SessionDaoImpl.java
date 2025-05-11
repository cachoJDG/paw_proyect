package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.session.*;
import ar.edu.itba.paw.persistence.helper.SportsDatabaseHelper;
import ar.edu.itba.paw.persistenceinterface.SessionDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.time.LocalDate;
import java.util.*;

@Repository
public class SessionDaoImpl implements SessionDao {

    private final SimpleJdbcInsert insertSession;
    private final SimpleJdbcInsert joinSession;
    private final JdbcTemplate jdbcTemplate;

    private static final Logger LOGGER = LoggerFactory.getLogger(SessionDaoImpl.class);

    /// TODO modularizar el mapper
    private static final RowMapper<SessionDetails> SESSION_DETAILS_MAPPER = ((rs,
                                                                              rowNum) -> new SessionDetails(new Session(
                    rs.getObject("creator_id", UUID.class),
                    rs.getString("description"),
                    rs.getString("location"),
                    Sports.valueOf(rs.getString("sport")),
                    rs.getLong("s_id"),
                    LocalDate.parse(rs.getDate("date_created").toString()),
                    rs.getShort("max_participants"),
                    rs.getInt("current_participants"),
                    rs.getString("group_name"),
                    rs.getBoolean("is_private")),
                    new User(rs.getString("mail"), rs.getObject("u_id", UUID.class), rs.getString("password"),
                            rs.getString("firstname"), rs.getString("lastname"),
                            rs.getString("u_language"), rs.getLong("image_id"),rs.getBoolean("is_guest"),rs.getBoolean("is_verified"))));

    private static final RowMapper<UUID> USER_SESSION_MAPPER = (rs, rowNum) -> rs.getObject("u_id", UUID.class);

    private static final RowMapper<Long> SESSION_ID_MAPPER = (rs, rowNum) -> rs.getLong("s_id");


    /// TODO Para mi si no encuentra te tiene que devolver un null, no un 0
    /// funcion repetida
    private int getParticipantCount(long sessionId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users_per_session WHERE s_id = ?",
                new Object[]{sessionId},
                Integer.class);
        return count != null ? count : 0;
    }


  @Override
  public Optional<SessionDetails> findSessionDetailsById(long s_id) {
      return jdbcTemplate.query("SELECT *, (SELECT COUNT(*) FROM users_per_session ups WHERE ups.s_id = sport_session.s_id) AS current_participants " +
              "FROM sport_session join user_accounts ON sport_session.creator_id = user_accounts.u_id WHERE sport_session.s_id = ? ",
              new Object[] {s_id}, SESSION_DETAILS_MAPPER).stream().findFirst();
  }

 @Override
 public Optional<Session> findSessionById(long s_id) {
     return jdbcTemplate.query(
             "SELECT *, (SELECT COUNT(*) FROM users_per_session ups WHERE ups.s_id = sport_session.s_id) AS current_participants " +
             "FROM sport_session WHERE s_id = ?",
             new Object[] {s_id},
             PersistanceUtils.SESSION_MAPPER).stream().findFirst();
 }

    @Override
    public Optional<Session> create(UUID creatorId, String description, String location, Sports sport, int maxPlayers,
            String groupName, boolean isPrivate) {
        Map<String, Object> values = Map.of("creator_id", creatorId,
                "description", description,
                "location", location,
                "sport", sport,
                "max_participants", maxPlayers,
                "current_participants",0,
                "date_created", LocalDate.now(),
                "group_name", groupName,
                "is_private", isPrivate);
        Number key = insertSession.executeAndReturnKey(values);
        return Optional.of(new Session(creatorId,description,location,sport,key.longValue(), LocalDate.now(), maxPlayers,1, groupName,isPrivate));
    }

    @Override
    public List<SessionDetails> getAllSession() {
        return jdbcTemplate.query(
                "SELECT * FROM sport_session JOIN user_accounts ON sport_session.creator_id = user_accounts.u_id",
                SESSION_DETAILS_MAPPER);
    }

    /// TODO Para mi si no encuentra te tiene que devolver un null, no un 0
    /// esta funcion hace lo mismo que la de arriba
    @Override
    public int countParticipants(long sessionId) {
        final String sql = "SELECT COUNT(*) FROM users_per_session WHERE s_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, sessionId);
        return count != null ? count : 0;
    }

    /// TODO yo esto voy a confiar que esta bien pero miremoslo juntos
    @Override
    public int countFilteredSessions(String location,
                                     String groupName,
                                     String startDate,
                                     String endDate,
                                     UUID loggedUserId,
                                     boolean joinedGroup,
                                     String sport,
                                     boolean myGroup,
                                     boolean isPrivate) {

        // 1) Construyo la parte fija del SQL
        StringBuilder query = new StringBuilder(
                "SELECT COUNT(DISTINCT ss.s_id) " +
                        "FROM sport_session ss "
        );

        // 2) Si hay filtro de fechas, necesitamos el JOIN con event_sport
        if ((startDate != null && !startDate.trim().isEmpty()) ||
                (endDate   != null && !endDate.trim().isEmpty())) {
            query.append("LEFT JOIN event_sport es ON ss.s_id = es.s_id ");
        }

        // 3) Si queremos solo sesiones donde el usuario está unido, hago JOIN con users_per_session
        if (joinedGroup) {
            query.append("JOIN users_per_session ups ON ss.s_id = ups.s_id ");
        }

        // 4) Filtros dinámicos
        query.append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (location != null && !location.isEmpty()) {
            query.append("AND ss.location = ? ");
            params.add(location);
        }

        if (groupName != null && !groupName.isEmpty()) {
            // escapamos % y _ para LIKE
            String esc = groupName
                    .replace("\\", "\\\\")
                    .replace("%", "\\%")
                    .replace("_", "\\_");
            query.append("AND LOWER(ss.group_name) LIKE LOWER(?) ");
            params.add("%" + esc + "%");
        }

        if (startDate != null && !startDate.trim().isEmpty()) {
            query.append("AND es.scheduled_at::date >= ?::date ");
            params.add(startDate.trim());
        }

        if (endDate != null && !endDate.trim().isEmpty()) {
            query.append("AND es.scheduled_at::date <= ?::date ");
            params.add(endDate.trim());
        }

        // Filtrar solo mis grupos
        if (myGroup && loggedUserId != null) {
            query.append("AND ss.creator_id = ? ");
            params.add(loggedUserId);
        }

        // Filtrar solo grupos unidos
        if (joinedGroup && loggedUserId != null) {
            query.append("AND ups.u_id = ? ");
            params.add(loggedUserId);
        }

        // Filtro de privacidad
        if (isPrivate) {
            query.append("AND ss.is_private = ? ");
            params.add(true);
        }

        // Filtro por deporte
        if (sport != null && !sport.isEmpty()) {
            query.append("AND ss.sport = ? ");
            params.add(sport);
        }

        // 5) Ejecutar el COUNT
        try {
            Integer count = jdbcTemplate.queryForObject(
                    query.toString(),
                    params.toArray(),
                    Integer.class
            );
            return count != null ? count : 0;
        } catch (Exception e) {
            LOGGER.error("Error counting filtered sessions", e);
            return 0;
        }
    }

    @Override
    public boolean joinSession(UUID userId, long sessionId) {
        Map<String, Object> values = Map.of("u_id", userId, "s_id", sessionId);
        return joinSession.execute(values) != 0;
    }

    @Override
    public boolean isUserJoinedInSession(UUID userId, long sessionId) {
        return jdbcTemplate.query("SELECT * FROM users_per_session WHERE u_id = ? AND s_id = ?",
                new Object[] { userId, sessionId }, USER_SESSION_MAPPER).stream().findFirst().isPresent();
    }


    @Override
    public List<Long> getUserSessionsIDs(UUID userId) {
        return jdbcTemplate.query("SELECT s_id FROM users_per_session WHERE u_id = ?", new Object[] { userId },
                SESSION_ID_MAPPER);
    }

    @Override
    public List<User> getSesionParticipants(long sessionId) {
        return jdbcTemplate.query("SELECT * FROM user_accounts as u WHERE EXISTS (" +
                "SELECT * from users_per_session as s WHERE u.u_id = s.u_id AND s.s_id = ? )",
                new Object[] { sessionId }, PersistanceUtils.USER_MAPPER);
    }

    @Override
    public Optional<User> getSessionCreator(long sessionId) {
        return jdbcTemplate.query("SELECT * FROM user_accounts as u WHERE EXISTS (" +
                "SELECT * from sport_session as s WHERE u.u_id = s.creator_id AND s.s_id = ? )",
                new Object[] { sessionId }, PersistanceUtils.USER_MAPPER).stream().findFirst();
    }

    @Override
    public String getSessionSport(long sessionId) {
        return jdbcTemplate.query("SELECT sport FROM sport_session WHERE s_id = ?",
                new Object[] { sessionId }, (rs, rowNum) -> rs.getString("sport")).stream().findFirst().orElse(null);
    }

    @Override
    public Integer getSessionMaxPlayers(long sessionId) {
        return jdbcTemplate.query("SELECT max_participants FROM sport_session WHERE s_id = ?",
                new Object[] { sessionId }, (rs, rowNum) -> rs.getInt("max_participants")).stream().findFirst().orElse(0);
    }

    @Override
    public List<SessionStats> getSessionStats(long sessionId, Sports sport) {
        SportsDatabaseHelper helper = SportsDatabaseHelper.forSport(sport);
        String tableName = helper.getSessionStatTableName();
        String sql = String.format("SELECT * FROM %s WHERE s_id = ?", tableName);

        return jdbcTemplate.query(sql, new Object[] { sessionId },
                (rs, rowNum) -> helper.getSessionStats().mapRow(rs, rowNum));
    }

    @Override
    public List<UserWithSessionStats<SessionStats>> getSessionStatsWithUser(long sessionId, Sports sport) {
        SportsDatabaseHelper helper = SportsDatabaseHelper.forSport(sport);
        String tableName = helper.getSessionStatTableName();

        String sql = String.format("SELECT * FROM %s as s join user_accounts as u on s.u_id = u.u_id WHERE s.s_id = ?",
                tableName);

        return jdbcTemplate.query(sql, new Object[] { sessionId },
                (rs, rowNum) -> new UserWithSessionStats<SessionStats>(
                        PersistanceUtils.getUserFromRs(rs, rowNum),
                        helper.getSessionStats().mapRow(rs, rowNum)));
    }


    @Override
    public List<SessionStats> getSessionFootballStats(long sessionId) {
        return jdbcTemplate.query("SELECT * FROM sessionfootball_user_stats WHERE s_id = ?", new Object[] { sessionId },
                PersistanceUtils.SESSION_STATS_MAPPER);
    }


    @Override
    public List<UserWithSessionStats<SessionFootballStats>> getSessionFootballStatsWithUser(long sessionId) {
        return jdbcTemplate.query(
                "SELECT * FROM sessionfootball_user_stats as s join user_accounts as u on s.u_id = u.u_id WHERE s_id = ?",
                new Object[] { sessionId }, PersistanceUtils::getSessionFootballStatsWithUser);
    }


    @Override
    public List<SessionStats> getSessionTennisStats(long sessionId) {
        return jdbcTemplate.query("SELECT * FROM sessiontennis_user_stats WHERE s_id = ?", new Object[] { sessionId },
                PersistanceUtils.SESSION_STATS_MAPPER);
    }


    @Override
    public List<UserWithSessionStats<SessionTennisStats>> getSessionTennisStatsWithUser(long sessionId) {
        return jdbcTemplate.query(
                "SELECT * FROM sessiontennis_user_stats as s join user_accounts as u on s.u_id = u.u_id WHERE s_id = ?",
                new Object[] { sessionId }, PersistanceUtils::getSessionTennisStatsWithUser);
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

    /// TODO idem la otra de filtros, confio que esta bien pero despues miremosla juntos
    @Override
    public List<SessionDetails> getFilteredSessions(String location, String groupName, String startDate, String endDate,
            UUID loggedUserId, boolean joinedGroup, boolean myGroup,boolean isPrivate,String sport ,int page, int pageSize) {


        StringBuilder query = new StringBuilder(
                "SELECT DISTINCT ss.*, ua.*, " +
                        "(SELECT COUNT(*) FROM users_per_session ups WHERE ups.s_id = ss.s_id) AS current_participants " +
                        "FROM sport_session ss " +
                        "JOIN user_accounts ua ON ss.creator_id = ua.u_id ");


        // Si hay filtros de fecha, necesitamos incluir un join con event_sport
        if (startDate != null || endDate != null) {
            query.append("LEFT JOIN event_sport es ON ss.s_id = es.s_id ");
        }

        if (Boolean.TRUE.equals(joinedGroup)) {
            query.append("JOIN users_per_session ups ON ss.s_id = ups.s_id ");
        }

        query.append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (location != null && !location.isEmpty()) {
            query.append("AND ss.location = ? ");
            params.add(location);
        }

        if (groupName != null && !groupName.isEmpty()) {
            // Escapar caracteres especiales en la búsqueda LIKE
            String escapedGroupName = groupName
                    .replace("\\", "\\\\")
                    .replace("%", "\\%")
                    .replace("_", "\\_");

            query.append("AND LOWER(ss.group_name) LIKE LOWER(?) ");
            params.add("%" + escapedGroupName + "%");
        }

        // TODO chequear formato fecha (para zafar de CURL)
        if (startDate != null && !startDate.trim().isEmpty()) {
            query.append("AND es.scheduled_at::date >= ?::date ");
            params.add(startDate.trim());
        }

        // TODO chequear formato fecha (para zafar de CURL)
        if (endDate != null && !endDate.trim().isEmpty()) {
            query.append("AND es.scheduled_at::date <= ?::date ");
            params.add(endDate.trim());
        }

        // Filtro por deporte
        if (sport != null && !sport.isEmpty()) {
            query.append("AND ss.sport = ? ");
            params.add(sport);
        }

        // Filtros para grupos propios o unidos
        if (loggedUserId != null) {
            if (myGroup) {
                query.append("AND ss.creator_id = ? ");
                params.add(loggedUserId);
            }

            if (joinedGroup) {
                query.append("AND ups.u_id = ? ");
                params.add(loggedUserId);
            }
        }

        if (isPrivate) {
            query.append("AND ss.is_private = ? ");
            params.add(isPrivate);
        }

        // Orden y paginación
        query.append("ORDER BY ss.group_name ASC ");
        query.append("LIMIT ? OFFSET ?");

        params.add(pageSize);
        params.add(page * pageSize);

        try {
            return jdbcTemplate.query(query.toString(), params.toArray(), SESSION_DETAILS_MAPPER);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    /// TODO si borras la session entera, vas a estar sacandole las estadisticas al perfil
    /// capaz estaria mejor marcar la session como "borrada" en la database
    /// asi no se pierden las estadisticas / historial o lo que sea
    @Override
    public void deleteSession(long sessionId) {
        // Elimino stats de futbol del grupo entero
        final String deleteFootballStats = """
                   DELETE FROM event_futbol_stats
                   WHERE ev_id IN (SELECT ev_id FROM event_sport WHERE s_id = ?)
               """;
        jdbcTemplate.update(deleteFootballStats, sessionId);

        // Lo mismo pero de tenis
        final String deleteTennisStats = """
                   DELETE FROM event_tennis_stats
                   WHERE ev_id IN (SELECT ev_id FROM event_sport WHERE s_id = ?)
               """;
        jdbcTemplate.update(deleteTennisStats, sessionId);

        jdbcTemplate.update("DELETE FROM event_sport WHERE s_id = ?", sessionId);
        jdbcTemplate.update("DELETE FROM users_per_session WHERE s_id = ?", sessionId);

        jdbcTemplate.update("DELETE FROM sport_session WHERE s_id = ?", sessionId);
    }

    /// TODO queremos que si borras a alguien de la session te borre las estadisticas?
    /// no se si deberian quedarse las event_futbol_stats y event_tennis_stats
    @Override
    public void deleteUserFromSession(UUID userId, long sessionId) {
        jdbcTemplate.update("DELETE FROM users_per_session WHERE u_id = ? AND s_id = ?", userId, sessionId);
        jdbcTemplate.update("DELETE FROM event_tennis_stats WHERE ev_id IN (SELECT ev_id FROM event_sport WHERE s_id = ? and finished = false) AND u_id = ?",sessionId,userId);
        jdbcTemplate.update("DELETE FROM event_futbol_stats WHERE ev_id IN (SELECT ev_id FROM event_sport WHERE s_id = ? and finished = false)AND u_id = ?",sessionId,userId);
        jdbcTemplate.update("DELETE FROM session_requests WHERE s_id = ? AND u_id = ?",sessionId,userId);

    }

    @Override
    public void updateSession(long sessionId, String description, String location, int max_players, String groupName) {
        jdbcTemplate.update("UPDATE sport_session SET description = ?, location = ?, max_participants = ?, group_name = ? WHERE s_id = ?",
                description, location, max_players, groupName, sessionId);
    }

}
