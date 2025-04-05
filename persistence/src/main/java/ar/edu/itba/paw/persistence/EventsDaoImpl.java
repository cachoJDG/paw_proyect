package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Events;
import ar.edu.itba.paw.persistenceinterface.EventsDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.sql.Timestamp;
import java.util.Map;
import java.util.Optional;
import java.util.List;

@Repository
public class EventsDaoImpl implements EventsDao {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert insertEvent;

    public Optional<Events> createEvents(long sessionId, String eventDate, String eventLocation, int maxAttendees, int winner) {
        Map<String, Object> value = Map.of("s_id", sessionId,
                "scheduled_at", eventDate,
                "location", eventLocation,
                "max_participants", maxAttendees,
                "win_team", winner);
        Number key= insertEvent.executeAndReturnKey(value);
        return Optional.of(new Events(key.longValue(), sessionId, eventDate, eventLocation, maxAttendees, winner));
    }


    @Override
    public Optional<Events> createEvents(long sessionId, Timestamp eventDate, String eventLocation, int maxAttendees, int winner) {
        Map<String,Object> values= Map.of(
                "s_id", sessionId,
                "scheduled_at", eventDate,
                "location", eventLocation,
                "max_participants", maxAttendees,
                "win_team", winner
        );
        Number key= insertEvent.executeAndReturnKey(values);
        return Optional.of(new Events(key.longValue(), sessionId, eventDate.toString(), eventLocation, maxAttendees, winner));
    }

    public List<Events> findEventsBySessionId(long s_id) {
        String sql = "SELECT * FROM event_sport WHERE s_id = ?";

        List<Events> events = jdbcTemplate.query(
                sql,
                (ps) -> ps.setLong(1, s_id),
                (rs, rowNum) -> new Events(
                        rs.getLong("ev_id"),
                        rs.getLong("s_id"),
                        rs.getString("scheduled_at"),
                        rs.getString("location"),
                        rs.getInt("max_participants"),
                        rs.getInt("win_team")
                )
        );

        return events;
    }
//VOY A TENER Q CAMBIAR ESTO Y HACER UN ENUM DONDE LEA EL description DE LA TABLA DE SESIONES Y ELIJA LA TABLA PARA HACER EL QUERY
    @Override
    public boolean isInEvent(long eventId, long userId) {
        String sql = "SELECT * FROM event_futbol_stats WHERE ev_id = ? AND u_id = ?";
        List<Events> events = jdbcTemplate.query(
                sql,
                (ps) -> {
                    ps.setLong(1, eventId);
                    ps.setLong(2, userId);
                },
                (rs, rowNum) -> new Events(
                        rs.getLong("ev_id"),
                        rs.getLong("s_id"),
                        rs.getString("scheduled_at"),
                        rs.getString("location"),
                        rs.getInt("max_participants"),
                        rs.getInt("win_team")
                )
        );

        return !events.isEmpty();
    }


    @Autowired
    public EventsDaoImpl(final DataSource dataSource) {
        jdbcTemplate = new JdbcTemplate(dataSource);
        insertEvent = new SimpleJdbcInsert(dataSource).withTableName("event_sport").usingGeneratedKeyColumns("ev_id");

    }
}
