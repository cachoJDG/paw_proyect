package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Location;
import ar.edu.itba.paw.models.PaginatedResult;
import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.session.*;
import ar.edu.itba.paw.persistenceinterface.SessionDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import javax.persistence.Query;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.*;
import java.util.stream.Collectors;

@Repository
public class SessionDaoJpa implements SessionDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Optional<Session> findSessionById(long sId) {
        return Optional.ofNullable(em.find(Session.class, sId));
    }

    @Override
    public Optional<SessionDetails> findSessionDetailsById(long sId) {
        Session session = em.find(Session.class, sId);
        if (session == null)
            return Optional.empty();
        User creator = session.getCreator();
        return Optional.of(new SessionDetails(session, creator));
    }

    @Override
    public Optional<Session> create(UUID creatorId,
            String description,
            String location,
            Sports sport,
            int maxPlayers,
            String groupName,
            boolean isPrivate) {
        User creator = em.getReference(User.class, creatorId);
        LocalDate now = LocalDate.now();
        Session session = new Session(
                sport, creator, description, location,
                now, maxPlayers, groupName, isPrivate);
        em.persist(session);
        return Optional.of(session);
    }


    @Override
    public int countParticipants(long sessionId) {
        Session session = em.find(Session.class, sessionId);
        return session != null ? session.getParticipants().size() : 0;
    }

    @Override
    public boolean joinSession(UUID userId, long sessionId) {
        Session session = em.find(Session.class, sessionId);
        if (session == null)
            return false;
        User user = em.getReference(User.class, userId);
        boolean added = session.getParticipants().add(user);
        return added;
    }

    @Override
    public boolean isUserJoinedInSession(UUID userId, long sessionId) {
        Session session = em.find(Session.class, sessionId);
        if (session == null)
            return false;
        return session.getParticipants().stream()
                .anyMatch(u -> u.getuId().equals(userId));
    }


    @Override
    public List<Long> getUserSessionsIDs(UUID userId) {
        User user = em.find(User.class, userId);
        if (user == null) {
            return Collections.emptyList();
        }
        return user.getJoinedSessions()
                .stream()
                .map(Session::getsId)
                .collect(Collectors.toList());
    }

    @Override
    public List<User> getSesionParticipants(long sessionId) {
        Session session = em.find(Session.class, sessionId);
        if (session == null)
            return Collections.emptyList();
        return new ArrayList<>(session.getParticipants());
    }

    @Override
    public Optional<User> getSessionCreator(long sessionId) {
        Session session = em.find(Session.class, sessionId);
        return session != null ? Optional.of(session.getCreator()) : Optional.empty();
    }

    @Override
    public Sports getSessionSport(long sessionId) {
        Session session = em.find(Session.class, sessionId);
        return session != null ? session.getSport() : null;
    }

    @Override
    public Integer getSessionMaxPlayers(long sessionId) {
        Session session = em.find(Session.class, sessionId);
        return session != null ? session.getMaxPlayers() : 0;
    }

    // Helper genérico en la misma clase
    private <T extends SessionStats> List<T> getSessionStatsGeneric(long sessionId, Class<T> statsClass) {
        TypedQuery<T> q = em.createQuery(
                "SELECT s FROM " + statsClass.getSimpleName() + " s WHERE s.session.sId = :sid",
                statsClass);
        q.setParameter("sid", sessionId);
        return q.getResultList();
    }

    @Override
    public List<SessionStats> getSessionStats(long sessionId, Sports sport) {
        switch (sport) {
            case FOOTBALL:
                // SessionFootballUserStats es la entidad @Entity sobre la vista
                // sessionfootball_user_stats
                return new ArrayList<>(getSessionStatsGeneric(sessionId, SessionFootballStats.class));
            case TENNIS:
                // SessionTennisUserStats es la entidad @Entity sobre la vista
                // sessiontennis_user_stats
                return new ArrayList<>(getSessionStatsGeneric(sessionId, SessionTennisStats.class));
            default:
                return Collections.emptyList();
        }
    }

    // Todo preguntar pasa lo mismo es una vista generica
    private <T extends SessionStats> List<UserWithSessionStats<T>> getSessionStatsWithUserGeneric(
            long sessionId,
            Class<T> statsClass) {
        // 1) Traer los stats desde la vista mapeada como entidad JPA
        TypedQuery<T> q = em.createQuery(
                "SELECT s FROM " + statsClass.getSimpleName() + " s WHERE s.session.sId = :sid",
                statsClass);
        q.setParameter("sid", sessionId);
        List<T> statsList = q.getResultList();

        // 2) Por cada stat, buscar al User y construir el DTO
        return statsList.stream()
                .map(stat -> {
                    User u = em.find(User.class, stat.getUser().getuId());
                    return new UserWithSessionStats<>(u, stat);
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<UserWithSessionStats<SessionStats>> getSessionStatsWithUser(long sessionId, Sports sport) {
        return switch (sport) {
            case FOOTBALL -> (List) getSessionStatsWithUserGeneric(sessionId, SessionFootballStats.class);
            case TENNIS -> (List) getSessionStatsWithUserGeneric(sessionId, SessionTennisStats.class);
        };
    }

    @Override
    public PaginatedResult<Session> getFilteredSessionsWithPage(
            String location, String groupName, String startDate, String endDate,
            UUID loggedUserId, boolean joinedGroup, boolean myGroup,
            boolean isPrivate, boolean withFriends, Sports sport,
            int page, int pageSize) {

        int currentPage = Math.max(page, 1);
        String sportName = sport != null ? sport.name() : null;

        //Armo la parte común de JOINs, WHERE y parámetros para ambas queries (count e ids paginados)
        QueryParts queryParts = buildWhereClause(location, groupName, startDate, endDate,
                loggedUserId, joinedGroup, myGroup, isPrivate, withFriends, sportName);

        // ---------------------------------------------------------
        // Contar el total de resultados filtrados (sin paginar)
        // ---------------------------------------------------------
        String countSql = "SELECT COUNT(DISTINCT ss.s_id) FROM sport_session ss " +
                queryParts.joins + queryParts.where;

        Query countQuery = em.createNativeQuery(countSql);
        applyParameters(countQuery, queryParts.parameters);

        int totalCount = ((Number) countQuery.getSingleResult()).intValue();

        int totalPages = (int) Math.ceil((double) totalCount / pageSize);

        if (totalCount == 0) {
            return new PaginatedResult<>(Collections.emptyList(), 0, totalPages, pageSize, 1);
        }

        // ---------------------------------------------------------
        // Obtener los IDs paginados con los mismos filtros (en la página solicitada)
        // ---------------------------------------------------------
        int offset = (currentPage - 1) * pageSize;

        String idsSql = "SELECT DISTINCT ss.s_id, ss.group_name FROM sport_session ss " +
                queryParts.joins  + queryParts.where +
                " ORDER BY ss.group_name ASC LIMIT ? OFFSET ?";

        Query idQuery = em.createNativeQuery(idsSql);
        applyParameters(idQuery, queryParts.parameters);

        //Todo definamos un pageSize maximo para evitar que alguien pida un numero gigante y reviente la consulta,
        // o al menos que no permita un pageSize negativo
        idQuery.setParameter(queryParts.parameters.size() + 1, pageSize);
        idQuery.setParameter(queryParts.parameters.size() + 2, offset);

        List<Object[]> rawResults = idQuery.getResultList();

        // Mapeamos a lista de IDs
        List<Long> ids = rawResults.stream()
                .map(row -> ((Number) row[0]).longValue())
                .collect(Collectors.toList());

        // Esto evita el problema N+1
        List<Session> sessions = Collections.emptyList();
        if (!ids.isEmpty()) {
            TypedQuery<Session> sessionQ = em.createQuery(
                    "FROM Session s WHERE s.sId IN :ids ORDER BY s.groupName", Session.class);
            sessionQ.setParameter("ids", ids);
            sessions = sessionQ.getResultList();
        }

        return new PaginatedResult<>(sessions, totalCount, totalPages, pageSize, currentPage);
    }

    @Override
    public void deleteSession(long sessionId) {
        // Remover participantes (ManyToMany)
        Session session = em.find(Session.class, sessionId);
        if (session != null) {
            session.getParticipants().clear();
            em.remove(session);
        }
    }

    @Override
    public void deleteUserFromSession(UUID userId, long sessionId) {
        Session session = em.find(Session.class, sessionId);
        if (session != null) {
            session.getParticipants().removeIf(u -> u.getuId().equals(userId));
        }
    }

    //Todo: Esta seguidilla de ifs va acá o en el service?
    @Override
    public Session updateSession(long sessionId,
                                 String description,
                                 String location,
                                 Integer maxPlayers,
                                 String groupName) {

        Session session = em.find(Session.class, sessionId);

        if (session == null) {
            return null;
        }

        if (description != null) {
            session.setDescription(description);
        }

        if (location != null) {
            session.setLocation(location);
        }

        if (maxPlayers != null) {
            session.setMaxPlayers(maxPlayers);
        }

        if (groupName != null) {
            session.setGroupName(groupName);
        }
        return session;
    }

    @Override
    public List<User> getUserFriendsNotInSessionNorInvited(UUID userId, long sessionId, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        String idSql = "SELECT * FROM user_accounts u " +
                "WHERE u.u_id IN (SELECT f.friend_id FROM friendships f WHERE f.user_id = ?1) " +
                "AND u.u_id NOT IN (SELECT ups.u_id FROM users_per_session ups WHERE ups.s_id = ?2) " +
                "AND u.u_id NOT IN (SELECT i.u_id FROM session_invitations i WHERE i.s_id = ?2) " +
                "ORDER BY u.mail " +
                "LIMIT ?3 OFFSET ?4";
        Query query = em.createNativeQuery(idSql, User.class);
        query.setParameter(1, userId);
        query.setParameter(2, sessionId);
        query.setParameter(3, pageSize);
        query.setParameter(4, offset);

        @SuppressWarnings("unchecked")
        List<User> users = query.getResultList();
        return users;



    }

    // Todo preguntar como hago para sacar la cuenta de las filtradas, mirar la
    // query normal
    // TODO usar native query para contar los resultados
    @Override
    public int countFilteredSessions(String location,
            String groupName,
            String startDate,
            String endDate,
            UUID loggedUserId,
            boolean joinedGroup,
            Sports sport,
            boolean myGroup,
            boolean isPrivate,
            boolean withFriends) {

        String sportS = sport != null ? sport.name() : null;

        StringBuilder jpql = new StringBuilder("SELECT COUNT(DISTINCT s) FROM Session s");
        jpql.append(" LEFT JOIN s.participants p");

        if (withFriends && loggedUserId != null) {
            jpql.append(" JOIN s.participants friendUser");
            jpql.append(" JOIN friendUser.friends f");
        }

        List<String> where = new ArrayList<>();
        Map<String, Object> params = new HashMap<>();

        if (withFriends && loggedUserId != null) {
            where.add("f.uId = :userId");
            params.put("userId", loggedUserId);
        }

        if (location != null && !location.isEmpty()) {
            where.add("s.location = :loc");
            params.put("loc", location);
        }
        if (groupName != null) {
            where.add("LOWER(s.groupName) LIKE :gn");
            params.put("gn", "%" + groupName.toLowerCase() + "%");
        }
        if (loggedUserId != null && myGroup) {
            where.add("s.creator.uId = :uid");
            params.put("uid", loggedUserId);
        }
        if (loggedUserId != null && joinedGroup) {
            where.add("p.uId = :uid");
            params.put("uid", loggedUserId);
        }
        if (sportS != null && !sportS.isEmpty()) {
            where.add("s.sport = :sp");
            params.put("sp", Sports.valueOf(sportS));
        }
        if (isPrivate) {
            where.add("s.isPrivate = true");
        }
        if (!where.isEmpty()) {
            jpql.append(" WHERE ").append(String.join(" AND ", where));
        }
        TypedQuery<Long> q = em.createQuery(jpql.toString(), Long.class);
        params.forEach(q::setParameter);
        return q.getSingleResult().intValue();
    }

    // Todo Preguntar si la paginacion con filtros seria algo asi
    @Override
    public List<Session> getFilteredSessions(String location,
                                             String groupName,
                                             String startDate,
                                             String endDate,
                                             UUID loggedUserId,
                                             boolean joinedGroup,
                                             boolean myGroup,
                                             boolean isPrivate,
                                             boolean withFriends,
                                             Sports sport,
                                             int page,
                                             int pageSize) {

        String sportS = sport != null ? sport.name() : null;

        int currentPage = Math.max(page, 1);
        int offset      = (currentPage - 1) * pageSize;

        // 1) Construir SQL nativo para obtener sólo los IDs paginados
        StringBuilder idSql = new StringBuilder(
                "SELECT DISTINCT ss.s_id, ss.group_name " +
                        "FROM sport_session ss ");
        if (startDate != null || endDate != null) {
            idSql.append("LEFT JOIN event_sport es ON ss.s_id = es.s_id ");
        }
        if (joinedGroup) {
            idSql.append("JOIN users_per_session ups ON ss.s_id = ups.s_id ");
        }
        if (withFriends && loggedUserId != null) {
            idSql.append("JOIN users_per_session ups_friends ON ss.s_id = ups_friends.s_id ");
            idSql.append("JOIN friendships f ON ups_friends.u_id = f.friend_id AND f.user_id = ? ");
        }
        idSql.append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        // Añadir el parámetro para el filtro de amigos si está activado
        if (withFriends && loggedUserId != null) {
            params.add(loggedUserId);
        }
        if (location != null && !location.isEmpty()) {
            idSql.append("AND ss.location = ? ");
            params.add(location);
        }
        if (groupName != null && !groupName.isEmpty()) {
            String esc = groupName.replace("\\", "\\\\")
                    .replace("%", "\\%")
                    .replace("_", "\\_");
            idSql.append("AND LOWER(ss.group_name) LIKE LOWER(?) ");
            params.add("%" + esc + "%");
        }
        if (startDate != null && !startDate.trim().isEmpty()) {
            idSql.append("AND CAST(es.scheduled_at AS date) >= CAST(? AS date) ");
            params.add(startDate.trim());
        }
        if (endDate != null && !endDate.trim().isEmpty()) {
            idSql.append("AND CAST(es.scheduled_at AS date) <= CAST(? AS date) ");
            params.add(endDate.trim());
        }
        if (sportS != null && !sportS.isEmpty()) {
            idSql.append("AND ss.sport = ? ");
            params.add(sportS);
        }
        if (loggedUserId != null) {
            if (myGroup) {
                idSql.append("AND ss.creator_id = ? ");
                params.add(loggedUserId);
            }
            if (joinedGroup) {
                idSql.append("AND ups.u_id = ? ");
                params.add(loggedUserId);
            }
        }
        if (isPrivate) {
            idSql.append("AND ss.is_private = ? ");
            params.add(true);
        }
        idSql.append("ORDER BY ss.group_name ASC ");
        idSql.append("LIMIT ? OFFSET ?");
        params.add(pageSize);
        params.add(offset);

        Query idQuery = em.createNativeQuery(idSql.toString());
        for (int i = 0; i < params.size(); i++) {
            idQuery.setParameter(i + 1, params.get(i));
        }

        @SuppressWarnings("unchecked")
        List<Object[]> rawResults = idQuery.getResultList();
        if (rawResults.isEmpty()) {
            return Collections.emptyList();
        }

        // 2) Extract session IDs (first column) from results
        List<Long> ids = rawResults.stream()
                .map(row -> ((Number) row[0]).longValue())
                .collect(Collectors.toList());

        TypedQuery<Session> sessionQ = em.createQuery(
                "FROM Session s WHERE s.sId IN :ids ORDER BY s.groupName", Session.class);
        sessionQ.setParameter("ids", ids);
        List<Session> sessions = sessionQ.getResultList();

        return sessions;
    }




    private void applyParameters(Query query, List<Object> params) {
        for (int i = 0; i < params.size(); i++) {
            query.setParameter(i + 1, params.get(i));
        }
    }

    //Helper para construir la parte de JOINs, WHERE y parámetros de las queries de filtrado (tanto para contar como para traer paginado)
    // TODO: Podría verse de usar algo similar en otros métodos que necesiten filtros similares

    private static class QueryParts {
        String joins;
        String where;
        List<Object> parameters;

        public QueryParts(String joins, String where, List<Object> parameters) {
            this.joins = joins;
            this.where = where;
            this.parameters = parameters;
        }
    }

    private QueryParts buildWhereClause(String location,
            String groupName,
            String startDate,
            String endDate,
            UUID loggedUserId,
            boolean joinedGroup,
            boolean myGroup,
            boolean isPrivate,
            boolean withFriends,
            String sport) {

        StringBuilder joins = new StringBuilder();
        StringBuilder where = new StringBuilder("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("uuuu-MM-dd")
                .withResolverStyle(ResolverStyle.STRICT);

        //Armo los JOINs necesarios según los filtros
        if (startDate != null || endDate != null) {
            joins.append("LEFT JOIN event_sport es ON ss.s_id = es.s_id ");
        }
        if (joinedGroup && loggedUserId != null) {
            joins.append("JOIN users_per_session ups ON ss.s_id = ups.s_id ");
        }
        if (withFriends && loggedUserId != null) {
            joins.append("JOIN users_per_session ups_friends ON ss.s_id = ups_friends.s_id ");
            joins.append("JOIN friendships f ON ups_friends.u_id = f.friend_id AND f.user_id = ? ");
            params.add(loggedUserId);
        }

        // Armo el WHERE según los filtros
        if (location != null && !location.isEmpty()) {
            where.append("AND ss.location = ? ");
            params.add(location);
        }
        if (groupName != null && !groupName.isEmpty()) {
            String esc = groupName.replace("\\", "\\\\")
                    .replace("%", "\\%")
                    .replace("_", "\\_");
            where.append("AND LOWER(ss.group_name) LIKE LOWER(?) ");
            params.add("%" + esc + "%");
        }
        if (startDate != null && !startDate.trim().isEmpty()) {
            LocalDate startLocal = LocalDate.parse(startDate.trim(), formatter);
            where.append("AND CAST(es.scheduled_at AS date) >= ?");
            params.add(startLocal);
        }
        if (endDate != null && !endDate.trim().isEmpty()) {
            LocalDate endLocal = LocalDate.parse(endDate.trim(), formatter);
            where.append("AND CAST(es.scheduled_at AS date) <= ?");
            params.add(endLocal);
        }
        if (sport != null) {
            where.append("AND ss.sport = ? ");
            params.add(sport);
        }
        if (loggedUserId != null) {
            if (myGroup) {
                where.append("AND ss.creator_id = ? ");
                params.add(loggedUserId);
            }
            if (joinedGroup) {
                where.append("AND ups.u_id = ? ");
                params.add(loggedUserId);
            }
        }
        if (isPrivate) {
            where.append("AND ss.is_private = ? ");
            params.add(true);
        }
        return new QueryParts(joins.toString(), where.toString(), params);
    }

}
