package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.EventsService;
import ar.edu.itba.paw.interfaces.MailService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.interfaces.exceptions.EventNotFoundException;
import ar.edu.itba.paw.interfaces.exceptions.SessionNotFoundException;
import ar.edu.itba.paw.interfaces.exceptions.UserNotFoundException;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.persistenceinterface.EventsDao;
import ar.edu.itba.paw.persistenceinterface.SessionDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.itba.paw.interfaces.exceptions.ParticipantLimitExceededException;

import java.sql.Timestamp;
import java.util.*;
import java.util.function.Function;


@Service
public class EventsServiceImpl implements EventsService {
    private final EventsDao eventsDao;
    private final SessionDao sessionDao;
    private final SessionService sessionService;
    private final UserService userService;
    private final MailService mailService;
    private static final Logger LOGGER = LoggerFactory.getLogger(EventsServiceImpl.class);

    static class PlayerInfo {
        final User user;
        final double score;
        PlayerInfo(User u, double s) { user = u; score = s; }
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
    public EventsServiceImpl(final EventsDao eventsDao, final SessionDao sessionDao, UserService userService, SessionService sessionService,
                             MailService mailService) {
        this.eventsDao = eventsDao;
        this.sessionDao = sessionDao;
        this.userService = userService;
        this.sessionService = sessionService;
        this.mailService = mailService;
    }

    @Override
    public List<Events> findEventsBySessionId(long sessionId, int page, int pageSize) {
        int pageIndex = Math.max(page, 1) - 1;

        return eventsDao.findEventsBySessionId(sessionId, pageIndex, pageSize);
        }


//    @Override
//    public Map<String,List<Events>> getAllEventsByUserId(UUID userId){
//
//        List<Events> eventList = eventsDao.getAllEventsByUserId(userId);
//
//        Map<String, List<Events>> result = new HashMap<>();
//        result.put("past", eventList.stream().filter(e -> e.isFinished() && !e.isAlreadyUploaded()).toList());
//        result.put("upcoming", eventList.stream().filter(e -> !e.isFinished()).toList());
//        result.put("already_uploaded", eventList.stream().filter(Events::isAlreadyUploaded).toList());
//
//        return result;
//    }

    @Override
    public List<Events> getUpcomingEventsByUserId(UUID u, int page, int pageSize) {
        return eventsDao.getUpcomingEventsByUserId(u, page, pageSize);
    }
    @Override
    public List<Events> getPastEventsByUserId(UUID u, int page, int pageSize) {
        return eventsDao.getPastEventsByUserId(u, page, pageSize);
    }
    @Override
    public List<Events> getUploadedEventsByUserId(UUID u, int page, int pageSize) {
        return eventsDao.getUploadedEventsByUserId(u, page, pageSize);
    }


    @Override
    public List<Events> findEventsBySessionIdAndFinished(long sessionId, int page, int pageSize, boolean finished) {

        int pageIndex = Math.max(page, 1) - 1;
        return eventsDao.findEventsBySessionIdAndFinished(sessionId, pageIndex, pageSize, finished);
    }

    @Override
    public Optional<Events> createEvents(long sessionId,UUID creator, Timestamp eventDate, String eventLocation, int maxAttendees, int winner) {

        LOGGER.info("Creating new group for session {} in {}, scheduled for {}, created by {}",
                sessionId, eventLocation, eventDate, creator);

        List<User> competitors = sessionService.getSesionParticipants(sessionId);
        String groupName = sessionService.findSessionById(sessionId)
                .map(Session::getGroupName)
                .orElseThrow(() -> new SessionNotFoundException("SESSION NOT FOUND"));
        for (User competitor : competitors) {
            String userLanguage = userService.getLanguage(competitor.getU_id());
            Locale locale = Locale.forLanguageTag(userLanguage);

            mailService.sendNewEventEmail(competitor.getMail(), groupName, eventLocation,
                    eventDate, maxAttendees, sessionId, locale);
        }
         Optional<Events> e =eventsDao.createEvents(sessionId, eventDate, eventLocation, maxAttendees, winner,0);
        addUserToEvent(e.get().getEv_id(),sessionId,creator);
        return e;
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
                .orElseThrow(() -> new SessionNotFoundException("SESSION NOT FOUND"));

        Map<Integer,List<User>> t;
        t = eventsDao.getTeams(eventId, s);
        return (t.containsKey(1) && !t.get(1).isEmpty()) && (t.containsKey(2) && !t.get(2).isEmpty());
    }

