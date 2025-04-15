package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.EventsService;
import ar.edu.itba.paw.models.Events;
import ar.edu.itba.paw.models.Football_Event;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserWithStats;
import ar.edu.itba.paw.persistenceinterface.EventsDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.*;
import java.util.function.Function;

@Service
public class EventsServiceImpl implements EventsService {
    private final EventsDao eventsDao;

    @Autowired
    public EventsServiceImpl(final EventsDao eventsDao) {
        this.eventsDao = eventsDao;
    }
        @Override
        public List<Events> findEventsBySessionId(long sessionId) {
            return eventsDao.findEventsBySessionId(sessionId);
        }

    @Override
    public Optional<Events> createEvents(long sessionId, Timestamp eventDate, String eventLocation, int maxAttendees, int winner) {
        return eventsDao.createEvents(sessionId, eventDate, eventLocation, maxAttendees, winner);
    }

    @Override
    public boolean isInEvent(long eventId, UUID userId) {
        return eventsDao.isInEvent(eventId, userId);
    }

    @Override
    public Integer getPlayersJoined(long sessionId) {
        return eventsDao.getPlayersJoined(sessionId);
    }

    @Override
    public void addUserToEvent(long eventId, UUID uId) {
        eventsDao.addUserToEvent(eventId, uId);
    }

    @Override
    public List<String> peopleInEvent(long eventId) {
        return eventsDao.peopleInEvent(eventId);
    }

//    @Override
//    public <T> boolean saveTeams(long eventId, List<T> teams, Function<T, Integer> teamMapper, Function<T, UUID> playerMapper) {
//        Map<Integer, List<UUID>> teamsMap = new HashMap<>();
//        for (T team : teams) {
//            int teamId = mapper.apply(team);
//            teamsMap.computeIfAbsent(teamId, k -> new ArrayList<>()).add(team)
//        }
//
//        return eventsDao.saveTeams(eventId,teamsMap);
//    }

    @Override
    public void savePlayerStats(long eventId, UUID userId, int goals, int assists, int teams, String card_status, int minutes_played) {
        eventsDao.savePlayerStats(eventId, userId, goals, assists, teams, card_status, minutes_played);
    }

    @Override
    public void saveWinningTeam(long eventId, int winner) {
        eventsDao.saveWinningTeam(eventId, winner);
    }

    @Override
    public Optional<Events> getEventDetails(long eventId) {
        return eventsDao.getEvent(eventId);
    }

    @Override
    public <T> boolean saveTeams(long eventId, List<T> teams, Function<List<T>, Map<Integer, List<UUID>>> mapper) {
        return eventsDao.saveTeams(eventId, mapper.apply(teams));
    }

    @Override
    public Map<Integer, List<User>> getTeams(long eventId) {
        return eventsDao.getTeams(eventId);
    }
    @Override
    public List<UserWithStats> getAlldata(long eventId) {
        return eventsDao.getAlldata(eventId);
    }

    @Override
    public Map<Integer, List<UserWithStats>> getTeamsWithStats(long eventId) {
        Map<Integer, List<UserWithStats>> map = new HashMap<>();
        List<UserWithStats> users = eventsDao.getAlldata(eventId);
        for (UserWithStats u : users){
            int teamId = u.getEvent().getTeam();
            map.computeIfAbsent(teamId, k -> new ArrayList<>()).add(u);
        }
        return map;
    }

}
