//package ar.edu.itba.paw.persistence.jdbc;
//
//import ar.edu.itba.paw.models.User;
//import ar.edu.itba.paw.persistenceinterface.RequestsDao;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
//import org.springframework.stereotype.Repository;
//
//import javax.sql.DataSource;
//import java.util.List;
//import java.util.Map;
//import java.util.UUID;
//
//@Repository
//public class RequestsDaoImpl implements RequestsDao {
//
//    private final SimpleJdbcInsert requestJoin;
//    private final JdbcTemplate jdbcTemplate;
//    private final DataSource dataSource;
//
//    @Autowired
//    public RequestsDaoImpl(final DataSource dataSource) {
//        this.dataSource = dataSource;
//        jdbcTemplate = new JdbcTemplate(dataSource);
//        requestJoin = new SimpleJdbcInsert(dataSource).withTableName("session_requests").usingColumns("u_id", "s_id");;
//    }
//
//    @Override
//    public void requestJoin(long sessionId, UUID userId) {
//        Map<String, Object> values = Map.of("u_id", userId, "s_id", sessionId);
//        requestJoin.execute(values);
//    }
//
//    @Override
//    public void cleanUpRequest(long sessionId, UUID userId) {
//        String sql = "DELETE FROM session_requests WHERE s_id = ? AND u_id = ?";
//        jdbcTemplate.update(sql, sessionId, userId);
//    }
//
//    /// TODO nombre de funcion medio raro no me dice que hace
//    @Override
//    public List<User> getRequests(long sessionId) {
//        String sql = "SELECT * FROM user_accounts u WHERE exists(" +
//                "SELECT * FROM session_requests s WHERE s.s_id = ? AND s.u_id = u.u_id)";
//        return jdbcTemplate.query(sql,
//                new Object[] { sessionId }, PersistanceUtils.USER_MAPPER);
//    }
//
//    @Override
//    public Long findRequest(long sessionId, UUID userId) {
//        String sql = "SELECT s_id FROM session_requests WHERE s_id = ? AND u_id = ?";
//        return jdbcTemplate.query(sql, new Object[] { sessionId, userId },(rs,rw)-> rs.getLong("s_id")).stream().findFirst().orElse(null);
//    }
//
//    @Override
//    public List<Long> getUserPendingSessionRequests(UUID uId) {
//        String sql = "SELECT s_id FROM session_requests WHERE u_id = ?";
//        return jdbcTemplate.query(sql, new Object[] { uId }, (rs, rowNum) -> rs.getLong("s_id"));
//    }
//
//    @Override
//    public boolean createInvitation(long sessionId, UUID userId) {
//        String deleteSql = "DELETE FROM session_invitations WHERE s_id = ? AND u_id = ?";
//        String createSql = "INSERT INTO session_invitations (s_id, u_id) VALUES (?, ?)";
//        jdbcTemplate.update(deleteSql, sessionId, userId);
//        return jdbcTemplate.update(createSql, sessionId, userId) > 0;
//    }
//
//    @Override
//    public boolean acceptInvitation(long sessionId, UUID userId) {
//        String sql = "DELETE FROM session_invitations WHERE s_id = ? AND u_id = ?";
//        return jdbcTemplate.update(sql, sessionId, userId) > 0;
//    }
//
//    @Override
//    public boolean deleteInvitation(long sessionId, UUID userId) {
//        String sql = "DELETE FROM session_invitations WHERE s_id = ? AND u_id = ?";
//        return jdbcTemplate.update(sql, sessionId, userId) > 0;
//    }
//}
