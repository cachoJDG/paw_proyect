package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.EventsService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.persistenceinterface.EventsDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.*;
import java.util.function.Function;

@Service
public class EventsServiceImpl implements EventsService {
    private final EventsDao eventsDao;
    private final SessionService sessionService;
    private final UserService userService;


    @Override
    public TeamAssignment buildTeamAssignment(long eventId, UUID currentUserId) {

        Map<Integer,List<User>> teams = eventsDao.getTeams(eventId);

        return new TeamAssignment(teams.get(1), teams.get(2), teams.get(0));

//        List<User> team1      = new ArrayList<>(teams.getOrDefault(1, List.of()));
//        List<User> team2      = new ArrayList<>(teams.getOrDefault(2, List.of()));
//        List<User> unassigned = new ArrayList<>(teams.getOrDefault(0, List.of()));
//
//        User current = userService.findUserById(currentUserId).orElse(null);
//
//        unassigned.removeAll(team1);
//        unassigned.removeAll(team2);
//
//        if (current != null &&
//                !team1.contains(current) &&
//                !team2.contains(current) &&
//                !unassigned.contains(current)) {
//            unassigned.add(current);
//        }
//
//        return new TeamAssignment(team1, team2, unassigned);
    }

    @Override
    public Map<Long, Boolean> getEventsJoinedByUser(long sessionId, UUID uId) {
        if(sessionService.isUserJoinedInSession(uId, sessionId)) {
            return eventsDao.getEventsJoinedByUser(sessionId, uId);
        }
        else{
            return Collections.emptyMap();
        }
    }


    @Autowired
    public EventsServiceImpl(final EventsDao eventsDao, UserService userService, SessionService sessionService) {
        this.eventsDao = eventsDao;
        this.userService = userService;
        this.sessionService = sessionService;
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
        boolean football= eventsDao.isInEvent(eventId, userId);
        boolean tennis= eventsDao.isInTennisEvent(eventId, userId);
        return football || tennis;
    }

    @Override
    public Integer getPlayersJoined(long sessionId) {
        return eventsDao.getPlayersJoined(sessionId);
    }

    @Override
    public void addUserToEvent(long eventId, UUID uId, Sports sports) {


        if (sports == Sports.TENNIS) {
            eventsDao.addUserToTennisEvent(eventId, uId);
        }
        eventsDao.addUserToEvent(eventId, uId);
    }

    @Override
    public void addUserToEvent(long eventId, UUID uId) {
        getEventDetails(eventId).ifPresent(eventDetails -> addUserToEvent(eventId, eventDetails.getS_id(),uId));
    }

    @Override
    public void addUserToEvent(long eventId, long sessionId, UUID uId) {
        Optional<Session> s = sessionService.findSessionById(sessionId);
        s.ifPresent(session -> addUserToEvent(eventId, uId, session.getSport()));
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
