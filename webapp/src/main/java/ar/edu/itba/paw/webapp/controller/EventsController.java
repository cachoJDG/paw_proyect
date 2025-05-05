package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.auth.PawAuthUser;
import ar.edu.itba.paw.interfaces.exceptions.ParticipantLimitExceededException;

import ar.edu.itba.paw.webapp.form.*;
import ar.edu.itba.paw.webapp.utils.WebappUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.validation.Valid;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;


@Controller
@RequestMapping("/session/{sessionId}/events")
public class EventsController {
    private final EventsService eventsService;
    private final MailService mailService;
    private final SessionService sessionService;
    private final UserService userService;
    private final RequestsService requestService;
    private static final int NO_WINNERS = 0;
    private static final Logger LOGGER = LoggerFactory.getLogger(EventsController.class);


    @Autowired
    public EventsController(EventsService eventsService, SessionService sessionService, MailService mailService,
                            UserService userService, RequestsService requestService) {
        this.eventsService = eventsService;
        this.sessionService = sessionService;
        this.mailService = mailService;
        this.userService = userService;
        this.requestService = requestService;
    }

    @RequestMapping(value = "/", method = RequestMethod.GET)
    public ModelAndView listEvents(@ModelAttribute("duplicateEventForm") final DuplicateEventForm duplicateEventForm,
                                   @PathVariable("sessionId") long sessionId,
                                   @RequestParam(value = "page", defaultValue = "1") int page,
                                   @RequestParam(value = "pageSize", defaultValue = "7") int pageSize,
                                   @RequestParam(value = "error", required = false) String error) {

        ModelAndView mav = new ModelAndView("events/AllEvents");
        if (error != null) mav.addObject("error", error);

        final Optional<PawAuthUser> authOpt = getPawAuthUser(sessionId, mav);
        if (authOpt.isEmpty()) {
            mav.addObject("isCreator", false);
            mav.addObject("isUserInSession", false);
            mav.addObject("events_joined_by_user", null);
        }
        LOGGER.error("Numeros de Pagina: {} {}",page, pageSize );
//        mav.addObject("events", eventsService.findEventsBySessionId(sessionId, page, pageSize));
        mav.addObject("upcomingEvents", eventsService.findEventsBySessionIdAndFinished(sessionId, page, pageSize, false));
        mav.addObject("pastEvents", eventsService.findEventsBySessionIdAndFinished(sessionId, page, pageSize, true));

        mav.addObject("currentPage", page);
        mav.addObject("pageSize",    pageSize);
        mav.addObject("players_joined", eventsService.getPlayersJoined(sessionId));
        mav.addObject("playersList", sessionService.getSesionParticipants(sessionId));


        sessionService.findSessionDetailsById(sessionId).ifPresent(details -> {
            Session s = details.getSession();
            mav.addObject("s_location", s.getLocation());
            mav.addObject("s_date_created", s.getDate_created());
            mav.addObject("s_maxPlayers", s.getMax_players());
            mav.addObject("s_description", s.getDescription());
            mav.addObject("s_players", s.getCurrent_players());
            mav.addObject("s_name", s.getGroupName());
            mav.addObject("isSessionFull", s.getCurrent_players() == s.getMax_players());
            mav.addObject("s_sport",       s.getSport().toString());
            mav.addObject("s_isPrivate",s.getIsPrivate());
            mav.addObject("s_userWithStats", sessionService.getSessionStatsWithUser(sessionId));
        });


        mav.addObject("currentTimeStr", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        mav.addObject("invitations", requestService.getRequests(sessionId));
        return mav;
    }

    @RequestMapping(value = "/{eventId}/duplicate", method = RequestMethod.POST)
    public ModelAndView duplicateEvent(@PathVariable("sessionId") long sessionId,@PathVariable("eventId") long eventId,
                                       @Valid @ModelAttribute("duplicateEventForm") DuplicateEventForm form,
                                       BindingResult bindingResult,
                                       @RequestParam(value = "page", defaultValue = "1") int page,
                                       @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {

        if (bindingResult.hasErrors()) {
            return listEvents(form, sessionId,page, pageSize, "event.duplicate.error");
        }

        /// TODO, Se que gago hizo el GlobalControllerAdvice que ya le inyecta el logged User, pero no se
        /// Como agarrarlo desde aca para pasarselo a la funcion de service

        eventsService.duplicateEvent(eventId, form.getScheduledAtAsTimestamp(), sessionId, WebappUtils.getLoggedUser().getU_id());
        return new ModelAndView("redirect:/session/"
                + sessionId
                + "/events/?page="
                + page
                + "&pageSize="
                + pageSize);
    }

    @RequestMapping(value = "/{eventId}/edit", method = RequestMethod.GET)
    public ModelAndView editEvent(@PathVariable("sessionId") long sessionId,
                                  @PathVariable("eventId") long eventId) {


        ModelAndView mav = new ModelAndView("events/editEvent");

        eventsService.getEventDetails(eventId).ifPresent(event -> {
            EventsCreateForm form = new EventsCreateForm();
            form.setLocation(event.getLocation());

            String dateStr = event.getScheduled_at();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            LocalDateTime dateTime = LocalDateTime.parse(dateStr, formatter);

            form.setScheduledAt(dateTime);
            form.setMax_participants(event.getMax_participants());
            mav.addObject("eventCreateForm", form);
        });

        LOGGER.info("SPORTS SSSSSSS {}",sessionService.findSessionById(sessionId).get().getSport().toString());

        mav.addObject("sessionId", sessionId);
        mav.addObject("eventId", eventId);
        mav.addObject("sport", sessionService.findSessionById(sessionId).get().getSport().toString());
        return mav;
    }

    @RequestMapping(value = "/{eventId}/edit", method = RequestMethod.POST)
    public ModelAndView editEvent(@PathVariable("sessionId") long sessionId, @PathVariable("eventId") long eventId,
                                  @Valid @ModelAttribute("eventCreateForm") EventsCreateForm form,
                                  BindingResult bindingResult){
        if(bindingResult.hasErrors()){
            return editEvent(sessionId, eventId);
        }
        eventsService.editEvent(eventId, form.getScheduledAtAsTimestamp(), form.getLocation(), form.getMax_participants());
        return new ModelAndView("redirect:/session/" + sessionId + "/events/");
    }

    private Optional<PawAuthUser> getPawAuthUser(long sessionId, ModelAndView mav) {
        Optional<PawAuthUser> authOpt = WebappUtils.getOptionalLoggedUser();
        authOpt.ifPresent(auth -> {
            UUID userId = auth.getU_id();
            User creator = sessionService.getSessionCreator(sessionId);
            mav.addObject("isCreator", creator.getU_id().equals(userId));
            mav.addObject("isUserInSession", sessionService.isUserJoinedInSession(userId, sessionId));
            mav.addObject("events_joined_by_user", eventsService.getEventsJoinedByUser(sessionId, userId));
            mav.addObject("creatorEmail", creator.getMail());
        });
        return authOpt;
    }

    @RequestMapping(value = "/{eventId}/cancel", method = RequestMethod.DELETE)
    public ModelAndView cancelEvent(@PathVariable("sessionId") long sessionId, @PathVariable long eventId) {
        eventsService.cancelEvent(sessionId,eventId);
        return new ModelAndView("redirect:/session/" + sessionId + "/events/");
    }

    @RequestMapping(value = "/{eventId}/finish", method = RequestMethod.POST)
    public ModelAndView finishEvent(@PathVariable("sessionId") long sessionId,@PathVariable long eventId) {
        eventsService.finishEvent(sessionId,eventId);
        return new ModelAndView("redirect:/session/" + sessionId + "/events/");
    }


    @RequestMapping(value = "/{eventId}/submitStats", method = RequestMethod.GET)
    public ModelAndView getEvent(@PathVariable("sessionId") long sessionId,
                                 @PathVariable("eventId") long eventId) {
        if (!eventsService.isValidEvent(eventId, sessionId)) {
            return new ModelAndView("redirect:/session/{sessionId}/events/?error=event.error.invalid");
        }

//        Optional<SessionDetails> detailsOpt = sessionService.findSessionDetailsById(sessionId);
        return buildModelForSubmit(sessionId, eventId);
    }



    /// TODO LOGICA AFUERA DEL CONTROLLER
    private ModelAndView buildModelForSubmit(long sessionId, long eventId) {
        return sessionService.findSessionDetailsById(sessionId)
                .map(det -> det.getSession().getSport() == Sports.TENNIS
                        ? buildTennismatch(sessionId, eventId, new TStatsFormList())
                        : buildFootballMatch(sessionId, eventId, new FStatsFormList()))
                .orElseThrow();
    }

    @RequestMapping(value = "/{eventId}/assignTeams", method = RequestMethod.GET)
    public ModelAndView assignTeams(@PathVariable long sessionId,
                                    @PathVariable long eventId) {

        ModelAndView mav = new ModelAndView("events/TeamAssignment")
                .addObject("sessionId", sessionId)
                .addObject("eventId",   eventId);


        Optional<PawAuthUser> loggedUserOpt = WebappUtils.getOptionalLoggedUser();
        TeamAssignment ta = null;
        TeamAssignment taWithTeams = null;
        mav.addObject("addParticipantsForm", new AddParticipantsForm());

        Optional<SessionDetails> detailsOpt = sessionService.findSessionDetailsById(sessionId);
        if (detailsOpt.isPresent()) {
            Session session = detailsOpt.get().getSession();
            String addPath = String.format(
                    "/session/%d/events/%d/addPlayersToMatch?sport=%s",
                    sessionId, eventId,
                    session.getSport().toString()
            );
            mav.addObject("addParticipantsPath", addPath);
        }


        List<User> unSelected = sessionService.getSessionParticipantsNotInMatch(sessionId, eventId);
        mav.addObject("unSelected", unSelected);

        if (detailsOpt.isPresent() && loggedUserOpt.isPresent()) {
//            Session session = detailsOpt.get().getSession();
//            UUID userId = loggedUserOpt.get().getU_id();
            ta = eventsService.buildTeamAssignment(eventId, sessionId);
            taWithTeams = eventsService.buildTeamAssignmentWithTeams(eventId, sessionId);
        }

        loggedUserOpt.flatMap(user -> userService.findUserById(user.getU_id()))
                .ifPresentOrElse(
                        user -> mav.addObject("loggedUser", user),
                        ()   -> mav.addObject("loggedUser", null)
                );

        eventsService.getEventDetails(eventId)
                .ifPresent(e -> mav.addObject("event", e));



        if (ta != null) {
            mav.addObject("team1", ta.getTeam1());
            mav.addObject("team2", ta.getTeam2());
            mav.addObject("unasigned", ta.getUnassigned());
            mav.addObject("team1WithStats", taWithTeams.getTeam1());
            mav.addObject("team2WithStats", taWithTeams.getTeam2());
            mav.addObject("unasignedWithStats", taWithTeams.getUnassigned());

            List<User> all = sessionService.getSessionParticipantsNotInMatch(sessionId, eventId);
            mav.addObject("notAssignedParticipants", all);
        }

        eventsService.getEventDetails(eventId).ifPresent(e -> mav.addObject("event", e));
        return mav;
    }

    @RequestMapping(value = "/{eventId}/join", method = RequestMethod.POST)
    public ModelAndView joinTeam(@PathVariable long eventId, @PathVariable String sessionId, @RequestParam Sports sport){
        ModelAndView mav = new ModelAndView("redirect:/session/" + sessionId + "/events/");
        eventsService.addUserToEvent(eventId, WebappUtils.getLoggedUser().getU_id(), sport);
        return mav;
    }

    //Todo tiene que estas protegido solo para el creador de la sesion
    @RequestMapping(value = "/{eventId}/addPlayersToMatch", method = RequestMethod.POST)
    public ModelAndView addPlayersToMatch(
            @PathVariable String sessionId,
            @PathVariable long eventId,
            @RequestParam("newParticipants") List<UUID> newParticipants,
            @RequestParam Sports sport) {

        try {
            newParticipants.forEach(u ->
                    eventsService.addUserToEvent(eventId, u, sport)
            );
        } catch (ParticipantLimitExceededException ex) {
            return new ModelAndView(
                    "redirect:/session/" + sessionId
                            + "/events/" + eventId + "/assignTeams?error=participant.limit");
        }
        return new ModelAndView(
                "redirect:/session/" + sessionId
                        + "/events/" + eventId + "/assignTeams?added=" + newParticipants.size());

//        newParticipants.forEach(u ->
//                eventsService.addUserToEvent(eventId, u, sport)
//        );
//
//        return new ModelAndView("redirect:/session/" + sessionId
//                + "/events/" + eventId + "/assignTeams?added=" + newParticipants.size());
    }

    @RequestMapping(value = "/{eventId}/details", method = RequestMethod.GET)
    public ModelAndView submitStats(@PathVariable("sessionId") long sessionId,
                                    @PathVariable("eventId") long eventId) {

        Optional<SessionDetails> detailsOpt = sessionService.findSessionDetailsById(sessionId);


        /// TODO esto me huele a logica en el controller, pero no lo voy a tocar xq
        /// le tenes que pasar la url de la view entonces capaz esta bien
        return detailsOpt.map(details -> {
            Session session = details.getSession();
            if (session.getSport() == Sports.TENNIS){
                return seeTennisDetails(sessionId, eventId);
            }else { // es futbol
                return seeFootballDetails(sessionId, eventId);
            }
        }).get();

    }


    @RequestMapping(value = "/{eventId}/saveTeams", method = RequestMethod.POST)
    public ModelAndView saveTeams(@PathVariable("sessionId") long sessionId, @PathVariable("eventId") long eventId,
            @RequestParam("assignments") List<String> assignments) {

        Optional<SessionDetails> detailsOpt = sessionService.findSessionDetailsById(sessionId);
        if (detailsOpt.isPresent()) {
            Session session = detailsOpt.get().getSession();
            eventsService.saveTeams(eventId, assignments, WebappUtils.getTeamsMapper(), session.getSport());
        }

        return new ModelAndView("redirect:/session/" + sessionId + "/events/" + eventId + "/assignTeams");
    }

    @RequestMapping(value = "/create", method = RequestMethod.GET)
    public ModelAndView createEventForm(@ModelAttribute("eventCreateForm") final EventsCreateForm form,
            @PathVariable("sessionId") long sessionId) {

        ModelAndView mav = new ModelAndView("events/createEvents");


        // Get the session to determine sport type
        Optional<Session> sessionOpt = sessionService.findSessionById(sessionId);
        if (sessionOpt.isPresent()) {
            /// TODO, yo le pasaria directamente el sport al jsp y testearia desde adentro
            Session session = sessionOpt.get();
            boolean isFootball = session.getSport() == Sports.FOOTBALL;
            boolean isTennis = session.getSport() == Sports.TENNIS;

            // Add sport flags to the model
            mav.addObject("isFootball", isFootball);
            mav.addObject("isTennis", isTennis);
        }
        return mav;
    }

    @RequestMapping(value = "/create", method = RequestMethod.POST)
    public ModelAndView createEvent(@Valid @ModelAttribute("eventCreateForm") final EventsCreateForm form,
            final BindingResult errors,
            @PathVariable long sessionId) {

        if (errors.hasErrors()) {
            return createEventForm(form, sessionId);
        }

        ModelAndView mav;

        try {
            if (form.getScheduledAt() == null) {
                mav = new ModelAndView("events/createEvents");
                mav.addObject("sessionId", sessionId);
                mav.addObject("errorMessage", "Event date is required.");
                return mav;
            }

            Timestamp eventTimestamp = form.getScheduledAtAsTimestamp();
            if (eventTimestamp == null) {
                mav = new ModelAndView("events/createEvents");
                mav.addObject("sessionId", sessionId);
                mav.addObject("errorMessage", "Invalid event date format.");
                return mav;
            }

            /// TODO crear evento y unirse DESDE EL CONTROLLER me parece
        /// que es logica de negocios

            Optional<Events> e = eventsService.createEvents(sessionId, eventTimestamp, form.getLocation(), form.getMax_participants(),
                    NO_WINNERS);
            eventsService.addUserToEvent(e.get().getEv_id(),sessionId, WebappUtils.getLoggedUser().getU_id());

            LOGGER.info("Created event for session {} with id {}", sessionId, e.get().getEv_id());
            return new ModelAndView("redirect:/session/" + sessionId + "/events/");
        }
        catch (Exception e) {
            LOGGER.error("ERROR CREATING EVENT: ", e);
            mav = new ModelAndView("events/createEvents");
            mav.addObject("sessionId", sessionId);
            mav.addObject("errorMessage", "Error creating event: " + e.getMessage());
            return mav;
        }
    }

    @RequestMapping(value = "/{eventId}/submitWinner", method = RequestMethod.POST)
    public ModelAndView submitWinner(@PathVariable("sessionId") long sessionId, @PathVariable String eventId,
            @RequestParam("winner") int winner) {

        eventsService.saveWinningTeam(Long.parseLong(eventId), winner);
        return new ModelAndView("redirect:/session/" + sessionId + "/events/" + eventId+ "/submitStats");
    }

    /// TODO no puede ser que se llame uno submitStats y uno submitTENNISStats. tiene que ser consistente
    @RequestMapping(value = "/{eventId}/submitStats", method = RequestMethod.POST)
    public ModelAndView submitStats(@PathVariable("sessionId") long sessionId,
            @PathVariable("eventId") long eventId,
            @Valid @ModelAttribute("fStatsFormList") FStatsFormList form,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return new ModelAndView("redirect:/session/" + sessionId + "/events/" + eventId + "/submitStats");
        }
        eventsService.saveFootballPlayerStats(eventId,toModelList(form,eventId), form.getWinTeam());


        // Get all players with stats for this event
        List<UserWithStats<FootballEventStat>> allStats = eventsService.getSportEventStatsWithUser(eventId,sessionId);

        int totalParticipants = allStats.size();

        String eventLocation = eventsService.getEventLocation(eventId);

        // Send email to the event players

        for (UserWithStats<FootballEventStat> stats : allStats) {
            User competitor = userService.findUserById(stats.getUser().getU_id())
                    .orElseThrow(() -> new IllegalArgumentException("User not found"));

            // Obtenemos el idioma del usuario y lo formateamos a Locale
            String userLanguage = userService.getLanguage(competitor.getU_id());
            Locale locale = Locale.forLanguageTag(userLanguage);
            mailService.sendEventStatsEmail(competitor.getMail(), eventLocation, totalParticipants, sessionId, locale);
        }

        return new ModelAndView("redirect:/session/" + sessionId + "/events/");
    }


    /// TODO hay que ver si es logica en el controller. yo al service no le puedo
    /// pasar UN FORMULARIO ESO SEGURO. pero si tengo una lista, de alguna manera la tengo que iterar
    /// para pasarle algo con sentido al service. pero no me gusta tener que iterar en el controller tampoco.
    private List<FootballEventStat> toModelList(FStatsFormList form, long eventId) {
        List<FootballEventStat> statsModels = new ArrayList<>();
        for (FStatsForm stat : form.getStats()) {

            FootballEventStat eventStat = new FootballEventStat(
                    eventId,
                    stat.getUserId(),
                    stat.getGoals(),
                    stat.getAssists(),
                    stat.getTeam(),
                    stat.getCardStatus(),
                    stat.getMinutesPlayed()
            );
            statsModels.add(eventStat);
        }
        return statsModels;
    }

    @RequestMapping(value ="/{eventId}/submitTennisStats", method = RequestMethod.POST)
    public ModelAndView submitTennisStats(@PathVariable("sessionId") long sessionId,
                                          @PathVariable("eventId") long eventId,
                                          @Valid @ModelAttribute("tStatsFormList") TStatsFormList form,
                                          BindingResult bindingResult) {


        if (bindingResult.hasErrors()) {
            return buildTennismatch(sessionId, eventId,form);
        }
        eventsService.saveTennisPlayerStats(eventId,toModelList(form,eventId), form.getWinTeam());


        // Get teams to determine if it's doubles or singles
//
//        boolean isDoubles = peopleWithStats.get(1).size() > 1 || peopleWithStats.get(2).size() > 1;
//
//        // If it's doubles, copy stats for teammates
//        if (isDoubles) {
//            // Handle Team 1 doubles
//            if (peopleWithStats.get(1).size() > 1) {
//                // Copy player 0's stats to player 1 for team 1
//                // No need to modify as we're storing by team in the form
//            }
//
//            // Handle Team 2 doubles
//            if (peopleWithStats.get(2).size() > 1) {
//                // Copy player 2's stats to player 3 for team 2
//                // No need to modify as we're storing by team in the form
//            }
//        }

        // Save the player statistics using the eventsService
//        eventsService.saveTennisPlayerStats(
//                eventId,
//                form.getUserId(),
//                form.getSet1GamesWon(),
//                form.getSet2GamesWon(),
//                form.getSet3GamesWon(),
//                form.getSet4GamesWon(),
//                form.getSet5GamesWon(),
//                form.getAces(),
//                form.getDoubleFaults(),
//                form.getTeam());




        /// TODO SACAR MAILS
        String eventLocation = eventsService.getEventLocation(eventId);
        Map<Integer, List<UserWithStats<? extends EventStat>>> peopleWithStats = eventsService.getTeamsWithStats(eventId, Sports.TENNIS);

        for (List<UserWithStats<? extends EventStat>> teamPlayers : peopleWithStats.values()) {
            for (UserWithStats<? extends EventStat> player : teamPlayers) {
                User competitor = userService.findUserById(player.getUser().getU_id())
                        .orElseThrow(() -> new IllegalArgumentException("User not found"));

                // Obtenemos el idioma del usuario y lo formateamos a Locale
                String userLanguage = userService.getLanguage(competitor.getU_id());
                Locale locale = Locale.forLanguageTag(userLanguage);
                mailService.sendEventStatsEmail(competitor.getMail(), eventLocation, teamPlayers.size(), sessionId, locale);
            }
        }

        return new ModelAndView("redirect:/session/" + sessionId + "/events/");
    }

    private List<TennisEventStat> toModelList(TStatsFormList form, long eventId) {
        List<TennisEventStat> statsModels = new ArrayList<>();
        for (TStatsForm stat : form.getStats()) {

            TennisEventStat eventStat = new TennisEventStat(
                    eventId,
                    stat.getUserId(),
                    stat.getSet1GamesWon(),
                    stat.getSet2GamesWon(),
                    stat.getSet3GamesWon(),
                    stat.getSet4GamesWon(),
                    stat.getSet5GamesWon(),
                    stat.getAces(),
                    stat.getDoubleFaults(),
                    stat.getTeam()
            );
            statsModels.add(eventStat);
        }
        return statsModels;
    }




    private ModelAndView buildFootballMatch(long sessionId, long eventId, FStatsFormList form) {

        Events e = eventsService.getEventDetails(eventId).orElse(null);
        ModelAndView mav = new ModelAndView("events/eventMatch");

        /// TODO, esto no se si esta bien. yo estoy usando un valor que me devuelve el service, pero lo
        /// estoy usando para armar el form. entonces no se si contaria como logica de negocio en el controller


        mav.addObject("fStatsFormList", form);
        mav.addObject("event", e);
        mav.addObject("sessionId", sessionId);
        mav.addObject("eventId",   eventId);

        Map<Integer,List<UserWithStats<? extends EventStat>>> teams =
                eventsService.getTeamsWithStats(eventId, Sports.FOOTBALL);
        mav.addObject("team1",     teams.get(1));
        mav.addObject("team2",     teams.get(2));
        mav.addObject("unasigned", teams.get(0));
        return mav;
    }

    private ModelAndView buildTennismatch(long sessionId, long eventId, TStatsFormList form) {
        ModelAndView mav = new ModelAndView("sports/tennisMatch");
        mav.addObject("event",      eventId);
        mav.addObject("sessionId",  sessionId);
        mav.addObject("tStatsFormList", form);

        Map<Integer,List<UserWithStats<? extends EventStat>>> teams =
                eventsService.getTeamsWithStats(eventId, Sports.TENNIS);
        mav.addObject("team1", teams.get(1));
        mav.addObject("team2", teams.get(2));
        return mav;
    }



    private ModelAndView seeFootballDetails(long sessionId, long eventId) {
        return buildFinishedEventDetails(sessionId, eventId, Sports.FOOTBALL, "events/finishedDetails/footballDetails");
    }

    private ModelAndView seeTennisDetails(long sessionId, long eventId) {
        return buildFinishedEventDetails(sessionId, eventId, Sports.TENNIS, "events/finishedDetails/tennisDetails");
    }

    private ModelAndView buildFinishedEventDetails(long sessionId, long eventId, Sports sport, String viewName) {
        ModelAndView mav = new ModelAndView(viewName);
        mav.addObject("sessionId",sessionId);

        Optional<PawAuthUser> loggedUser = WebappUtils.getOptionalLoggedUser();
        if (loggedUser.isPresent()) {
            userService.findUserById(loggedUser.get().getU_id())
                    .ifPresent(u -> mav.addObject("loggedUser", u));
        } else {
            mav.addObject("loggedUser", null);
        }

        Map<Integer, List<UserWithStats<? extends EventStat>>> peopleWithStats = eventsService.getTeamsWithStats(eventId, sport);
        mav.addObject("team1", peopleWithStats.get(1));
        mav.addObject("team2", peopleWithStats.get(2));

        return mav;
    }

//    @ExceptionHandler(ParticipantLimitExceededException.class)
//    @ResponseStatus(HttpStatus.BAD_REQUEST)
//    public ModelAndView handleParticipantLimit(
//            ParticipantLimitExceededException ex,
//            @PathVariable String sessionId,
//            @PathVariable long eventId) {
//        return new ModelAndView("redirect:/session/" + sessionId
//                + "/events/" + eventId + "/assignTeams?error=participant.limit");
//    }


    //TODO ESTE FUI YO (JUANBA) PERO SINCERAMENTE NO SE SI ESTO ES LOGICA DE NEGOCIO, SI PREGUNTAR ASÍ TA BIEN, ME COPIE DE ARRIBA.
    @RequestMapping(value = "/{eventId}/viewTeams", method = RequestMethod.GET)
    public ModelAndView viewTeams(@PathVariable("sessionId") long sessionId,
                                  @PathVariable("eventId") long eventId,
                                  @ModelAttribute("loggedUser") final User loggedUser) {

        ModelAndView mav = new ModelAndView("events/viewTeams");
        // TODO excepción?

        Events eventOptional = eventsService.getEventDetails(eventId).get();
        Map<Integer, List<User>> teams = eventsService.getTeams(eventId, sessionId);

        mav.addObject("team1", teams.get(1));
        mav.addObject("team2", teams.get(2));
        mav.addObject("event", eventOptional);
        mav.addObject("sessionId", sessionId);

        return mav;
    }


}
