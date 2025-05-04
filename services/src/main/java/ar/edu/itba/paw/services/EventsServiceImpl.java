package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.EventsService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.persistenceinterface.EventsDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;


@Service
public class EventsServiceImpl implements EventsService {
    private final EventsDao eventsDao;
    private final SessionService sessionService;
    private final UserService userService;
    private static final Logger LOGGER = LoggerFactory.getLogger(EventsServiceImpl.class);


    /// TODO no se usa el currentUserId
    @Override
    public TeamAssignment buildTeamAssignment(long eventId, UUID currentUserId, Sports sports) {
        Map<Integer,List<User>> teams;
        teams = eventsDao.getTeams(eventId,sports);
        return new TeamAssignment(teams.get(1), teams.get(2), teams.get(0));
    }

    static class PlayerInfo {
        final User user;
        final double score;
        PlayerInfo(User u, double s) { user = u; score = s; }
    }

    @Override
    public TeamAssignment buildTeamAssignmentWithTeams(long eventId,
                                                       UUID currentUserId,
                                                       Sports sports) {

        /* 1) Jugadores actuales */
        Map<Integer, List<User>> persistedTeams = eventsDao.getTeams(eventId, sports);

        List<User> allUsers = new ArrayList<>();
        persistedTeams.values().forEach(team -> {
            if (team != null) allUsers.addAll(team);
        });

        /* 2) Stats de la sesión */
        List<SessionFootballStats> statsList = eventsDao.getSessionFootballStatsByEvent(eventId);
        Map<UUID, SessionFootballStats> statsMap = statsList.stream()
                .collect(Collectors.toMap(SessionFootballStats::getU_id, s -> s));


        List<PlayerInfo> players = allUsers.stream()
                .map(u -> new PlayerInfo(u,
                        Optional.ofNullable(statsMap.get(u.getU_id()))
                                .map(SessionFootballStats::getSkillScore)
                                .orElse(0.0)))
                .sorted((a, b) -> Double.compare(b.score, a.score))   // desc
                .collect(Collectors.toList());

        /* 4) Balanceo y retorno */
        return computeBalancedTeams(players);
    }

