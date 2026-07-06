package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.EventsService;
import ar.edu.itba.paw.interfaces.MailService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.interfaces.exceptions.forbidden.AddOthersToEventException;
import ar.edu.itba.paw.interfaces.exceptions.badrequest.EventAlreadyFinished;
import ar.edu.itba.paw.interfaces.exceptions.badrequest.IncorrectSportType;
import ar.edu.itba.paw.interfaces.exceptions.conflict.EventNotFinishedException;
import ar.edu.itba.paw.interfaces.exceptions.conflict.EventStatsAlreadyUploadedException;
import ar.edu.itba.paw.interfaces.exceptions.forbidden.NotSessionCreatorException;
import ar.edu.itba.paw.interfaces.exceptions.notfound.EventNotFoundException;
import ar.edu.itba.paw.interfaces.exceptions.notfound.SessionNotFoundException;
import ar.edu.itba.paw.interfaces.exceptions.notfound.UserNotFoundException;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.event.*;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.models.session.SessionFootballStats;
import ar.edu.itba.paw.persistenceinterface.EventsDao;
import ar.edu.itba.paw.persistenceinterface.SessionDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.itba.paw.interfaces.exceptions.conflict.ParticipantLimitExceededException;

import java.time.LocalDateTime;
import java.util.*;


@Service
public class EventsServiceImpl implements EventsService {
    private final EventsDao eventsDao;
    private final SessionDao sessionDao;
    private final SessionService sessionService;
    private final UserService userService;
    private final MailService mailService;
    private static final Logger LOGGER = LoggerFactory.getLogger(EventsServiceImpl.class);


