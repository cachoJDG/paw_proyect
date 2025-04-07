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
import java.util.UUID;

@Repository
public class EventsDaoImpl implements EventsDao {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert insertEvent;

    public Optional<Events> createEvents(UUID sessionId, String eventDate, String eventLocation, int maxAttendees, int winner) {
        Map<String, Object> value = Map.of("s_id", sessionId,
                "scheduled_at", eventDate,
                "location", eventLocation,
                "max_participants", maxAttendees,
                "win_team", winner);
        Object keyObj = insertEvent.executeAndReturnKey(value);
        UUID eventId = (UUID) keyObj;
        return Optional.of(new Events(eventId, sessionId, eventDate, eventLocation, maxAttendees, winner));
    }


    @Override
    public Optional<Events> createEvents(UUID sessionId, Timestamp eventDate, String eventLocation, int maxAttendees, int winner) {
        Map<String,Object> values= Map.of(
                "s_id", sessionId,
                "scheduled_at", eventDate,
                "location", eventLocation,
                "max_participants", maxAttendees,
                "win_team", winner
        );
        Object keyObj = insertEvent.executeAndReturnKey(values);
        UUID eventId = (UUID) keyObj;
        return Optional.of(new Events(eventId, sessionId, eventDate.toString(), eventLocation, maxAttendees, winner));
    }

    public List<Events> findEventsBySessionId(UUID s_id) {
        String sql = "SELECT * FROM event_sport WHERE s_id = ?";

        List<Events> events = jdbcTemplate.query(
                sql,
                (ps) -> ps.setObject(1, s_id),
                (rs, rowNum) -> new Events(
                        rs.getObject("ev_id", UUID.class),
                        rs.getObject("s_id", UUID.class),
                        rs.getString("scheduled_at"),
                        rs.getString("location"),
                        rs.getInt("max_participants"),
                        rs.getInt("win_team")
                )
        );

        return events;
    }


    @Autowired
    public EventsDaoImpl(final DataSource dataSource) {
        jdbcTemplate = new JdbcTemplate(dataSource);
        insertEvent = new SimpleJdbcInsert(dataSource).withTableName("event_sport").usingGeneratedKeyColumns("ev_id");

    }
}