    /* =========================================================================
     * Auxiliar – balancea equipos con igual cantidad; si impar, peor a unassigned
     * ========================================================================= */
    private static TeamAssignment computeBalancedTeams(List<PlayerInfo> players) {

        List<User> unassigned = new ArrayList<>();

        // Si es impar, sacamos al último (peor score) y lo dejamos sin asignar
        if (players.size() % 2 != 0) {
            unassigned.add(players.remove(players.size() - 1).user);
        }

        int teamSize = players.size() / 2;
        List<User> team1 = new ArrayList<>(teamSize);
        List<User> team2 = new ArrayList<>(teamSize);
        double score1 = 0, score2 = 0;

        for (PlayerInfo p : players) {
            boolean team1Full = team1.size() >= teamSize;
            boolean team2Full = team2.size() >= teamSize;

            if (!team1Full && (team2Full || score1 <= score2)) {
                team1.add(p.user);
                score1 += p.score;
            } else {                              // team2 tiene menos o team1 lleno
                team2.add(p.user);
                score2 += p.score;
            }
        }

        return new TeamAssignment(team1, team2, unassigned);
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
        return eventsDao.createEvents(sessionId, eventDate, eventLocation, maxAttendees, winner,0);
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
    public String getEventLocation(long eventId) {
        return getEventDetails(eventId)
                .map(Events::getLocation)
                .orElse("Unknown Location");
    }

    @Override
    public boolean isValidEvent(long eventId, long sessionId) {
        Sports s = sessionService.findSessionById(sessionId)
                .map(Session::getSport)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        Map<Integer,List<User>> t;
        t = eventsDao.getTeams(eventId, s);
        return (t.containsKey(1) && !t.get(1).isEmpty()) && (t.containsKey(2) && !t.get(2).isEmpty());
    }

    @Override
    public void addUserToEvent(long eventId, UUID uId, Sports sports) {
        if(isInEvent(eventId, uId)) {
            return;
        }
        eventsDao.addUserToEvent(eventId, uId, sports);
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
    public void saveFootballPlayerStats(long eventId, UUID userId, int goals, int assists, int teams, String card_status, int minutes_played) {
        eventsDao.saveFootballPlayerStats(eventId, userId, goals, assists, teams, card_status, minutes_played);
    }

    @Override
    @Transactional
    public void saveTennisPlayerStats(long eventId, List<TennisEventStat> stats, int winTeam) {

        LOGGER.info("SAVING TENNIS STATS {}",stats);
        for (TennisEventStat s : stats){
            saveTennisPlayerStats(
                    s.getEv_id(),s.getU_id(),s.getAces(),s.getSet_1_games_won(),s.getSet_2_games_won(),
                    s.getSet_3_games_won(),s.getSet_4_games_won(),s.getSet_5_games_won(),s.getDouble_faults(),s.getTeam()
            );
        }
        saveWinningTeam(eventId,winTeam);
        setAlreadyUploaded(eventId);
    }

    @Override
    public void saveTennisPlayerStats(long evId, UUID userId, int aces, Integer set1GamesWon, Integer set2GamesWon, Integer set3GamesWon, Integer set4GamesWon, Integer set5GamesWon, int doubleFaults, int team) {
        eventsDao.saveTennisPlayerStats(evId,userId,set1GamesWon,set2GamesWon,set3GamesWon,set4GamesWon,set5GamesWon,aces,doubleFaults,team);
    }

    @Override
    public void saveWinningTeam(long eventId, int winner) {
        eventsDao.saveWinningTeam(eventId, winner);
    }

    @Override
    public Optional<Events> getEventDetails(long eventId) {
        return eventsDao.getEvent(eventId);
    }


    @Transactional
    @Override
    public <T> void saveTeams(long eventId, List<T> teams, Function<List<T>, Map<Integer, List<UUID>>> mapper, Sports sports) {
        eventsDao.saveTeams(eventId,mapper.apply(teams),sports);
    }

    @Override
    public Map<Integer, List<User>> getTeams(long eventId) {
        return eventsDao.getTeams(eventId);
    }
    @Override
    public List<UserWithStats<? extends EventStat>> getEventStatsWithUser(long eventId, long sessionId) {
        Sports s = sessionService.findSessionById(sessionId).orElseThrow().getSport();
        return eventsDao.getEventUsersWithStats(eventId,s);
    }


    @Override
    public <T extends EventStat> List<UserWithStats<T>> getSportEventStatsWithUser(long eventId, long sessionId, Sports sports) {
        List<UserWithStats<? extends EventStat>> allStats = eventsDao.getEventUsersWithStats(eventId, sports);
        List<UserWithStats<T>> stats = new ArrayList<>();
        for (UserWithStats<? extends EventStat> stat : allStats) {
            @SuppressWarnings("unchecked")
            UserWithStats<T> eventStat = (UserWithStats<T>) stat;
            stats.add(eventStat);
        }
        return stats;
    }

    @Override
    public List<UserWithStats<FootballEventStat>> getFootballEventStatsWithUser(long eventId, long sessionId) {
        return getSportEventStatsWithUser(eventId,sessionId,Sports.FOOTBALL);
    }

    @Override
    public List<UserWithStats<TennisEventStat>> getTennisEventStatsWithUser(long eventId, long sessionId) {
        return getSportEventStatsWithUser(eventId,sessionId,Sports.TENNIS);
    }
    @Override
    public <T extends EventStat> List<UserWithStats<T>> getSportEventStatsWithUser(long eventId, long sessionId) {
        Sports s = sessionService.findSessionById(sessionId).orElseThrow().getSport();
        return getSportEventStatsWithUser(eventId,sessionId,s);

    }

    @Override
    public  Map<Integer, List<UserWithStats<? extends EventStat>>> getTeamsWithStats(long eventId, Sports sports) {

        Map<Integer, List<UserWithStats<? extends EventStat>>> map = new HashMap<>();
        List<UserWithStats<? extends EventStat>> users = eventsDao.getEventUsersWithStats(eventId, sports);
        for (UserWithStats<? extends EventStat> u : users) {
            int teamId = u.getEvent().getTeam();
            map.computeIfAbsent(teamId, k -> new ArrayList<>()).add(u);
        }
        return map;
    }




    @Transactional
    public void saveTennisPlayerStats(
            long eventId,
            List<String> userIds,
            List<Integer> set1GamesWon,
            List<Integer> set2GamesWon,
            List<Integer> set3GamesWon,
            List<Integer> set4GamesWon,
            List<Integer> set5GamesWon,
            List<Integer> aces,
            List<Integer> doubleFaults,
            List<Integer> teams) {

        // For doubles matches, duplicate the stats for teammates
        Map<Integer, List<UserWithStats<? extends EventStat>>> peopleWithStats = getTeamsWithStats(eventId, Sports.TENNIS);
        boolean isDoubles = peopleWithStats.get(1).size() > 1 || peopleWithStats.get(2).size() > 1;

        for (int i = 0; i < userIds.size(); i++) {
            UUID userId = UUID.fromString(userIds.get(i));
            int teamIndex = i < peopleWithStats.get(1).size() ? 0 : 1;

            // Save stats for each player
            eventsDao.saveTennisPlayerStats(
                    eventId,
                    userId,
                    teamIndex == 0 ? set1GamesWon.get(0) : set1GamesWon.get(1),  // Team 1 or Team 2 stats
                    teamIndex == 0 ? set2GamesWon.get(0) : set2GamesWon.get(1),
                    teamIndex == 0 ? (!set3GamesWon.isEmpty() ? set3GamesWon.get(0) : null) : (set3GamesWon.size() > 1 ? set3GamesWon.get(1) : null),
                    teamIndex == 0 ? (!set4GamesWon.isEmpty() ? set4GamesWon.get(0) : null) : (set4GamesWon.size() > 1 ? set4GamesWon.get(1) : null),
                    teamIndex == 0 ? (!set5GamesWon.isEmpty() ? set5GamesWon.get(0) : null) : (set5GamesWon.size() > 1 ? set5GamesWon.get(1) : null),
                    teamIndex == 0 ? aces.get(0) : aces.get(1),
                    teamIndex == 0 ? doubleFaults.get(0) : doubleFaults.get(1),
                    teamIndex == 0 ? 1 : 2  // Team number
            );
        }

        /// TODO MOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOODULARIZAR

        // Determine winner based on sets won
        int team1SetsWon = 0;
        int team2SetsWon = 0;

        // Compare set 1
        if (set1GamesWon.size() >= 2 && set1GamesWon.get(0) != null && set1GamesWon.get(1) != null) {
            if (set1GamesWon.get(0) > set1GamesWon.get(1)) team1SetsWon++;
            else if (set1GamesWon.get(1) > set1GamesWon.get(0)) team2SetsWon++;
        }

        // Compare set 2
        if (set2GamesWon.size() >= 2 && set2GamesWon.get(0) != null && set2GamesWon.get(1) != null) {
            if (set2GamesWon.get(0) > set2GamesWon.get(1)) team1SetsWon++;
            else if (set2GamesWon.get(1) > set2GamesWon.get(0)) team2SetsWon++;
        }

        // Compare set 3
        if (set3GamesWon.size() >= 2 && set3GamesWon.get(0) != null && set3GamesWon.get(1) != null) {
            if (set3GamesWon.get(0) > set3GamesWon.get(1)) team1SetsWon++;
            else if (set3GamesWon.get(1) > set3GamesWon.get(0)) team2SetsWon++;
        }

        // Compare set 4
        if (set4GamesWon.size() >= 2 && set4GamesWon.get(0) != null && set4GamesWon.get(1) != null) {
            if (set4GamesWon.get(0) > set4GamesWon.get(1)) team1SetsWon++;
            else if (set4GamesWon.get(1) > set4GamesWon.get(0)) team2SetsWon++;
        }

        // Compare set 5
        if (set5GamesWon.size() >= 2 && set5GamesWon.get(0) != null && set5GamesWon.get(1) != null) {
            if (set5GamesWon.get(0) > set5GamesWon.get(1)) team1SetsWon++;
            else if (set5GamesWon.get(1) > set5GamesWon.get(0)) team2SetsWon++;
        }

        // Determine winning team (1 or 2)
        int winningTeam = 0;
        if (team1SetsWon > team2SetsWon) {
            winningTeam = 1;
        } else if (team2SetsWon > team1SetsWon) {
            winningTeam = 2;
        }

        // Save the winning team
        if (winningTeam > 0) {
            eventsDao.saveWinningTeam(eventId, winningTeam);
        }
    }


    /// TODO es altamente probable que esto se pueda hacer generico para tenis tambien, pero por ahora
    /// quiero que esto ande
    @Override
    @Transactional
    public void saveFootballPlayerStats(long eventId,List<FootballEventStat> stats, int winTeam){
        for (FootballEventStat stat : stats) {
            saveFootballPlayerStats(stat.getEv_id(), stat.getU_id(), stat.getGoals(), stat.getAssists(), stat.getTeam(), stat.getCardStatus(), stat.getMinutesPlayed());
        }
        saveWinningTeam(eventId, winTeam);
        setAlreadyUploaded(eventId);

    }

    @Override
    public void setAlreadyUploaded(long eventId) {
        eventsDao.setAlreadyUploaded(eventId);
    }


    @Override
    public List<TennisEventStat> getTennisData(long eventId){
        return eventsDao.getTennisInfo(eventId);
    }

    @Override
    public void duplicateEvent(long eventId, Timestamp scheduledAtAsTimestamp, long sessionId,UUID userId) {
        Events e = eventsDao.getEvent(eventId).orElseThrow();
        Optional<Events> newEvent = createEvents(sessionId,scheduledAtAsTimestamp,e.getLocation(),e.getMax_participants(),0);
        if(newEvent.isEmpty()){
            LOGGER.error("Error creating new event");
            throw new RuntimeException("Error creating new event");
        }
        addUserToEvent(newEvent.get().getEv_id(),sessionId,userId);
    }

    @Override
    public void editEvent(long eventId, Timestamp scheduledAtAsTimestamp, String location, int maxParticipants) {
            eventsDao.editEvent(eventId, scheduledAtAsTimestamp, location, maxParticipants);
    }

    @Override
    public void cancelEvent(long sessionId, long eventId) {
        LOGGER.info("DELETING EVENT WITH ID {}",eventId);
        eventsDao.cancelEvent(sessionId,eventId);
    }

    @Override
    public void finishScheduledEvents() {
        eventsDao.finishScheduledEvents();
    }

    @Override
    public void finishEvent(long sessionId, long eventId) {
        eventsDao.finishEvent(sessionId,eventId);
    }


}
