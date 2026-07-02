package ar.edu.itba.paw.persistence;


import ar.edu.itba.paw.interfaces.exceptions.notfound.EventNotFoundException;
import ar.edu.itba.paw.interfaces.exceptions.notfound.SessionNotFoundException;
import ar.edu.itba.paw.interfaces.exceptions.notfound.UserNotFoundException;
import ar.edu.itba.paw.models.PaginatedResult;
import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.event.*;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.models.session.SessionFootballStats;
import ar.edu.itba.paw.persistence.query.EventQueryParts;
import ar.edu.itba.paw.persistence.query.QueryParts;
import ar.edu.itba.paw.persistenceinterface.EventsDao;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;


/// TODO en muchos casos yo hago em.find y estoy felizmente esperando que encuentre algo.
/// no se si deberia chequear en todos por null y returnear null o tirar excepcion para service
@Repository
public class EventsDaoJpa implements EventsDao {

    @PersistenceContext
    private EntityManager em;


    @Override
    public Optional<Events> createEvents(Long sessionId, LocalDateTime eventDate,
                                         String eventLocation, int maxAttendees,
                                         int winner, Long participants) {
        Session session = em.find(Session.class, sessionId);
        if (session == null) {
            throw new SessionNotFoundException("" + sessionId);
        }
        Events e = new Events(session, eventDate, eventLocation, maxAttendees, winner,
                false, false, false);
        em.persist(e);
        return Optional.of(e);
    }

    @Override
    public List<Events> findEventsBySessionId(long sessionId, int page, int pageSize) {
        int currentPage = Math.max(page, 1);

        TypedQuery<Events> q = em.createQuery(
                "SELECT e FROM Events e " +
                        "WHERE e.session.sId = :sessionId " +
                        "ORDER BY e.scheduledAt ASC",
                Events.class
        );
        q.setParameter("sessionId", sessionId);

        q.setFirstResult((currentPage - 1) * pageSize);
        q.setMaxResults(pageSize);

        return q.getResultList();
    }

    @Override
    public List<Events> getUpcomingEventsByUserId(UUID userId, int page, int pageSize) {
        // 1) Native query para traer sólo los ev_id de los eventos pendientes del usuario
        String idSql =
                "SELECT es.ev_id " +
                        "FROM event_sport es " +
                        "  JOIN users_per_session ups ON es.s_id = ups.s_id " +
                        "WHERE ups.u_id = ?1 " +
                        "  AND es.finished = FALSE " +
                        "ORDER BY es.scheduled_at ASC " +
                        "LIMIT ?2 OFFSET ?3";

        Query idQuery = em.createNativeQuery(idSql);
        idQuery.setParameter(1, userId);
        idQuery.setParameter(2, pageSize);
        int currentPage = Math.max(page, 1);
        idQuery.setParameter(3, (currentPage - 1) * pageSize);

        @SuppressWarnings("unchecked")
        List<Number> rawIds = idQuery.getResultList();
        if (rawIds.isEmpty()) {
            return Collections.emptyList();
        }

        // Convierte a lista de enteros (o Long si tu PK es Long)
        List<Long> evIds = rawIds.stream()
                .map(Number::longValue)
                .collect(Collectors.toList());

        // 2) JPQL para cargar los Events completos y mantener el mismo orden
        TypedQuery<Events> q = em.createQuery(
                "SELECT e FROM Events e " +
                        "WHERE e.evId IN :ids " +
                        "ORDER BY e.scheduledAt ASC",
                Events.class
        );
        q.setParameter("ids", evIds);

        return q.getResultList();

    }


