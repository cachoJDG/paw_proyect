package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Events;
import ar.edu.itba.paw.persistenceinterface.EventsDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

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
    public Optional<Events> findEventsBySessionId(long s_id) {
        return jdbcTemplate.query("SELECT * FROM event_sport WHERE s_id =? ", new Object[]{s_id}, (rs, rowNum) -> new Events(rs.getLong("ev_id"),
                rs.getLong("s_id"),
                rs.getString("scheduled_at"),
                rs.getString("location"),
                rs.getInt("max_participants"),
                rs.getInt("win_team"))).stream().findFirst();
    }

    @Autowired
    public EventsDaoImpl(final DataSource dataSource) {
        jdbcTemplate = new JdbcTemplate(dataSource);
        insertEvent = new SimpleJdbcInsert(dataSource).withTableName("event_sport").usingGeneratedKeyColumns("ev_id");

    }
}
