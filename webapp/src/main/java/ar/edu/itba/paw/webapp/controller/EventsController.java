package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.auth.PawAuthUser;
import ar.edu.itba.paw.webapp.form.*;
import ar.edu.itba.paw.webapp.form.user.UserForm;
import ar.edu.itba.paw.webapp.utils.WebappUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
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
    private static final int NO_WINNERS = 0;
    private static final Logger LOGGER = LoggerFactory.getLogger(EventsController.class);


    @Autowired
    public EventsController(EventsService eventsService, SessionService sessionService, MailService mailService,
                            UserService userService) {
        this.eventsService = eventsService;
        this.sessionService = sessionService;
        this.mailService = mailService;
        this.userService = userService;
    }

    @RequestMapping(value = "/", method = RequestMethod.GET)
    public ModelAndView listEvents(@ModelAttribute("duplicateEventForm") final DuplicateEventForm duplicateEventForm,
                                   @PathVariable("sessionId") long sessionId,
                                   @RequestParam(value = "error", required = false) String error) {

        ModelAndView mav = new ModelAndView("events/AllEvents");
        if (error != null) mav.addObject("error", error);

        final Optional<PawAuthUser> authOpt = getPawAuthUser(sessionId, mav);
        if (authOpt.isEmpty()) {
            mav.addObject("isCreator", false);
            mav.addObject("isUserInSession", false);
            mav.addObject("events_joined_by_user", null);
        }

        mav.addObject("events", eventsService.findEventsBySessionId(sessionId));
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
            mav.addObject("s_userWithStats", sessionService.getSessionStatsWithUser(sessionId));
        });


        mav.addObject("currentTimeStr", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        return mav;
    }

    @PostMapping("/{eventId}/duplicate")
    public ModelAndView duplicateEvent(@PathVariable("sessionId") long sessionId,@PathVariable("eventId") long eventId,
                                       @Valid @ModelAttribute("duplicateEventForm") DuplicateEventForm form,
                                       BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return listEvents(form, sessionId,"event.duplicate.error");
        }

        /// TODO, Se que gago hizo el GlobalControllerAdvice que ya le inyecta el logged User, pero no se
        /// Como agarrarlo desde aca para pasarselo a la funcion de service

        eventsService.duplicateEvent(eventId, form.getScheduledAtAsTimestamp(), sessionId, WebappUtils.getLoggedUser().getU_id());
        return new ModelAndView("redirect:/session/" + sessionId + "/events/");
    }

    @GetMapping("/{eventId}/edit")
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

    @PostMapping("/{eventId}/edit")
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

    @DeleteMapping("/{eventId}/cancel")
    public ModelAndView cancelEvent(@PathVariable("sessionId") long sessionId, @PathVariable long eventId) {
        eventsService.cancelEvent(sessionId,eventId);
        return new ModelAndView("redirect:/session/" + sessionId + "/events/");
    }

    @PostMapping("/{eventId}/finish")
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
                        ? buildTennismatch(sessionId, eventId, new TStatsForm())
                        : buildFootballMatch(sessionId, eventId))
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

        Optional<SessionDetails> detailsOpt = sessionService.findSessionDetailsById(sessionId);
        if (detailsOpt.isPresent() && loggedUserOpt.isPresent()) {
            Session session = detailsOpt.get().getSession();
            UUID userId = loggedUserOpt.get().getU_id();
            ta = eventsService.buildTeamAssignment(eventId,userId, session.getSport());
            taWithTeams = eventsService.buildTeamAssignmentWithTeams(eventId,userId, session.getSport());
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

    @GetMapping("/{eventId}/details")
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
        // assignments llega con la pinta ["1:teamA", "2:unassigned", "3:teamB"]


        Optional<SessionDetails> detailsOpt = sessionService.findSessionDetailsById(sessionId);
        if (detailsOpt.isPresent()) {
            Session session = detailsOpt.get().getSession();
            eventsService.saveTeams(eventId, assignments, WebappUtils.getTeamsMapper(), session.getSport());
        }

        return new ModelAndView("redirect:/session/" + sessionId + "/events/");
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

            // Lo muevo al EventsServiceImpl
            List<User> competitors = sessionService.getSesionParticipants(sessionId);

            for (User competitor : competitors) {
                // Obtenemos el idioma del usuario y lo formateamos a Locale
                String userLanguage = userService.getLanguage(competitor.getU_id());
                Locale locale = Locale.forLanguageTag(userLanguage);

                mailService.sendNewEventEmail(competitor.getMail(), form.getLocation(),
                        form.getScheduledAt(), form.getMax_participants(), sessionId, locale);
            }
            // hasta aca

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


        LOGGER.info("CONTROLLER SUBMIT STATS");
        if (bindingResult.hasErrors()) {
            return new ModelAndView("redirect:/session/" + sessionId + "/events/" + eventId + "/submitStats");
        }


        /// TODO MOOOOODULARIZAR
        /// y mas importante, hay que ver si es logica en el controller. yo al service no le puedo
        /// pasar UN FORMULARIO ESO SEGURO. pero si tengo una lista, de alguna manera la tengo que iterar
        /// para pasarle algo con sentido al service. pero no me gusta tener que iterar en el controller tampoco.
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
        eventsService.saveFootballPlayerStats(eventId,statsModels, form.getWinTeam());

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

    @RequestMapping(value ="/{eventId}/submitTennisStats", method = RequestMethod.POST)
    public ModelAndView submitTennisStats(@PathVariable("sessionId") long sessionId,
                                          @PathVariable("eventId") long eventId,
                                          @Valid @ModelAttribute("tStatsForm") TStatsForm form,
                                          BindingResult bindingResult) {


        if (bindingResult.hasErrors()) {
            return buildTennismatch(sessionId, eventId, form);
        }

        // Get teams to determine if it's doubles or singles
        Map<Integer, List<UserWithStats<? extends EventStat>>> peopleWithStats = eventsService.getTeamsWithStats(eventId, Sports.TENNIS);
        boolean isDoubles = peopleWithStats.get(1).size() > 1 || peopleWithStats.get(2).size() > 1;

        // If it's doubles, copy stats for teammates
        if (isDoubles) {
            // Handle Team 1 doubles
            if (peopleWithStats.get(1).size() > 1) {
                // Copy player 0's stats to player 1 for team 1
                // No need to modify as we're storing by team in the form
            }

            // Handle Team 2 doubles
            if (peopleWithStats.get(2).size() > 1) {
                // Copy player 2's stats to player 3 for team 2
                // No need to modify as we're storing by team in the form
            }
        }

        // Save the player statistics using the eventsService
        eventsService.saveTennisPlayerStats(
                eventId,
                form.getUserId(),
                form.getSet1GamesWon(),
                form.getSet2GamesWon(),
                form.getSet3GamesWon(),
                form.getSet4GamesWon(),
                form.getSet5GamesWon(),
                form.getAces(),
                form.getDoubleFaults(),
                form.getTeam());


        String eventLocation = eventsService.getEventLocation(eventId);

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

    private ModelAndView buildFootballMatch(long sessionId, long eventId) {

        Events e = eventsService.getEventDetails(eventId).orElse(null);
        ModelAndView mav = new ModelAndView("events/eventMatch");

        /// TODO, esto no se si esta bien. yo estoy usando un valor que me devuelve el service, pero lo
        /// estoy usando para armar el form. entonces no se si contaria como logica de negocio en el controller


        mav.addObject("fStatsFormList", new FStatsFormList());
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

    private ModelAndView buildTennismatch(long sessionId, long eventId, TStatsForm form) {
        ModelAndView mav = new ModelAndView("sports/tennisMatch");
        mav.addObject("event",      eventId);
        mav.addObject("sessionId",  sessionId);
        mav.addObject("tStatsForm", form);

        Map<Integer,List<UserWithStats<? extends EventStat>>> teams =
                eventsService.getTeamsWithStats(eventId, Sports.TENNIS);
        mav.addObject("team1", teams.get(1));
        mav.addObject("team2", teams.get(2));
        return mav;
    }

// TOdo Iker esto se puede sacar

//    private ModelAndView getModelAndView(@PathVariable("sessionId") long sessionId, @PathVariable("eventId") long eventId,  Optional<SessionDetails> detailsOpt) {
//        return detailsOpt.map(details -> {
//            Session session = details.getSession();
//            if (session.getSport() == Sports.TENNIS) {
//                TStatsForm form = new TStatsForm();
//                form.setSet1GamesWon(Arrays.asList(null, null));
//                form.setSet2GamesWon(Arrays.asList(null, null));
//                form.setSet3GamesWon(Arrays.asList(null, null));
//                form.setSet4GamesWon(Arrays.asList(null, null));
//                form.setSet5GamesWon(Arrays.asList(null, null));
//                form.setAces(Arrays.asList(null, null));
//                form.setDoubleFaults(Arrays.asList(null, null));
//                form.setTeam(Arrays.asList(null, null));
//                return buildTennismatch(sessionId, eventId, form);
//            } else {
//                return buildFootballMatch(sessionId, eventId, new FStatsForm());
//            }
//        }).get();
//    }
//    private TStatsForm mapTennisMatchesToForm(List<TennisEventStat> tennisMatches) {
//        TStatsForm form = new TStatsForm();
//
//        // Clear all lists to avoid appending duplicate data
//        form.getUserId().clear();
//        form.getSet1GamesWon().clear();
//        form.getSet2GamesWon().clear();
//        form.getSet3GamesWon().clear();
//        form.getSet4GamesWon().clear();
//        form.getSet5GamesWon().clear();
//        form.getAces().clear();
//        form.getDoubleFaults().clear();
//        form.getTeam().clear();
//
//        // Populate the form with data from TennisEventStat objects
//        for (TennisEventStat match : tennisMatches) {
//            form.getUserId().add(match.getU_id().toString());
//            form.getSet1GamesWon().add(match.getSet_1_games_won());
//            form.getSet2GamesWon().add(match.getSet_2_games_won());
//            form.getSet3GamesWon().add(match.getSet_3_games_won());
//            form.getSet4GamesWon().add(match.getSet_4_games_won());
//            form.getSet5GamesWon().add(match.getSet_5_games_won());
//            form.getAces().add(match.getAces());
//            form.getDoubleFaults().add(match.getDouble_faults());
//            form.getTeam().add(match.getTeam());
//        }
//
//        return form;
//    }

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


    //TODO ESTE FUI YO (JUANBA) PERO SINCERAMENTE NO SE SI ESTO ES LOGICA DE NEGOCIO, SI PREGUNTAR ASÍ TA BIEN, ME COPIE DE ARRIBA.
    @RequestMapping(value = "/{eventId}/viewTeams", method = RequestMethod.GET)
    public ModelAndView viewTeams(@PathVariable("sessionId") long sessionId,
                                  @PathVariable("eventId") long eventId,
                                  @ModelAttribute("loggedUser") final User loggedUser) {

        // TODO excepción?
        Optional<Events> eventOptional = eventsService.getEventDetails(eventId);
        if (eventOptional.isEmpty()) {
            return new ModelAndView("redirect:/session/" + sessionId + "/events");
        }

        Optional<SessionDetails> detailsOpt = sessionService.findSessionDetailsById(sessionId);

        return detailsOpt.map(details -> {
            Session session = details.getSession();
            if (session.getSport() == Sports.TENNIS){
                final ModelAndView mav = seeTennisTeams(sessionId, eventId);
                mav.addObject("event", eventOptional.get());
                return mav;
            }else { // es futbol

                final ModelAndView mav = seeFootballTeams(sessionId, eventId);
                mav.addObject("event", eventOptional.get());
                return mav;
            }
        }).get();
    }

    // TODO la verdad el deporte es transparente pero me sirve para usar el otro metodo
    private ModelAndView seeFootballTeams(long sessionId, long eventId) {
        return buildFinishedEventDetails(sessionId, eventId, Sports.FOOTBALL, "events/viewTeams");
    }
    private ModelAndView seeTennisTeams(long sessionId, long eventId) {
        return buildFinishedEventDetails(sessionId, eventId, Sports.TENNIS, "events/viewTeams");
    }


}