    @Override
    public void addUserToEvent(long eventId, UUID uId, Sports sport) {
        if (eventsDao.isInEvent(eventId, uId)) {
            LOGGER.warn("User {} already in event {}", uId, eventId);
            return;
        }

        //TODO excepción custom?
        LOGGER.info("Adding user {} to event {} (sport: {})", uId, eventId, sport);
        Events ev = eventsDao.getEvent(eventId)
                .orElseThrow(() ->
                        new EventNotFoundException("EVENT NOT FOUND"));

        int max = ev.getMax_participants();

        // 2) Cuento cuántos ya hay
        int current = eventsDao.countParticipants(eventId);

        // 3) Si no cabe, lanzo excepción
        if (current >= max) {
            LOGGER.info("Participants limit exceeded for event {} ({}/{})", uId, eventId, sport);
            throw new ParticipantLimitExceededException(
                    "More than " + max + " participants");
        }

        // Todo ver porque esto igualmente lo esta cargando ?
        eventsDao.addUserToEvent(eventId, uId, sport);
        LOGGER.info("User {} added correctly to event {}", uId, eventId);
    }

    @Override
    public void addParticipantsToEvent(long eventId, List<UUID> uIds, Sports sport) {
        // 1) Recupero el evento por su ID
        Events ev = eventsDao.getEvent(eventId)
                .orElseThrow(() -> new EventNotFoundException("EVENT NOT FOUND"));

        int max       = ev.getMax_participants();
        int current   = eventsDao.countParticipants(eventId);

        // 2) Validación de cupo
        if (current + uIds.size() > max) {
            throw new ParticipantLimitExceededException(
                    "More than " + max + " participants");
        }

        // 3) Agrego uno a uno (ya valida duplicados y cupo en addUserToEvent)
        for (UUID u : uIds) {
            addUserToEvent(eventId, u, sport);
        }
    }



    @Override
    public void addUserToEvent(long eventId, long sessionId, UUID uId) {
        Optional<Session> s = sessionService.findSessionById(sessionId);
        s.ifPresent(session -> addUserToEvent(eventId, uId, session.getSport()));
    }



    @Override
    public void saveFootballPlayerStats(long eventId, long sessionId, UUID userId, int goals, int assists, int teams, String card_status, int minutes_played) {

        String eventLocation = eventsDao.getEventLocation(eventId);
        int participantsAmount = eventsDao.countParticipants(eventId);

        User competitor = userService.findUserById(userId)
                .orElseThrow(() -> new UserNotFoundException("USER NOT FOUND"));
        String competitorMail = competitor.getMail();
        Timestamp eventDate = eventsDao.getEventDate(eventId);

        // Obtenemos el idioma del usuario y lo formateamos a Locale
        String userLanguage = userService.getLanguage(competitor.getU_id());
        Locale locale = Locale.forLanguageTag(userLanguage);

        mailService.sendEventStatsEmail(competitorMail, eventLocation, eventDate, participantsAmount, sessionId, eventId, locale);
        eventsDao.saveFootballPlayerStats(eventId, userId, goals, assists, teams, card_status, minutes_played);
    }

    @Override
    @Transactional
    public void saveTennisPlayerStats(long eventId, long sessionId, List<TennisEventStat> stats, int winTeam) {

        LOGGER.info("SAVING TENNIS STATS {}",stats);
        for (TennisEventStat s : stats){
            saveTennisPlayerStats(
                    s.getEv_id(), sessionId, s.getU_id(),s.getAces(),s.getSet_1_games_won(),s.getSet_2_games_won(),
                    s.getSet_3_games_won(),s.getSet_4_games_won(),s.getSet_5_games_won(),s.getDouble_faults(),s.getTeam()
            );
        }
        saveWinningTeam(eventId, winTeam);
        setAlreadyUploaded(eventId);
    }

