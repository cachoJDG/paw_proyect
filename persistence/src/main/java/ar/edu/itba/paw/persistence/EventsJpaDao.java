package ar.edu.itba.paw.persistence;


import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.event.*;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.models.session.SessionFootballStats;
import ar.edu.itba.paw.persistenceinterface.EventsDao;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.*;


/// TODO en muchos casos yo hago em.find y estoy felizmente esperando que encuentre algo.
/// no se si deberia chequear en todos por null y returnear null o tirar excepcion para service
@Transactional
@Repository
public class EventsJpaDao implements EventsDao {

    @PersistenceContext
    private EntityManager em;


    @Override
    public Optional<Events> createEvents(Long sessionId, LocalDateTime eventDate, String eventLocation, Long maxAttendees, Long winner, Long participants) {
        Events e = new Events(sessionId, eventDate, eventLocation, maxAttendees, winner,false,false,false);
        em.persist(e);
        return Optional.of(e);
    }

    @Override
    public List<Events> findEventsBySessionId(long sessionId, int page, int pageSize) {
        Session session = em.find(Session.class, sessionId);
        return session.getEvents().stream().toList();
    }

    /// TODO paginacion
    @Override
    public List<Events> getUpcomingEventsByUserId(UUID u, int page, int pageSize) {
        return List.of();
    }
    /// TODO paginacion
    @Override
    public List<Events> getPastEventsByUserId(UUID u, int page, int pageSize) {
        return List.of();
    }
    /// TODO paginacion
    @Override
    public List<Events> getUploadedEventsByUserId(UUID u, int page, int pageSize) {
        return List.of();
    }
    /// TODO paginacion
    @Override
    public List<Events> findEventsBySessionIdAndFinished(long sessionId, int page, int pageSize, boolean finished) {
        Session session = em.find(Session.class, sessionId);
        return session.getEvents().stream().filter(e -> e.isFinished() == finished).toList();
    }

    @Override
    public boolean isInEvent(long eventId, UUID userId, Sports sports) {
        return em.contains(em.find(Events.class, eventId));
    }

    @Override
    public int countParticipants(long eventId) {
        return em.find(Events.class, eventId).getParticipantsCount();
    }

    @Override
    public String getEventLocation(long eventId) {
        return em.find(Events.class, eventId).getLocation();
    }


    /// TODO esto por suerte es corto, pero todo lo generico que hicimos no se esta usando.
    /// hay forma de hacerlo generico? las funciones son iguales pero cambia el modelo
    @Override
    public void addUserToEvent(long eventId, UUID userId, Sports sports) {
        switch (sports) {
            case FOOTBALL -> addUserToFootballEvent(eventId, userId);
            case TENNIS -> addUserToTennisEvent(eventId, userId);
        }
    }
    private void addUserToFootballEvent(long eventId, UUID userId) {
        FootballEventStat fstat = new FootballEventStat(eventId, userId, 0, 0, 0, "none", 0);
        em.persist(fstat);
    }
    private void addUserToTennisEvent(long eventId, UUID userId) {
        TennisEventStat stat = new TennisEventStat(eventId, userId, 0, 0, 0, 0, 0, 0, 0,0);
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

    /// esto es capaz bastante inteligente. no se si es malo para performance o algo asi
    /// pero con esta tecnica yo puedo bastante felizmente hacer cosas genericas con herencia
    private <T extends EventStat> void saveTeamsGeneric(
            long eventId,
            Map<Integer, List<UUID>> teams,
            Class<T> statClass
    ) {
        for (Map.Entry<Integer, List<UUID>> entry : teams.entrySet()) {
            int team = entry.getKey();
            for (UUID player : entry.getValue()) {
                T stat = em.find(statClass, new EventStatId(eventId, player));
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
        TennisEventStat tstat = em.find(TennisEventStat.class, new EventStatId(eventId, userId));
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



    /// TODO esto no se si esta bien. estoy usando la clase abstracta de manera
    /// totalmente feliz.
    @Override
    public Map<Integer, List<User>> getTeams(long eventId, Sports sports) {
        Events e = em.find(Events.class, eventId);
        Map<Integer, List<User>> teams = new HashMap<>();
        for (User u : e.getParticipants()) {
            EventStat stat = em.find(EventStat.class, new EventStatId(eventId, u.getuId()));
            if (stat != null) {
                int team = stat.getTeam();
                teams.computeIfAbsent(team, k -> new ArrayList<>()).add(u);
            }
        }
        return teams;
    }

    /// TODO esto no se si esta bien. estoy usando la clase abstracta de manera
    /// totalmente feliz.
    @Override
    public List<UserWithEventStats<? extends EventStat>> getEventUsersWithStats(long eventId, Sports sports) {
        List<UserWithEventStats<? extends EventStat>> users = new ArrayList<>();
        Events e = em.find(Events.class, eventId);
        for (User u : e.getParticipants()) {
            EventStat stat = em.find(EventStat.class, new EventStatId(eventId, u.getuId()));
            if (stat != null) {
                users.add(new UserWithEventStats<>(u, stat));
            }
        }
        return users;
    }

    @Override
    public List<SessionFootballStats> getSessionFootballStatsByEvent(long eventId) {
        return List.of();
    }

    @Override
    public void saveFootballPlayerStats(long eventId, UUID userId, int goals, int assists, int teams, String card_status, int minutes_played) {

    }

    @Override
    public void saveWinningTeam(long eventId, int winner) {

    }

    @Override
    public Map<Long, Boolean> getEventsJoinedByUser(long sessionId, UUID uId) {
        return Map.of();
    }

    @Override
    public void editEvent(long eventId, LocalDateTime scheduledAt, Long location, Long maxParticipants) {

    }



    @Override
    public void cancelEvent(long sessionId, long eventId) {

    }

    @Override
    public void finishScheduledEvents() {

    }

    @Override
    public void finishEvent(long sessionId, long eventId) {

    }

    @Override
    public void setAlreadyUploaded(long eventId) {

    }

    @Override
    public void setInvalidEvent(long eventId, boolean value) {

    }
}