    @Override
    @Transactional(readOnly = true)
    public Map<Long, Boolean> getEventsJoinedByUser(long sessionId, UUID uId) {
        if(sessionService.isUserJoinedInSession(uId, sessionId)) {
            return eventsDao.getEventsJoinedByUserInSession(sessionId, uId);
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
    @Transactional
    public PaginatedResult<EventsWithScore> getFilteredEventsWithPage(UUID eventId, Long sessionId, UUID joinedBy, String startDate, String endDate, int page, int pageSize) {
        PaginatedResult<Events> evs= eventsDao.getFilteredEventsWithPage(eventId, sessionId, joinedBy, startDate, endDate, page, pageSize);


        //Sports sport = sessionService.findSessionById(sessionId).getSport();


        List<EventsWithScore> eventsWithScores = new ArrayList<>();
        for(Events e : evs.results()) {
            
            //TODO optimize if possible e.getSession().getSport()
            Sports sport = e.getSession().getSport();
            EventScore score = getEventScore(e.getEvId(), e.getSession().getsId());
            eventsWithScores.add(new EventsWithScore(e, score,sport));
        }
        return new PaginatedResult<>(eventsWithScores, evs.totalCount(), evs.totalPages(), evs.pageSize(),evs.currentPage());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Events> findEventsBySessionId(long sessionId, int page, int pageSize) {

        return eventsDao.findEventsBySessionId(sessionId, page, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Session findSessionByEventId(long eventId) {
        Events e = getEventDetails(eventId);
        if(e == null) {
            throw new EventNotFoundException("exception.event.NotFound");
        }
        return e.getSession();
    }


    @Override
    @Transactional(readOnly = true)
    public List<Events> getUpcomingEventsByUserId(UUID u, int page, int pageSize) {
        return eventsDao.getUpcomingEventsByUserId(u, page, pageSize);
    }
    @Override
    @Transactional(readOnly = true)
    public List<Events> getPastEventsByUserId(UUID u, int page, int pageSize) {
        return eventsDao.getPastEventsByUserId(u, page, pageSize);
    }
    @Override
    @Transactional(readOnly = true)
    public List<Events> getUploadedEventsByUserId(UUID u, int page, int pageSize) {
        return eventsDao.getUploadedEventsByUserId(u, page, pageSize);
    }




    @Override
    @Transactional(readOnly = true)
    public List<EventsWithScore> findFinishedEventsWithScoreBySessionId(long sessionId, int page, int pageSize) {
        Session s = sessionService.findSessionById(sessionId);
        if(s == null){
            throw new SessionNotFoundException();
        }
        List<Events> events = findEventsBySessionIdAndFinished(sessionId, page, pageSize,true);
        List<EventsWithScore> eventsWithScores = new ArrayList<>();
        for(Events e : events){
            EventScore score = getEventScore(e.getEvId(),sessionId);
            eventsWithScores.add(new EventsWithScore(e, score));
        }
        return eventsWithScores;
    }

    @Override
    @Transactional(readOnly = true)
    public EventScore getEventScore(long eventId, long sessionId) {
        Session s = sessionService.findSessionById(sessionId);
        if(s == null){
            throw new SessionNotFoundException();
        }
        Events e = eventsDao.getEvent(eventId).orElseThrow(() -> new EventNotFoundException("Event not found for id: " + eventId));
        if (!e.isAlreadyUploaded() && !e.isFinished()) {
            return null;
        }
        Sports sport = s.getSport();
        switch (sport) {
            case TENNIS -> {
                return eventsDao.getTennisEventResult(eventId).orElse(null);
            }
            case FOOTBALL -> {
                return eventsDao.getFootballEventResult(eventId).orElse(null);
            }
        }
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Events> findEventsBySessionIdAndFinished(long sessionId, int page, int pageSize, boolean finished) {
        return eventsDao.findEventsBySessionIdAndFinished(sessionId, page, pageSize, finished);
    }

    @Override
    @Transactional
    public Events createEvents(Long sessionId, UUID creator, LocalDateTime eventDate, String eventLocation, int maxAttendees, Integer winner) {

        LOGGER.info("Creating new group for session {} in {}, scheduled for {}, created by {}",
                sessionId, eventLocation, eventDate, creator);

        List<User> competitors = sessionService.getSesionParticipants(sessionId);
        Session s = sessionService.findSessionById(sessionId);
        if(!s.getCreator().getuId().equals(creator)){
            throw new NotSessionCreatorException("User is not session creator");
        }

        String groupName = s.getGroupName();
        for (User competitor : competitors) {
            String userLanguage = userService.getLanguage(competitor.getuId());
            if (userLanguage == null || userLanguage.isBlank()) {
                userLanguage = "en";   // o el idioma que consideres predeterminado
            }
            Locale locale = Locale.forLanguageTag(userLanguage);
            String competitorEmail = competitor.getMail();
            try {
                mailService.sendNewEventEmail(competitorEmail, groupName, eventLocation,
                    eventDate, maxAttendees, sessionId, locale);
            } catch (Exception ex) {
                LOGGER.error("Failed to send created event email to user: {}.", competitorEmail);
            }
        }
        Events e = eventsDao.createEvents(sessionId, eventDate, eventLocation, maxAttendees, 0, 0L).orElseThrow();
        addUserToEvent(e.getEvId(),sessionId,creator);
        return e;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isInEvent(long eventId, UUID userId,long sessionId) {
        return eventsDao.isInEvent(eventId, userId, sessionService.findSessionById(sessionId).getSport());
    }



    @Override
    @Transactional(readOnly = true)
    public String getEventLocation(long eventId) {
        String location = eventsDao.getEventLocation(eventId);
        if(location == null){
            throw new EventNotFoundException("exception.event.NotFound");
        }
        return location;
    }


    @Override
    @Transactional(readOnly = true)
    public boolean isValidEvent(long eventId, long sessionId) {
        Sports s = sessionService.findSessionById(sessionId).getSport();


        Map<Integer,List<User>> t;
        t = eventsDao.getTeams(eventId, s);
        return (t.containsKey(1) && !t.get(1).isEmpty()) && (t.containsKey(2) && !t.get(2).isEmpty());
    }

    @Override
    @Transactional
    public void addUserToEvent(long eventId, UUID uId, Sports sport) {
        if (eventsDao.isInEvent(eventId, uId,sport)) {
            LOGGER.warn("User {} already in event {}", uId, eventId);
            return;
        }


        Events ev = eventsDao.getEvent(eventId).orElseThrow(() -> new EventNotFoundException("EVENT NOT FOUND"));

        int max = ev.getMaxParticipants();

        // 2) Cuento cuántos ya hay
        int current = eventsDao.countParticipants(eventId);

        // 3) Si no cabe, lanzo excepción
        if (current >= max) {
            LOGGER.error("Participants limit exceeded for event {} ({}/{})", uId, eventId, sport);
            throw new ParticipantLimitExceededException(
                    "More than " + max + " participants");
        }

        eventsDao.addUserToEvent(eventId, uId, sport);
        LOGGER.info("User {} added correctly to event {}", uId, eventId);
    }

    //TODO should i throw an exception for a bad request check?
    //should the resource use a try catch in that case?
    @Override
    @Transactional
    public void addUserListToEvent(long eventId, List<UUID> uIds, UUID currentUserId) {
        Session session = eventsDao.getEvent(eventId).get().getSession();
        Sports sport = session.getSport();
        User creator = session.getCreator();
        if(uIds.size() > 1 && !creator.getuId().equals(currentUserId))
        {
            throw new AddOthersToEventException("Only the session creator can add multiple users to an event");
        }
        for (UUID u : uIds) {
            addUserToEvent(eventId, u, sport);
        }
    }

    @Override
    @Transactional
    public void addParticipantsToEvent(long eventId, List<UUID> uIds, Sports sport) {
        // 1) Recupero el evento por su ID
        Events ev = eventsDao.getEvent(eventId)
                .orElseThrow(() -> new EventNotFoundException("exception.event.NotFound"));

        int max       = ev.getMaxParticipants();
        int current   = ev.getParticipantsCount();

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
    @Transactional
    public void addUserToEvent(long eventId, long sessionId, UUID uId) {
        Session s = sessionService.findSessionById(sessionId);
        addUserToEvent(eventId, uId, s.getSport());
    }

    @Override
    @Transactional
    public void addUserToEvent(long eventId, UUID uId) {
        Session s = findSessionByEventId(eventId);
        addUserToEvent(eventId, uId, s.getSport());
    }


    @Override
    @Transactional
    public void saveFootballPlayerStats(long eventId, long sessionId, UUID userId, int goals, int assists, int teams, String cardStatus, int minutesPlayed) {

        Optional<Events> e = eventsDao.getEvent(eventId);
        if(e.isEmpty()){
            LOGGER.error("Event not found when saving football stats");
            throw new EventNotFoundException("Event not found");
        }
        String eventLocation = e.get().getLocation();
        int participantsAmount = e.get().getParticipantsCount();

        Optional<User> u = userService.findByIdOptional(userId);
        if(u.isEmpty()){
            LOGGER.error("User not found when saving football stats");
            return;
        }
        User competitor = u.get();

        LocalDateTime eventDate = eventsDao.getEventDate(eventId);
        sendEventStatsEmail(competitor, eventLocation, eventDate, participantsAmount, sessionId, eventId);
        eventsDao.saveFootballPlayerStats(eventId, userId, goals, assists, teams, cardStatus, minutesPlayed);
    }

    @Override
    @Transactional
    public void saveTennisPlayerStats(long eventId, long sessionId, List<TennisEventStat> stats, int winTeam) {

        LOGGER.info("SAVING TENNIS STATS {}",stats);
        Events e = getEventDetails(eventId);
        if(e.getSession().getSport() != Sports.TENNIS) {
            throw new IncorrectSportType("Event " + eventId + " is not a tennis event");
        }
        if (!e.isFinished())
        {
            throw new EventNotFinishedException("Event " + eventId + " is not finished yet");
        }
        if(e.isAlreadyUploaded())
        {
            throw new EventStatsAlreadyUploadedException("Stats for event " + eventId + " have already been uploaded");
        }


        for (TennisEventStat s : stats){
            saveTennisPlayerStats(
                    s.getEvent().getEvId(), sessionId, s.getUser().getuId(),s.getAces(),s.getSet1GamesWon(),s.getSet2GamesWon(),
                    s.getSet3GamesWon(),s.getSet4GamesWon(),s.getSet5GamesWon(),s.getDoubleFaults(),s.getTeam()
            );
        }
        saveWinningTeam(eventId, winTeam);
        setAlreadyUploaded(eventId);
    }

    @Override
    @Transactional
    public void saveTennisPlayerStats(long evId, long sessionId, UUID userId, int aces, Integer set1GamesWon, Integer set2GamesWon, Integer set3GamesWon, Integer set4GamesWon, Integer set5GamesWon, int doubleFaults, int team) {
        Optional<User> u = userService.findByIdOptional(userId);
        if(u.isEmpty()){
            LOGGER.error("User not found when saving tennis stats");
            return;
        }
        Optional<Events> e = eventsDao.getEvent(evId);
        if(e.isEmpty()){
            LOGGER.error("Event not found when saving tennis stats");
            throw new EventNotFoundException("Event not found");
        }
        User competitor = u.get();

        String eventLocation = eventsDao.getEventLocation(evId);
        int participantsAmount = eventsDao.countParticipants(evId);
        LocalDateTime eventDate = eventsDao.getEventDate(evId);

        sendEventStatsEmail(competitor, eventLocation, eventDate, participantsAmount, sessionId, evId);
        eventsDao.saveTennisPlayerStats(evId, userId, set1GamesWon, set2GamesWon,set3GamesWon,set4GamesWon,set5GamesWon,aces,doubleFaults,team);
    }

    private void sendEventStatsEmail(User competitor, String eventLocation, LocalDateTime eventDate,
                                     int participantsAmount, long sessionId, long evId) {
        String competitorMail = competitor.getMail();

        // Obtenemos el idioma del usuario y lo formateamos a Locale
        String userLanguage = userService.getLanguage(competitor.getuId());
        Locale locale = Locale.forLanguageTag(userLanguage);
        try {
        mailService.sendEventStatsEmail(competitorMail, eventLocation, eventDate, participantsAmount, sessionId, evId, locale);
        } catch (Exception e) {
            LOGGER.error("Failed to send event stats email to user {}: {}. Retrying one more time.", competitorMail, e.getMessage());
            mailService.sendEventStatsEmail(competitorMail, eventLocation, eventDate, participantsAmount, sessionId, evId, locale);
        }
    }

    @Override
    @Transactional
    public void saveWinningTeam(long eventId, int winner) {
        eventsDao.saveWinningTeam(eventId, winner);
    }

    @Override
    @Transactional(readOnly = true)
    public Events getEventDetails(long eventId) {
        return eventsDao.getEvent(eventId).orElseThrow(() -> new EventNotFoundException("EVENT NOT FOUND"));
    }




    @Override
    @Transactional
    public void saveTeams(long eventId, long sessionId, Map<Integer, List<UUID>> teams) {
        Sports s = sessionService.findSessionById(sessionId).getSport();
        if(eventsDao.getEvent(eventId).isEmpty()){
            throw new EventNotFoundException("EVENT NOT FOUND");
        }
        eventsDao.saveTeams(eventId, teams, s);
        Events e = eventsDao.getEvent(eventId).orElseThrow(() -> new EventNotFoundException("EVENT NOT FOUND"));
        if(e.isInvalid()){
            eventsDao.setInvalidEvent(eventId, false);
        }
    }

    @Override
    @Transactional
    public void saveTeams(long eventId, List<TeamAssignmentNew> teams) {
        long sessionId = eventsDao.getEvent(eventId).get().getSession().getsId();

        Map<Integer, List<UUID>> teamsMap = new HashMap<>();
        for (TeamAssignmentNew team : teams) {
            teamsMap.computeIfAbsent(team.getTeamNumber(), k -> new ArrayList<>());
            teamsMap.get(team.getTeamNumber()).add(team.getUserId());
        }
        saveTeams(eventId, sessionId, teamsMap);
    }


    @Override
    @Transactional(readOnly = true)
    public Teams getTeams(long eventId, long sessionId){
        Sports s = sessionService.findSessionById(sessionId).getSport();
        return new Teams(eventsDao.getTeams(eventId,s));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeamAssignmentNew> getTeams(long eventId) {
        Events e = getEventDetails(eventId);
        Map<Integer, List<User>> teams = eventsDao.getTeams(eventId, e.getSession().getSport());
        List<TeamAssignmentNew> teamAssignments = new ArrayList<>();
        for (Map.Entry<Integer, List<User>> entry : teams.entrySet()) {
            int teamNumber = entry.getKey();
            for (User user : entry.getValue()) {
                teamAssignments.add(new TeamAssignmentNew(user.getuId(), teamNumber));
            }
        }
        return teamAssignments;
    }


    @Override
    @Transactional(readOnly = true)
    public List<UserWithEventStats<? extends EventStat>> getEventStatsWithUser(long eventId, long sessionId) {
        Sports s = sessionService.findSessionById(sessionId).getSport();
        return eventsDao.getEventUsersWithStats(eventId,s);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserWithEventStats<? extends EventStat>> getEventStatsWithUser(long eventId) {
        Events e = getEventDetails(eventId);
        return getEventStatsWithUser(eventId,e.getSession().getsId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SessionFootballStats> getSessionFootballStatsByEvent(long eventId,long sessionId) {
        return eventsDao.getSessionFootballStatsByEvent(eventId,sessionId);
    }


    @Override
    @Transactional(readOnly = true)
    public <T extends EventStat> List<UserWithEventStats<T>> getSportEventStatsWithUser(long eventId, long sessionId, Sports sports) {
        List<UserWithEventStats<? extends EventStat>> allStats = eventsDao.getEventUsersWithStats(eventId, sports);
        List<UserWithEventStats<T>> stats = new ArrayList<>();
        for (UserWithEventStats<? extends EventStat> stat : allStats) {
            @SuppressWarnings("unchecked")
            UserWithEventStats<T> eventStat = (UserWithEventStats<T>) stat;
            stats.add(eventStat);
        }
        return stats;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserWithEventStats<FootballEventStat>> getFootballEventStatsWithUser(long eventId, long sessionId) {
        return getSportEventStatsWithUser(eventId,sessionId,Sports.FOOTBALL);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserWithEventStats<TennisEventStat>> getTennisEventStatsWithUser(long eventId, long sessionId) {
        return getSportEventStatsWithUser(eventId,sessionId,Sports.TENNIS);
    }
    @Override
    @Transactional(readOnly = true)
    public <T extends EventStat> List<UserWithEventStats<T>> getSportEventStatsWithUser(long eventId, long sessionId) {
        Sports s = sessionService.findSessionById(sessionId).getSport();
        return getSportEventStatsWithUser(eventId,sessionId,s);

    }

    @Override
    @Transactional(readOnly = true)
    public  TeamsWithStats getTeamsWithStats(long eventId, Sports sports) {

        Map<Integer, List<UserWithEventStats<? extends EventStat>>> map = new HashMap<>();
        List<UserWithEventStats<? extends EventStat>> users = eventsDao.getEventUsersWithStats(eventId, sports);
        for (UserWithEventStats<? extends EventStat> u : users) {
            int teamId = u.getEventStat().getTeam();
            map.computeIfAbsent(teamId, k -> new ArrayList<>()).add(u);
        }
        return new TeamsWithStats(map);
    }

    @Override
    @Transactional(readOnly = true)
    public TeamsWithStats getTeamsWithStats(long eventId, long sessionId) {
        Sports s = sessionService.findSessionById(sessionId).getSport();
        return getTeamsWithStats(eventId, s);
    }


    @Override
    @Transactional
    public void saveFootballPlayerStats(long eventId, long sessionId, List<FootballEventStat> stats, int winTeam) {
        LOGGER.info("Saving footbal stats for event {}, winning team: {}", eventId, winTeam);
        Events e = getEventDetails(eventId);
        if(e.getSession().getSport() != Sports.FOOTBALL) {
            throw new IncorrectSportType("Event " + eventId + " is not a football event");
        }
        if (!e.isFinished())
        {
            throw new EventNotFinishedException("Event " + eventId + " is not finished yet");
        }
        if(e.isAlreadyUploaded())
        {
            throw new EventStatsAlreadyUploadedException("Stats for event " + eventId + " have already been uploaded");
        }
        for (FootballEventStat stat : stats) {
            saveFootballPlayerStats(stat.getEvent().getEvId(), sessionId, stat.getUser().getuId(), stat.getGoals(), stat.getAssists(), stat.getTeam(), stat.getCardStatus(), stat.getMinutesPlayed());
        }
        saveWinningTeam(eventId, winTeam);
        setAlreadyUploaded(eventId);
        LOGGER.info("Stats saved correctly for event {}", eventId);
    }

    @Override
    @Transactional
    public void setAlreadyUploaded(long eventId) {
        eventsDao.setAlreadyUploaded(eventId);
    }


    @Override
    @Transactional
    public void duplicateEvent(long eventId, LocalDateTime scheduledAtAsTimestamp, Long sessionId, UUID userId) {
        Events e = eventsDao.getEvent(eventId).orElseThrow(() -> new EventNotFoundException("EVENT NOT FOUND"));

        List<User> competitors = sessionService.getSesionParticipants(sessionId);
        String groupName = sessionService.findSessionById(sessionId).getGroupName();
        eventsDao.createEvents(sessionId, scheduledAtAsTimestamp, e.getLocation(), e.getMaxParticipants(), 0, (long) e.getMaxParticipants())
                .orElseThrow(() -> new EventNotFoundException("Failed to duplicate event"));

        for (User competitor : competitors) {
            String userLanguage = userService.getLanguage(competitor.getuId());
            Locale locale = Locale.forLanguageTag(userLanguage);
            String competitorMail = competitor.getMail();
            try {
            mailService.sendNewEventEmail(competitorMail, groupName, e.getLocation(),
                   scheduledAtAsTimestamp, e.getMaxParticipants(), sessionId, locale);
            } catch (Exception ex) {
                LOGGER.error("Failed to send duplicated event email to user {}.", competitorMail);
            }
        }

    }



    @Override
    @Transactional
    public Events editEvent(long eventId, long sessionId, LocalDateTime scheduledAtAsTimestamp, String location, Integer maxParticipants, Boolean hasFinished) {

        Events e = eventsDao.getEvent(eventId).orElseThrow(() -> new EventNotFoundException("Event not found"));
        if(e.isFinished()){
            throw new EventAlreadyFinished("Cannot edit finished event");
        }
        Session session = sessionService.findSessionById(sessionId);
        String groupName = session.getGroupName();
        String creator = sessionDao.getSessionCreator(sessionId).orElseThrow(() -> new UserNotFoundException("Creator Not Found")).getMail();
        Sports sport = session.getSport();

        List<User> getEventParticipants = eventsDao.getEventParticipants(eventId, sessionId, sport);
        for (User competitor : getEventParticipants) {
            String competitorEmail = competitor.getMail();

            String userLanguage = userService.getLanguage(competitor.getuId());
            Locale locale = Locale.forLanguageTag(userLanguage);
            try {
                mailService.sendEditedEventEmail(competitorEmail, groupName, location, scheduledAtAsTimestamp,
                        maxParticipants, creator, sessionId, locale);
            } catch (Exception ex) {
                LOGGER.error("Failed to send edited event email to user: {}.", competitorEmail);
            }
        }
        if(scheduledAtAsTimestamp == null)
        {
            scheduledAtAsTimestamp = e.getScheduledAt();
        }
        if(location == null)
        {
            location = e.getLocation();
        }
        if(maxParticipants == null)
        {
            maxParticipants = e.getMaxParticipants();
        }
        if(hasFinished == null)
        {
            hasFinished = e.isFinished();
        }


        LOGGER.info("EDITING EVENT WITH ID {}", eventId);
        return eventsDao.editEvent(eventId, scheduledAtAsTimestamp, location, maxParticipants, hasFinished);
    }

    @Override
    @Transactional
    public void cancelEvent(long eventId){
        Events e = eventsDao.getEvent(eventId).orElseThrow(() -> new EventNotFoundException("Event not found"));
        cancelEvent(e.getSession().getsId(), eventId);
    }

    @Override
    @Transactional
    public void cancelEvent(long sessionId, long eventId) {

        Session session = sessionService.findSessionById(sessionId);

        String groupName = session.getGroupName();
        Sports sport = session.getSport();

        String eventLocation = eventsDao.getEventLocation(eventId);
        LocalDateTime eventDate = eventsDao.getEventDate(eventId);

        List<User> getEventParticipants = eventsDao.getEventParticipants(eventId, sessionId, sport);
        for (User competitor : getEventParticipants) {
            String competitorEmail = competitor.getMail();

            String userLanguage = userService.getLanguage(competitor.getuId());
            Locale locale = Locale.forLanguageTag(userLanguage);
            try {
                mailService.sendCanceledEventEmail(competitorEmail, groupName, eventLocation, eventDate, sessionId, locale);
            } catch (Exception ex) {
                LOGGER.error("Failed to send canceled event email to user: {}.", competitorEmail);
            }
        }

        LOGGER.info("DELETING EVENT WITH ID {}", eventId);
        eventsDao.cancelEvent(sessionId, eventId);
    }

    @Override
    @Transactional
    public void finishScheduledEvents() {
        List<Events> eventsToFinish = eventsDao.getScheduledEventsToFinish();
        for (Events event : eventsToFinish) {
            finishEvent(event.getSession().getsId(), event.getEvId());
        }
    }

    @Override
    @Transactional
    public boolean finishEvent(long sessionId, long eventId) {
        if (!isValidEvent(eventId, sessionId)) {
            LOGGER.error("Event {} is not valid", eventId);
            eventsDao.setInvalidEvent(eventId, true);
            return false;
        } else {
            eventsDao.finishEvent(sessionId, eventId);
            return true;
        }
    }

}