    @Override
    public void saveTennisPlayerStats(long evId, long sessionId, UUID userId, int aces, Integer set1GamesWon, Integer set2GamesWon, Integer set3GamesWon, Integer set4GamesWon, Integer set5GamesWon, int doubleFaults, int team) {
        Optional<User> u = userService.findUserById(userId);
        if(u.isEmpty()){
            return;
        }
        User competitor = u.get();

        String eventLocation = eventsDao.getEventLocation(evId);
        int participantsAmount = eventsDao.countParticipants(evId);
        Timestamp eventDate = eventsDao.getEventDate(evId);

        String competitorMail = competitor.getMail();

        // Obtenemos el idioma del usuario y lo formateamos a Locale
        String userLanguage = userService.getLanguage(competitor.getU_id());
        Locale locale = Locale.forLanguageTag(userLanguage);

        mailService.sendEventStatsEmail(competitorMail, eventLocation, eventDate, participantsAmount, sessionId, evId, locale);
        eventsDao.saveTennisPlayerStats(evId, userId, set1GamesWon, set2GamesWon,set3GamesWon,set4GamesWon,set5GamesWon,aces,doubleFaults,team);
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
    public void saveTeams(long eventId, long sessionId, Map<Integer, List<UUID>> teams) {
        Sports s = sessionService.findSessionById(sessionId).orElseThrow(() -> new SessionNotFoundException("SESSION NOT FOUND")).getSport();
        try {
            eventsDao.saveTeams(eventId, teams, s);
        }
        catch (Exception e) {
            throw new EventNotFoundException("EVENT NOT FOUND");
        }
        Events e = eventsDao.getEvent(eventId).orElseThrow(() -> new EventNotFoundException("EVENT NOT FOUND"));
        if(e.isInvalid()){
            eventsDao.setInvalidEvent(eventId, false);
        }
    }

    @Override
    public Teams getTeams(long eventId) {
        return new Teams(eventsDao.getTeams(eventId));
    }

    @Override
    public Teams getTeams(long eventId, long sessionId){
        Sports s = sessionService.findSessionById(sessionId).orElseThrow(() -> new SessionNotFoundException("SESSION NOT FOUND")).getSport();
        return new Teams(eventsDao.getTeams(eventId,s));
    }


    @Override
    public List<UserWithStats<? extends EventStat>> getEventStatsWithUser(long eventId, long sessionId) {
        Sports s = sessionService.findSessionById(sessionId).orElseThrow(() -> new SessionNotFoundException("SESSION NOT FOUND")).getSport();
        return eventsDao.getEventUsersWithStats(eventId,s);
    }

    @Override
    public List<SessionFootballStats> getSessionFootballStatsByEvent(long eventId) {
        return eventsDao.getSessionFootballStatsByEvent(eventId);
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
        Sports s = sessionService.findSessionById(sessionId).orElseThrow(() -> new SessionNotFoundException("SESSION NOT FOUND")).getSport();
        return getSportEventStatsWithUser(eventId,sessionId,s);

    }

    @Override
    public  TeamsWithStats getTeamsWithStats(long eventId, Sports sports) {

        Map<Integer, List<UserWithStats<? extends EventStat>>> map = new HashMap<>();
        List<UserWithStats<? extends EventStat>> users = eventsDao.getEventUsersWithStats(eventId, sports);
        for (UserWithStats<? extends EventStat> u : users) {
            int teamId = u.getEvent().getTeam();
            map.computeIfAbsent(teamId, k -> new ArrayList<>()).add(u);
        }
        return new TeamsWithStats(map);
    }

    @Override
    public TeamsWithStats getTeamsWithStats(long eventId, long sessionId) {
        Sports s = sessionService.findSessionById(sessionId).orElseThrow(() -> new SessionNotFoundException("SESSION NOT FOUND")).getSport();
        return getTeamsWithStats(eventId, s);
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
        TeamsWithStats peopleWithStats = getTeamsWithStats(eventId, Sports.TENNIS);
        boolean isDoubles = peopleWithStats.getTeam(1).size() > 1 || peopleWithStats.getTeam(2).size() > 1;

        for (int i = 0; i < userIds.size(); i++) {
            UUID userId = UUID.fromString(userIds.get(i));
            int teamIndex = i < peopleWithStats.getTeam(1).size() ? 0 : 1;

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

        /// TODO MOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOODULARIZAR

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
    public void saveFootballPlayerStats(long eventId, long sessionId, List<FootballEventStat> stats, int winTeam){
        LOGGER.info("Saving footbal stats for event {}, winning team: {}", eventId, winTeam);
        for (FootballEventStat stat : stats) {
            saveFootballPlayerStats(stat.getEv_id(), sessionId, stat.getU_id(), stat.getGoals(), stat.getAssists(), stat.getTeam(), stat.getCardStatus(), stat.getMinutesPlayed());
        }
        saveWinningTeam(eventId, winTeam);
        setAlreadyUploaded(eventId);
        LOGGER.info("Stats saved correctly for event {}", eventId);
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
    public void duplicateEvent(long eventId, Timestamp scheduledAtAsTimestamp, long sessionId, UUID userId) {
        Events e = eventsDao.getEvent(eventId).orElseThrow(() -> new EventNotFoundException("EVENT NOT FOUND"));
        Optional<Events> newEvent = createEvents(sessionId,userId,scheduledAtAsTimestamp,e.getLocation(),e.getMax_participants(),0);
        if(newEvent.isEmpty()){
            LOGGER.error("Error creating new event");
            throw new RuntimeException("Error creating new event");
        }

        List<User> competitors = sessionService.getSesionParticipants(sessionId);
        String groupName = sessionService.findSessionById(sessionId)
                .map(Session::getGroupName)
                .orElseThrow(() -> new SessionNotFoundException("SESSION NOT FOUND") );
        for (User competitor : competitors) {
            String userLanguage = userService.getLanguage(competitor.getU_id());
            Locale locale = Locale.forLanguageTag(userLanguage);
            String competitorMail = competitor.getMail();

            mailService.sendNewEventEmail(competitorMail, groupName, e.getLocation(),
                    scheduledAtAsTimestamp, e.getMax_participants(), sessionId, locale);
        }

        addUserToEvent(newEvent.get().getEv_id(),sessionId,userId);
    }

    @Override
    public void editEvent(long eventId, long sessionId,  Timestamp scheduledAtAsTimestamp, String location, int maxParticipants) {

        Session session = sessionService.findSessionById(sessionId)
                .orElseThrow(() -> new SessionNotFoundException("SESSION NOT FOUND"));

        String groupName = session.getGroupName();

        String creator = sessionDao.getSessionCreator(sessionId).getMail();

        Sports sport = session.getSport();

        List<User> getEventParticipants = eventsDao.getEventParticipants(eventId, sessionId, sport);
        for (User competitor : getEventParticipants) {
            String competitorEmail = competitor.getMail();

            String userLanguage = userService.getLanguage(competitor.getU_id());
            Locale locale = Locale.forLanguageTag(userLanguage);
            mailService.sendEditedEventEmail(competitorEmail, groupName, location, scheduledAtAsTimestamp, maxParticipants, creator, locale);
        }

        LOGGER.info("EDITING EVENT WITH ID {}", eventId);
        eventsDao.editEvent(eventId, scheduledAtAsTimestamp, location, maxParticipants);
    }

    @Override
    public void cancelEvent(long sessionId, long eventId) {

        Session session = sessionService.findSessionById(sessionId)
                .orElseThrow(() -> new SessionNotFoundException("SESSION NOT FOUND"));

        String groupName = session.getGroupName();
        Sports sport = session.getSport();

        String eventLocation = eventsDao.getEventLocation(eventId);
        Timestamp eventDate = eventsDao.getEventDate(eventId);

        List<User> getEventParticipants = eventsDao.getEventParticipants(eventId, sessionId, sport);
        for (User competitor : getEventParticipants) {
            String competitorEmail = competitor.getMail();

            String userLanguage = userService.getLanguage(competitor.getU_id());
            Locale locale = Locale.forLanguageTag(userLanguage);
            mailService.sendCanceledEventEmail(competitorEmail, groupName, eventLocation, eventDate, sessionId, locale);
        }

        LOGGER.info("DELETING EVENT WITH ID {}", eventId);
        eventsDao.cancelEvent(sessionId, eventId);
    }

    @Override
    public void finishScheduledEvents() {
        eventsDao.finishScheduledEvents();
    }

    @Override
    public void finishEvent(long sessionId, long eventId) {
        if(!isValidEvent(eventId,sessionId)){
            LOGGER.error("Event {} is not valid", eventId);
            eventsDao.setInvalidEvent(eventId, true);
        }
        else{
            eventsDao.finishEvent(sessionId,eventId);
        }

    }


}