    @Override
    public List<Events> getPastEventsByUserId(UUID userId, int page, int pageSize) {

        String idSql =
                "SELECT es.ev_id " +
                        "FROM event_sport es " +
                        "  JOIN users_per_session ups ON es.s_id = ups.s_id " +
                        "WHERE ups.u_id = ?1 " +
                        "  AND es.finished = TRUE " +
                        "  AND es.already_uploaded = FALSE " +
                        "ORDER BY es.scheduled_at DESC " +
                        "LIMIT ?2 OFFSET ?3";

        Query idQuery = em.createNativeQuery(idSql);
        idQuery.setParameter(1, userId);
        idQuery.setParameter(2, pageSize);
        int currentPage = Math.max(page, 1);
        idQuery.setParameter(3, (currentPage - 1) * pageSize);

        @SuppressWarnings("unchecked")
        List<Number> rawIds = idQuery.getResultList();
        if (rawIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> evIds = rawIds.stream()
                .map(Number::longValue)
                .collect(Collectors.toList());

        // 2) JPQL para cargar las entidades completas en orden descendente
        TypedQuery<Events> q = em.createQuery(
                "SELECT e FROM Events e " +
                        "WHERE e.evId IN :ids " +
                        "ORDER BY e.scheduledAt DESC",
                Events.class
        );
        q.setParameter("ids", evIds);
        return q.getResultList();
    }

    @Override
    public List<Events> getUploadedEventsByUserId(UUID userId, int page, int pageSize) {
        // 1) Native query para traer sólo los ev_id de los eventos ya subidos
        String idSql =
                "SELECT es.ev_id " +
                        "FROM event_sport es " +
                        "  JOIN users_per_session ups ON es.s_id = ups.s_id " +
                        "WHERE ups.u_id = ?1 " +
                        "  AND es.already_uploaded = TRUE " +
                        "ORDER BY es.scheduled_at DESC " +
                        "LIMIT ?2 OFFSET ?3";

        Query idQuery = em.createNativeQuery(idSql);
        idQuery.setParameter(1, userId);
        idQuery.setParameter(2, pageSize);
        int currentPage = Math.max(page, 1);
        idQuery.setParameter(3, (currentPage - 1) * pageSize);

        @SuppressWarnings("unchecked")
        List<Number> rawIds = idQuery.getResultList();
        if (rawIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> evIds = rawIds.stream()
                .map(Number::longValue)
                .collect(Collectors.toList());

        // 2) JPQL para cargar las entidades completas en orden descendente
        TypedQuery<Events> q = em.createQuery(
                "SELECT e FROM Events e " +
                        "WHERE e.evId IN :ids " +
                        "ORDER BY e.scheduledAt DESC",
                Events.class
        );
        q.setParameter("ids", evIds);
        return q.getResultList();
    }

    @Override
    public List<Events> findEventsBySessionIdAndFinished(long sessionId, int page, int pageSize, boolean finished) {
        int currentPage = Math.max(page, 1);
        TypedQuery<Events> q = em.createQuery(
                "SELECT e FROM Events e " +
                        " WHERE e.session.sId = :sessionId" +
                        "   AND e.finished = :finished" +
                        " ORDER BY e.scheduledAt ASC",
                Events.class
        );
        q.setParameter("sessionId", sessionId);
        q.setParameter("finished", finished);
        q.setFirstResult((currentPage - 1) * pageSize);
        q.setMaxResults(pageSize);
        return q.getResultList();
    }

    @Override
    public boolean isInEvent(long eventId, UUID userId, Sports sports) {

        Events e = em.find(Events.class, eventId);
        if (e == null) {
            throw new SessionNotFoundException("exception.event.NotFound");
        }
        User user = em.find(User.class, userId);
        if (user == null) {
            throw new UserNotFoundException("exception.user.NotFound");
        }
       return e.getParticipants().contains(em.find(User.class, userId));
    }

    @Override
    public int countParticipants(long eventId) {
        Events e = em.find(Events.class, eventId);
        if (e == null) {
            throw new EventNotFoundException("exception.event.NotFound");
        }
        return e.getParticipantsCount();
    }

    @Override
    public String getEventLocation(long eventId) {
        Events e = em.find(Events.class, eventId);
        if (e == null) {
            throw new EventNotFoundException("exception.event.NotFound");
        }
        return e.getLocation();
    }



    @Override
    public void addUserToEvent(long eventId, UUID userId, Sports sports) {
        switch (sports) {
            case FOOTBALL -> addUserToFootballEvent(eventId, userId);
            case TENNIS -> addUserToTennisEvent(eventId, userId);
        }
    }
    private void addUserToFootballEvent(long eventId, UUID userId) {
        FootballEventStat fstat = new FootballEventStat(em.find(Events.class,eventId), em.getReference(User.class,userId), 0, 0, 0, "none", 0);
        em.persist(fstat);
    }
    private void addUserToTennisEvent(long eventId, UUID userId) {
        TennisEventStat stat = new TennisEventStat(em.find(Events.class,eventId),em.getReference(User.class,userId), 0, 0, 0, 0, 0, 0, 0,0);
        em.persist(stat);
    }

    @Override
    public List<User> getEventParticipants(long eventId, long sessionId, Sports sports) {
        return em.find(Events.class,eventId).getParticipants().stream().toList();
    }

    @Override
    public LocalDateTime getEventDate(long eventId) {
        return em.find(Events.class,eventId).getScheduledAt();
    }

    @Override
    public Optional<Events> getEvent(long eventId) {
        return Optional.ofNullable(em.find(Events.class,eventId));
    }

    private <T extends EventStat> void saveTeamsGeneric(
            long eventId,
            Map<Integer, List<UUID>> teams,
            Class<T> statClass
    ) {
        Events e = em.find(Events.class, eventId);
        if (e == null) {
            throw new EventNotFoundException("exception.event.NotFound");
        }
        for (Map.Entry<Integer, List<UUID>> entry : teams.entrySet()) {
            int team = entry.getKey();
            for (UUID player : entry.getValue()) {
                T stat = em.find(statClass, new EventStatId(e, em.find(User.class,player)));
                if (stat != null) {
                    stat.setTeam(team);
                    em.persist(stat);
                }
            }
        }
    }

    @Override
    public void saveTeams(long eventId, Map<Integer, List<UUID>> teams, Sports sports) {
        switch (sports) {
            case FOOTBALL -> saveTeamsGeneric(eventId, teams, FootballEventStat.class);
            case TENNIS -> saveTeamsGeneric(eventId, teams, TennisEventStat.class);
        }
    }


    @Override
    public void saveTennisPlayerStats(long eventId, UUID userId, Integer set1, Integer set2, Integer set3, Integer set4, Integer set5, int aces, int doubleFaults, int team) {
        TennisEventStat tstat = em.find(TennisEventStat.class, new EventStatId(em.find(Events.class,eventId),em.find(User.class,userId)));
        tstat.setSet1GamesWon(set1);
        tstat.setSet2GamesWon(set2);
        tstat.setSet3GamesWon(set3);
        tstat.setSet4GamesWon(set4);
        tstat.setSet5GamesWon(set5);
        tstat.setAces(aces);
        tstat.setDoubleFaults(doubleFaults);
        tstat.setTeam(team);
        em.persist(tstat);
    }


    @Override
    public Map<Integer, List<User>> getTeams(long eventId, Sports sports) {
        Events e = em.find(Events.class, eventId);
        if (e == null) {
            throw new EventNotFoundException("exception.event.NotFound");
        }
        Map<Integer, List<User>> teams = new HashMap<>();
        for (User u : e.getParticipants()) {
            EventStat stat = em.find(EventStat.class, new EventStatId(e, u));
            if (stat != null) {
                int team = stat.getTeam();
                teams.computeIfAbsent(team, k -> new ArrayList<>()).add(u);
            }
        }
        return teams;
    }


    @Override
    public List<UserWithEventStats<? extends EventStat>> getEventUsersWithStats(long eventId, Sports sports) {
        List<UserWithEventStats<? extends EventStat>> users = new ArrayList<>();
        Events e = em.find(Events.class, eventId);
        if (e == null) {
            throw new EventNotFoundException("exception.event.NotFound");
        }
        for (User u : e.getParticipants()) {
            EventStat stat = em.find(EventStat.class, new EventStatId(e, u));
            if (stat != null) {
                users.add(new UserWithEventStats<>(u, stat));
            }
        }
        return users;
    }

    @Override
    public List<SessionFootballStats> getSessionFootballStatsByEvent(long eventId,long sessionId) {
        Session s = em.find(Session.class, sessionId);
        if (s == null) {
            throw new SessionNotFoundException("exception.session.NotFound");
        }
        return s.getSessionFootballStats().stream().toList();
    }

    @Override
    public void saveFootballPlayerStats(long eventId, UUID userId, int goals, int assists, int teams, String cardStatus, int minutesPlayed) {
        FootballEventStat fstat = em.find(FootballEventStat.class, new EventStatId(em.find(Events.class,eventId), em.find(User.class,userId)));
        fstat.setGoals(goals);
        fstat.setAssists(assists);
        fstat.setTeam(teams);
        fstat.setCardStatus(cardStatus);
        fstat.setMinutesPlayed(minutesPlayed);
        em.persist(fstat);
    }

    @Override
    public void saveWinningTeam(long eventId, int winner) {
        Events e = em.find(Events.class, eventId);
        e.setWinTeam(winner);
        em.persist(e);

    }

    @Override
    public Map<Long, Boolean> getEventsJoinedByUserInSession(long sessionId, UUID uId) {
        Map<Long, Boolean> events = new HashMap<>();
        Session s = em.find(Session.class, sessionId);
        User u = em.find(User.class, uId);
        for (Events e : s.getEvents()) {
            events.put(e.getEvId(),e.getParticipants().contains(u));
        }
        return events;
    }

    @Override
    public Events editEvent(long eventId, LocalDateTime scheduledAt, String location, int maxParticipants, boolean hasFinished) {
        Events e = em.find(Events.class, eventId);
        e.setScheduledAt(scheduledAt);
        e.setLocation(location);
        e.setMaxParticipants(maxParticipants);
        e.setFinished(hasFinished);
        em.persist(e);
        return e;
    }



    @Override
    public void cancelEvent(long sessionId, long eventId) {
        Events e = em.find(Events.class, eventId);
        Session s = em.find(Session.class, sessionId);
        s.getEvents().remove(e);
        em.remove(e);
    }


    @Override
    public List<Events> getScheduledEventsToFinish() {
        return em.createQuery("SELECT e FROM Events e WHERE e.scheduledAt <= :now AND e.finished = false", Events.class)
                .setParameter("now", LocalDateTime.now())
                .getResultList();
    }


    @Override
    public void finishEvent(long sessionId, long eventId) {
        Events e = em.find(Events.class, eventId);
        if (e != null) {
            e.setFinished(true);
            em.persist(e);
        }
    }


    @Override
    public void setAlreadyUploaded(long eventId) {
        Events e = em.find(Events.class, eventId);
        e.setAlreadyUploaded(true);
        em.persist(e);

    }

    @Override
    public void setInvalidEvent(long eventId, boolean value) {
        Events e = em.find(Events.class, eventId);
        e.setInvalid(value);
        em.persist(e);
    }

    @Override
    public Optional<FootballScore> getFootballEventResult(long eventId) {
        TypedQuery<FootballEventStat> query = em.createQuery(
                "SELECT f FROM FootballEventStat f WHERE f.event.evId = :eventId",
                FootballEventStat.class
        );
        List<FootballEventStat> stats = query.setParameter("eventId", eventId).getResultList();
        if(stats.isEmpty()) {
            return Optional.empty();
        }

        int goals1 = stats.stream().filter(stat -> stat.getTeam() == 1).mapToInt(FootballEventStat::getGoals).sum();
        int goals2 = stats.stream().filter(stat -> stat.getTeam() == 2).mapToInt(FootballEventStat::getGoals).sum();
        return Optional.of(new FootballScore(eventId,goals1, goals2));
    }

    @Override
    public Optional<TennisScore> getTennisEventResult(long eventId) {
        TypedQuery<TennisEventStat> query = em.createQuery(
                "SELECT t FROM TennisEventStat t WHERE t.event.evId = :eventId",
                TennisEventStat.class
        );
        List<TennisEventStat> stats = query.setParameter("eventId", eventId).getResultList();
        TennisEventStat team1Stat = stats.stream()
                .filter(stat -> stat.getTeam() == 1)
                .findFirst()
                .orElse(null);

        TennisEventStat team2Stat = stats.stream()
                .filter(stat -> stat.getTeam() == 2)
                .findFirst()
                .orElse(null);
        /// No deberia tirar null pointer xq el evento tendria que tener 2 equipos con 1 player cada uno minimo
        if(team1Stat == null || team2Stat == null) {
            return Optional.empty();
        }


        TennisScore t = TennisScore.builder(eventId).withSet1(team1Stat.getSet1GamesWon(), team2Stat.getSet1GamesWon())
                .withSet2(team1Stat.getSet2GamesWon(), team2Stat.getSet2GamesWon())
                .withSet3(team1Stat.getSet3GamesWon(), team2Stat.getSet3GamesWon())
                .withSet4(team1Stat.getSet4GamesWon(), team2Stat.getSet4GamesWon())
                .withSet5(team1Stat.getSet5GamesWon(), team2Stat.getSet5GamesWon())
                .build();
        return Optional.of(t);
    }




    @Override
    public PaginatedResult<Events> getFilteredEventsWithPage(UUID eventId, Long sessionId, UUID joinedBy, String startDate, String endDate, int page, int pageSize) {


        int currentPage = Math.max(page, 1);
        int offset      = (currentPage - 1) * pageSize;

        QueryParts queryParts = new EventQueryParts(eventId, sessionId, joinedBy, startDate, endDate);

        String countSql = "select count(distinct es.ev_id) from event_sport es " +
                queryParts.getJoins() + queryParts.getWhere();

        Query countQuery = em.createNativeQuery(countSql);
        queryParts.applyParameters(countQuery, queryParts.getParameters());

        int totalCount = ((Number) countQuery.getSingleResult()).intValue();


        int totalPages = (int) Math.ceil((double) totalCount / pageSize);

        if (totalCount == 0) {
            return new PaginatedResult<>(Collections.emptyList(), 0, totalPages, pageSize, 1);
        }

        String idsSql = "select distinct es.ev_id, es.scheduled_at from event_sport es " +
                queryParts.getJoins()  + queryParts.getWhere() +
                " ORDER BY es.scheduled_at DESC LIMIT ? OFFSET ?";

        Query idQuery = em.createNativeQuery(idsSql);
        queryParts.applyParameters(idQuery, queryParts.getParameters());

        idQuery.setParameter(queryParts.getParameters().size() + 1, pageSize);
        idQuery.setParameter(queryParts.getParameters().size() + 2, offset);


        @SuppressWarnings("unchecked")
        List<Object[]> rawResults = idQuery.getResultList();

        List<Long> ids = rawResults.stream()
                .map(row -> ((Number) row[0]).longValue())
                .collect(Collectors.toList());

        // Esto evita el problema N+1
        List<Events> events = Collections.emptyList();
        if (!ids.isEmpty()) {
            TypedQuery<Events> eventsQ = em.createQuery(
                    "FROM Events e WHERE e.evId IN :ids ORDER BY e.scheduledAt", Events.class);
            eventsQ.setParameter("ids", ids);
            events = eventsQ.getResultList();
        }

        return new PaginatedResult<>(events,totalCount,totalPages,pageSize,currentPage);

    }
}
