package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.PaginatedResult;
import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.session.*;
import ar.edu.itba.paw.persistence.query.QueryParts;
import ar.edu.itba.paw.persistenceinterface.SessionDao;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import javax.persistence.Query;
import java.time.LocalDate;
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
        return session != null ? session.getCurrentPlayers(): 0;
    }

    @Override
    public Participation joinSession(UUID userId, long sessionId) {
        Session session = em.find(Session.class, sessionId);
        if (session == null)
            return null;
        User user = em.getReference(User.class, userId);

        Optional<Participation> existing = session.getParticipations().stream()
                .filter(p -> p.getUser().getuId().equals(userId))
                .findFirst();

        if (existing.isPresent()) {
            Participation participation = existing.get();
            participation.setStatus(ParticipationStatus.ACCEPTED);
            return participation;
        }

        Participation participation = new Participation(session, user, ParticipationStatus.ACCEPTED);

        boolean added = session.getParticipations().add(participation);
        if (added) {
            em.persist(participation);
            return participation;
        }
        return null;
    }

    @Override
    public boolean isUserJoinedInSession(UUID userId, long sessionId) {
        Session session = em.find(Session.class, sessionId);
        if (session == null)
            return false;
        return session.getParticipations().stream()
                .anyMatch(p -> p.getUser().getuId().equals(userId) && p.getStatus() == ParticipationStatus.ACCEPTED);
    }



    @Override
    public List<User> getSesionParticipants(long sessionId) {
        Session session = em.find(Session.class, sessionId);
        if (session == null)
            return Collections.emptyList();
        return session.getParticipations().stream().map(Participation::getUser).collect(Collectors.toList());
    }

    @Override
    public List<Participation> getSessionParticipations(long sessionId, String status){
        Session session = em.find(Session.class, sessionId);
        if (session == null){
            return Collections.emptyList();
        }
        return session.getParticipations().stream()
                .filter(p -> p.getStatus().name().equalsIgnoreCase(status))
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Participation> getSessionParticipation(long sessionId, UUID userId){
        Session session = em.find(Session.class, sessionId);
        if (session == null){
            return Optional.empty();
        }
        return session.getParticipations().stream()
                .filter(p -> p.getUser().getuId().equals(userId))
                .findFirst();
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




    private <T extends SessionStats> List<UserWithSessionStats<T>> getSessionStatsWithUserGeneric(
            long sessionId,
            Class<T> statsClass) {

        TypedQuery<T> q = em.createQuery(
                "SELECT s FROM " + statsClass.getSimpleName() + " s WHERE s.session.sId = :sid",
                statsClass);
        q.setParameter("sid", sessionId);
        List<T> statsList = q.getResultList();


        return statsList.stream()
                .map(stat -> {
                    User u = em.find(User.class, stat.getUser().getuId());
                    return new UserWithSessionStats<>(u, stat);
                })
                .collect(Collectors.toList());
    }



    @Override
    public PaginatedResult<Session> getFilteredSessionsWithPage(
            String location, String groupName, String startDate, String endDate,
            UUID loggedUserId, UUID joinedBy, UUID ownedBy,UUID withRequestsFrom,UUID withInvitationsTo,
            boolean isPrivate, UUID friendsOf, Sports sport,
            int page, int pageSize) {

        int currentPage = Math.max(page, 1);
        String sportName = sport != null ? sport.name() : null;

        QueryParts queryParts = new SessionQueryParts(location, groupName, startDate, endDate, loggedUserId, joinedBy, ownedBy, withRequestsFrom,withInvitationsTo,isPrivate, friendsOf, sportName);

        String countSql = "SELECT COUNT(DISTINCT ss.s_id) FROM sport_session ss " +
                queryParts.getJoins() + queryParts.getWhere();

        Query countQuery = em.createNativeQuery(countSql);
        queryParts.applyParameters(countQuery, queryParts.getParameters());

        int totalCount = ((Number) countQuery.getSingleResult()).intValue();

        int totalPages = (int) Math.ceil((double) totalCount / pageSize);

        if (totalCount == 0) {
            return new PaginatedResult<>(Collections.emptyList(), 0, totalPages, pageSize, 1);
        }

        int offset = (currentPage - 1) * pageSize;

        String idsSql = "SELECT DISTINCT ss.s_id, ss.group_name FROM sport_session ss " +
                queryParts.getJoins()  + queryParts.getWhere() +
                " ORDER BY ss.group_name ASC LIMIT ? OFFSET ?";

        Query idQuery = em.createNativeQuery(idsSql);
        queryParts.applyParameters(idQuery, queryParts.getParameters());


        idQuery.setParameter(queryParts.getParameters().size() + 1, pageSize);
        idQuery.setParameter(queryParts.getParameters().size() + 2, offset);

        List<Object[]> rawResults = idQuery.getResultList();


        List<Long> ids = rawResults.stream()
                .map(row -> ((Number) row[0]).longValue())
                .collect(Collectors.toList());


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

        Session session = em.find(Session.class, sessionId);
        if (session != null) {
            session.getParticipations().clear();
            em.remove(session);
        }
    }


    @Override
    public boolean deleteUserFromSession(UUID userId, long sessionId) {
        Session session = em.find(Session.class, sessionId);
        if (session != null) {
            session.getParticipations().removeIf(u -> u.getUser().getuId().equals(userId));
            return true;
        }
        return false;
    }

    @Override
    public Session updateSession(long sessionId,
                                 String description,
                                 String location,
                                 Integer maxPlayers,
                                 String groupName,
                                 Long imageId) {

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

        if(imageId != null){
            Image image = em.find(Image.class, imageId);
            session.setImage(image);
        }

        return session;
    }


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


        List<Long> ids = rawResults.stream()
                .map(row -> ((Number) row[0]).longValue())
                .collect(Collectors.toList());

        TypedQuery<Session> sessionQ = em.createQuery(
                "FROM Session s WHERE s.sId IN :ids ORDER BY s.groupName", Session.class);
        sessionQ.setParameter("ids", ids);
        List<Session> sessions = sessionQ.getResultList();

        return sessions;
    }
}
