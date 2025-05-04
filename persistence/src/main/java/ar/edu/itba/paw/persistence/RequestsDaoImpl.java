package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.persistenceinterface.RequestsDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.Map;
import java.util.UUID;

@Repository
public class RequestsDaoImpl implements RequestsDao {

    private final SimpleJdbcInsert requestJoin;
    private final JdbcTemplate jdbcTemplate;
    private final DataSource dataSource;

    @Autowired
    public RequestsDaoImpl(final DataSource dataSource) {
        this.dataSource = dataSource;
        jdbcTemplate = new JdbcTemplate(dataSource);
        requestJoin = new SimpleJdbcInsert(dataSource).withTableName("session_requests").usingColumns("u_id", "s_id");;
    }

    @Override
    public void requestJoin(long sessionId, UUID userId) {
        Map<String, Object> values = Map.of("u_id", userId, "s_id", sessionId);
        requestJoin.execute(values);
    }

    @Override
    public void handleRequest(long sessionId, UUID userId) {
        String sql = "DELETE FROM session_requests WHERE s_id = ? AND u_id = ?";
        jdbcTemplate.update(sql, sessionId, userId);
    }
}
