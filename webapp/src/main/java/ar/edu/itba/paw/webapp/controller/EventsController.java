package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.auth.PawAuthUser;
import ar.edu.itba.paw.interfaces.exceptions.ParticipantLimitExceededException;

import ar.edu.itba.paw.webapp.form.*;
import ar.edu.itba.paw.webapp.form.stats.*;
import ar.edu.itba.paw.webapp.utils.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
    private final SessionService sessionService;
    private final UserService userService;
    private final RequestsService requestService;
    private final TeamAssignmentService teamAssignmentService;
    private static final int NO_WINNERS = 0;
    private static final Logger LOGGER = LoggerFactory.getLogger(EventsController.class);


    @Autowired
    public EventsController(EventsService eventsService, SessionService sessionService, UserService userService,
                            RequestsService requestService, TeamAssignmentService teamAssignmentService) {
        this.eventsService = eventsService;
        this.sessionService = sessionService;
        this.userService = userService;
        this.requestService = requestService;
        this.teamAssignmentService = teamAssignmentService;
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

        eventsService.duplicateEvent(eventId, form.getScheduledAtAsTimestamp(), sessionId, Utils.getLoggedUser().getU_id());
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

        eventsService.editEvent(eventId, sessionId,  form.getScheduledAtAsTimestamp(), form.getLocation(), form.getMax_participants());
        return new ModelAndView("redirect:/session/" + sessionId + "/events/");
    }

    private Optional<PawAuthUser> getPawAuthUser(long sessionId, ModelAndView mav) {
        Optional<PawAuthUser> authOpt = Utils.getOptionalLoggedUser();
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
    public ModelAndView getSubmitStats(@PathVariable("sessionId") long sessionId,
                                       @PathVariable("eventId") long eventId) {
        if (!eventsService.isValidEvent(eventId, sessionId)) {
            return new ModelAndView("redirect:/session/{sessionId}/events/?error=event.error.invalid");
        }

        ModelAndView mav = new ModelAndView("sports/sportMatch");
        Session s = sessionService.findSessionById(sessionId).get();
        mav.addObject("session", s);
        mav.addObject("event",  eventsService.getEventDetails(eventId).get());
        mav.addObject("eventId", eventId);


        ///TODO PREGUNTAR mandar mail por esto
        /// tengo entendido que lo que no podes hacer es con algo que te trae el service llamar a otro service
        /// Pero aca estoy llamando a un metodo de webappUtils asi que esperaria que este bien
        mav.addObject("statsFormList", Utils.getHelperMap().get(s.getSport()).get());
        //Map<Integer,List<UserWithStats<? extends EventStat>>> teams = eventsService.getTeamsWithStats(eventId,sessionId);
        TeamsWithStats t = eventsService.getTeamsWithStats(eventId,sessionId);
        mav.addObject("team1", t.getTeam(1));
        mav.addObject("team2", t.getTeam(2));
        return mav;
    }



    @RequestMapping(value = "/{eventId}/assignTeams", method = RequestMethod.GET)
    public ModelAndView assignTeams(@PathVariable long sessionId,
                                    @PathVariable long eventId) {

        ModelAndView mav = new ModelAndView("events/TeamAssignment")
                .addObject("sessionId", sessionId)
                .addObject("eventId",   eventId);


        Optional<PawAuthUser> loggedUserOpt = Utils.getOptionalLoggedUser();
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


        List<User> unSelected = teamAssignmentService.getSessionParticipantsNotInMatch(sessionId, eventId);
        mav.addObject("unSelected", unSelected);

        if (detailsOpt.isPresent() && loggedUserOpt.isPresent()) {
//            Session session = detailsOpt.get().getSession();
//            UUID userId = loggedUserOpt.get().getU_id();
            ta = teamAssignmentService.buildBase(eventId, sessionId);
            taWithTeams = teamAssignmentService.buildFull(eventId, sessionId);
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

            List<User> all = teamAssignmentService.getSessionParticipantsNotInMatch(sessionId, eventId);
            mav.addObject("notAssignedParticipants", all);
        }

        eventsService.getEventDetails(eventId).ifPresent(e -> mav.addObject("event", e));
        return mav;
    }

    @RequestMapping(value = "/{eventId}/join", method = RequestMethod.POST)
    public ModelAndView joinTeam(@PathVariable long eventId, @PathVariable String sessionId, @RequestParam Sports sport){
        ModelAndView mav = new ModelAndView("redirect:/session/" + sessionId + "/events/");
        eventsService.addUserToEvent(eventId, Utils.getLoggedUser().getU_id(), sport);
        return mav;
    }

    //Todo tiene que estas protegido solo para el creador de la sesion
    @RequestMapping(value = "/{eventId}/addPlayersToMatch", method = RequestMethod.POST)
    public ModelAndView addPlayersToMatch(
            @PathVariable String sessionId,
            @PathVariable long eventId,
            @RequestParam("newParticipants") List<UUID> newParticipants,
            @RequestParam Sports sport) {

//        try {
//            newParticipants.forEach(u ->
//                    eventsService.addUserToEvent(eventId, u, sport)
//            );
//        } catch (ParticipantLimitExceededException ex) {
//            return new ModelAndView(
//                    "redirect:/session/" + sessionId
//                            + "/events/" + eventId + "/assignTeams?error=participant.limit");
//        }
//        return new ModelAndView(
//                "redirect:/session/" + sessionId
//                        + "/events/" + eventId + "/assignTeams?added=" + newParticipants.size());

        newParticipants.forEach(u ->
                eventsService.addUserToEvent(eventId, u, sport)
        );

        return new ModelAndView("redirect:/session/" + sessionId
                + "/events/" + eventId + "/assignTeams?added=" + newParticipants.size());
    }

    @RequestMapping(value = "/{eventId}/details", method = RequestMethod.GET)
    public ModelAndView getDetails(@PathVariable("sessionId") long sessionId,
                                   @PathVariable("eventId") long eventId) {

        Session s = sessionService.findSessionById(sessionId).get();
        ModelAndView mav = new ModelAndView("events/finishedDetails/sportDetails");
        mav.addObject("sessionId",sessionId);
        mav.addObject("sport", s.getSport());
        TeamsWithStats peopleWithStats = eventsService.getTeamsWithStats(eventId,sessionId);
        mav.addObject("team1", peopleWithStats.getTeam(1));
        mav.addObject("team2", peopleWithStats.getTeam(2));
        return mav;
    }


    @RequestMapping(value = "/{eventId}/saveTeams", method = RequestMethod.POST)
    public ModelAndView saveTeams(@PathVariable("sessionId") long sessionId, @PathVariable("eventId") long eventId,
            @RequestParam("assignments") List<String> assignments) {

        Optional<SessionDetails> detailsOpt = sessionService.findSessionDetailsById(sessionId);
        if (detailsOpt.isPresent()) {
            Session session = detailsOpt.get().getSession();
            eventsService.saveTeams(eventId, assignments, Utils.getTeamsMapper(), session.getSport());
        }

        return new ModelAndView("redirect:/session/" + sessionId + "/events/" + eventId + "/assignTeams");
    }

    @RequestMapping(value = "/create", method = RequestMethod.GET)
    public ModelAndView createEventForm(@ModelAttribute("eventCreateForm") final EventsCreateForm form,
            @PathVariable("sessionId") long sessionId) {

        ModelAndView mav = new ModelAndView("events/createEvents");
        Session s = sessionService.findSessionById(sessionId).get();
        mav.addObject("sport", s.getSport());
        return mav;
    }

    @RequestMapping(value = "/create", method = RequestMethod.POST)
    public ModelAndView createEvent(@Valid @ModelAttribute("eventCreateForm") final EventsCreateForm form,
            final BindingResult errors, RedirectAttributes redirectAttributes,
            @PathVariable long sessionId) {

        if (errors.hasErrors()) {
            return createEventForm(form, sessionId);
        }

        ModelAndView mav;

        /// TODO esto no se quien lo hizo pero se me hace raro. no lo deberia chequear el form automaticamente?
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
            Optional<Events> e = eventsService.createEvents(sessionId, Utils.getLoggedUser().getU_id(), eventTimestamp, form.getLocation(), form.getMax_participants(),
                    NO_WINNERS);
            LOGGER.info("Created event for session {} with id {}", sessionId, e.get().getEv_id());
            return new ModelAndView("redirect:/session/" + sessionId + "/events/");
        }

        /// TODO no me gusta cachear aca
        catch (Exception e) {
            LOGGER.error("ERROR CREATING EVENT: ", e);
            mav = new ModelAndView("events/createEvents");
            mav.addObject("sessionId", sessionId);
            mav.addObject("errorMessage", "Error creating event: " + e.getMessage());
            return mav;
        }
    }


    /// TODO no puede ser que se llame uno getDetails y uno submitTENNISStats. tiene que ser consistente
    @RequestMapping(value = "/{eventId}/submitStats", method = RequestMethod.POST)
    public ModelAndView submitFootballStats(@PathVariable("sessionId") long sessionId, @PathVariable("eventId") long eventId,
                                            @Valid @ModelAttribute("fStatsFormList") FStatsFormList form,
                                            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return new ModelAndView("redirect:/session/" + sessionId + "/events/" + eventId + "/getDetails");
        }
        eventsService.saveFootballPlayerStats(eventId, sessionId, toModelList(form, eventId), form.getWinTeam());

        return new ModelAndView("redirect:/session/" + sessionId + "/events/");
    }


    /// TODO PREGUNTAR MANDAR MAIL hay que ver si es logica en el controller. yo al service no le puedo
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
            return getSubmitStats(sessionId, eventId);
        }
        eventsService.saveTennisPlayerStats(eventId, sessionId, toModelList(form,eventId), form.getWinTeam());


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

    @ExceptionHandler(ParticipantLimitExceededException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ModelAndView handleParticipantLimit(
            ParticipantLimitExceededException ex,
            @PathVariable String sessionId,
            @PathVariable long eventId) {
        return new ModelAndView("redirect:/session/" + sessionId
                + "/events/" + eventId + "/assignTeams?error=participant.limit");
    }



    @RequestMapping(value = "/{eventId}/viewTeams", method = RequestMethod.GET)
    public ModelAndView viewTeams(@PathVariable("sessionId") long sessionId,
                                  @PathVariable("eventId") long eventId,
                                  @ModelAttribute("loggedUser") final User loggedUser) {

        ModelAndView mav = new ModelAndView("events/viewTeams");
        Events eventOptional = eventsService.getEventDetails(eventId).get();
        Teams t = eventsService.getTeams(eventId, sessionId);
        mav.addObject("team1", t.getTeam(1));
        mav.addObject("team2", t.getTeam(2));
        mav.addObject("event", eventOptional);
        mav.addObject("sessionId", sessionId);
        return mav;
    }

}
