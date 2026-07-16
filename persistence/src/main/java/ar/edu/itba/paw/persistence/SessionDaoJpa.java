package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.*;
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
    public Optional<Session> create(UUID creatorId,
            String description,
            Location location,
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
            Location location, String groupName, String startDate, String endDate,
            UUID loggedUserId, UUID joinedBy, UUID ownedBy, UUID withRequestsFrom, UUID withInvitationsTo,
            boolean isPrivate, UUID friendsOf, Sports sport,
            int page, int pageSize) {

        int currentPage = Math.max(page, 1);
        String sportName = sport != null ? sport.name() : null;
        String locationName = location != null ? location.name() : null;

        QueryParts queryParts = new SessionQueryParts(locationName, groupName, startDate, endDate, loggedUserId, joinedBy, ownedBy, withRequestsFrom,withInvitationsTo,isPrivate, friendsOf, sportName);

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
                                 Location location,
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
    public List<UserWithSessionStats<SessionStats>> getSessionStatsWithUser(long sessionId, Sports sport) {
        return switch (sport) {
            case FOOTBALL -> (List) getSessionStatsWithUserGeneric(sessionId, SessionFootballStats.class);
            case TENNIS -> (List) getSessionStatsWithUserGeneric(sessionId, SessionTennisStats.class);
        };
    }
}
