package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.event.Events;

import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.models.session.SessionDetails;
import ar.edu.itba.paw.webapp.form.*;
import ar.edu.itba.paw.webapp.form.stats.*;
import ar.edu.itba.paw.webapp.form.user.SaveTeamsForm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;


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

    /// no se donde ponerlo lo pongo aca
    /// TODO SE CALCULAN MAL EL WINRATE EN LA SESSION. SI EMPATAN TE CUENTA COMO QUE PERDISTE
    @RequestMapping(value = "/", method = RequestMethod.GET)
    public ModelAndView listEvents(@ModelAttribute("duplicateEventForm") final DuplicateEventForm duplicateEventForm,
                                   @PathVariable("sessionId") long sessionId,
                                   @RequestParam(value = "page", defaultValue = "1") int page,
                                   @RequestParam(value = "pageSize", defaultValue = "7") int pageSize,
                                   @RequestParam(value = "error", required = false) String error,
                                   @ModelAttribute("loggedUser") final User loggedUser) {

        ModelAndView mav = new ModelAndView("events/AllEvents");
        if (error != null) mav.addObject("error", error);


        SessionDetails s =sessionService.findSessionDetailsById(sessionId);
        if (loggedUser == null) {
            mav.addObject("isCreator", false);
            mav.addObject("isUserInSession", false);
            mav.addObject("events_joined_by_user", null);
        }
        else{
            mav.addObject("isCreator", s.getCreator().getU_id().equals(loggedUser.getU_id()));
            mav.addObject("isUserInSession", sessionService.isUserJoinedInSession(loggedUser.getU_id(),sessionId));
            mav.addObject("events_joined_by_user", eventsService.getEventsJoinedByUser(sessionId, loggedUser.getU_id()));
        }
        mav.addObject("upcomingEvents", eventsService.findEventsBySessionIdAndFinished(sessionId, page, pageSize, false));
        mav.addObject("pastEvents", eventsService.findEventsBySessionIdAndFinished(sessionId, page, pageSize, true));

        mav.addObject("currentPage", page);
        mav.addObject("pageSize",    pageSize);
        mav.addObject("players_joined", eventsService.getPlayersJoined(sessionId));
        mav.addObject("playersList", sessionService.getSesionParticipants(sessionId));



            mav.addObject("s_location", s.getSession().getLocation());
            mav.addObject("s_date_created", s.getSession().getDate_created());
            mav.addObject("s_maxPlayers", s.getSession().getMax_players());
            mav.addObject("s_description", s.getSession().getDescription());
            mav.addObject("s_players", s.getSession().getCurrent_players());
            mav.addObject("s_name", s.getSession().getGroupName());
            mav.addObject("isSessionFull", s.getSession().getCurrent_players() == s.getSession().getMax_players());
            mav.addObject("s_sport",       s.getSession().getSport().toString());
            mav.addObject("s_isPrivate",s.getSession().getIsPrivate());
            mav.addObject("creatorEmail", s.getCreator().getMail());
            mav.addObject("s_userWithStats", sessionService.getSessionStatsWithUser(sessionId));



            /// TODO este currentTimeStr creo no se usa mas
        mav.addObject("currentTimeStr", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        mav.addObject("invitations", requestService.getRequests(sessionId));
        return mav;
    }

    @RequestMapping(value = "/{eventId}/duplicate", method = RequestMethod.POST)
    public ModelAndView duplicateEvent(@PathVariable("sessionId") long sessionId,@PathVariable("eventId") long eventId,
                                       @Valid @ModelAttribute("duplicateEventForm") DuplicateEventForm form,
                                       BindingResult bindingResult,
                                       @RequestParam(value = "page", defaultValue = "1") int page,
                                       @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
                                       @ModelAttribute("loggedUser") final User loggedUser) {

        if (bindingResult.hasErrors()) {
            return listEvents(form, sessionId,page, pageSize, "event.duplicate.error",loggedUser);
        }



        eventsService.duplicateEvent(eventId, form.getScheduledAtAsTimestamp(), sessionId, loggedUser.getU_id());
        return new ModelAndView("redirect:/session/"
                + sessionId
                + "/events/?page="
                + page
                + "&pageSize="
                + pageSize);
    }

    /// TODO no me gusta esto de crear el form aca a mano,
    @RequestMapping(value = "/{eventId}/edit", method = RequestMethod.GET)
    public ModelAndView editEvent(@PathVariable("sessionId") long sessionId,
                                  @PathVariable("eventId") long eventId) {


        ModelAndView mav = new ModelAndView("events/editEvent");

            Events event = eventsService.getEventDetails(eventId);
            EventsCreateForm form = new EventsCreateForm();
            form.setLocation(event.getLocation());

            String dateStr = event.getScheduled_at();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            LocalDateTime dateTime = LocalDateTime.parse(dateStr, formatter);

            form.setScheduledAt(dateTime);
            form.setMax_participants(event.getMax_participants());
            mav.addObject("eventCreateForm", form);




        mav.addObject("sessionId", sessionId);
        mav.addObject("eventId", eventId);
        mav.addObject("sport", sessionService.findSessionById(sessionId).getSport().toString());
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

        /// TODO esto para mi sacarlo de aca y meterlo en springSecurity
        /// o bloquear el submit si no es valido, pero para mi aca no tiene que estar
        if (!eventsService.isValidEvent(eventId, sessionId)) {
            return new ModelAndView("redirect:/session/{sessionId}/events/?error=event.error.invalid");
        }

        ModelAndView mav = new ModelAndView("sports/sportMatch");
        Session s = sessionService.findSessionById(sessionId);
        mav.addObject("session", s);
        mav.addObject("event",  eventsService.getEventDetails(eventId));
        mav.addObject("eventId", eventId);



        mav.addObject("statsFormList", StatFormList.forSport(s.getSport()));
        TeamsWithStats t = eventsService.getTeamsWithStats(eventId,sessionId);
        mav.addObject("team1", t.getTeam(1));
        mav.addObject("team2", t.getTeam(2));
        return mav;
    }



    /// TODO idem, el formulario para mi crearlo abajo esta raro.
    /// pero aca como es el modal ese raro capaz anda
    @RequestMapping(value = "/{eventId}/assignTeams", method = RequestMethod.GET)
    public ModelAndView assignTeams(@PathVariable long sessionId,
                                    @PathVariable long eventId,
                                    @ModelAttribute("assignments") final SaveTeamsForm form,
                                    @ModelAttribute("loggedUser") final User loggedUser
    ) {

        ModelAndView mav = new ModelAndView("events/TeamAssignment")
                .addObject("sessionId", sessionId)
                .addObject("eventId",   eventId);



        TeamAssignment ta = null;
        TeamAssignment taWithTeams = null;
        mav.addObject("addParticipantsForm", new AddParticipantsForm());

        SessionDetails detailsOpt = sessionService.findSessionDetailsById(sessionId);

        /// TODO STRING FORMAT !!!!!???????
            Session session = detailsOpt.getSession();
            String addPath = String.format(
                    "/session/%d/events/%d/addPlayersToMatch?sport=%s",
                    sessionId, eventId,
                    session.getSport().toString()
            );
            mav.addObject("addParticipantsPath", addPath);


        List<User> unSelected = teamAssignmentService.getSessionParticipantsNotInMatch(sessionId, eventId);
        mav.addObject("unSelected", unSelected);

        if (loggedUser != null) {
            ta = teamAssignmentService.buildBase(eventId, sessionId);
            taWithTeams = teamAssignmentService.buildFull(eventId, sessionId);
        }

        mav.addObject("event", eventsService.getEventDetails(eventId));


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
        return mav;
    }

    @RequestMapping(value = "/{eventId}/join", method = RequestMethod.POST)
    public ModelAndView joinTeam(@PathVariable long eventId, @PathVariable String sessionId, @RequestParam Sports sport,
                                 @ModelAttribute("loggedUser") final User loggedUser) {
        ModelAndView mav = new ModelAndView("redirect:/session/" + sessionId + "/events/");
        eventsService.addUserToEvent(eventId, loggedUser.getU_id(), sport);
        return mav;
    }

    //Todo tiene que estas protegido solo para el creador de la sesion
    @RequestMapping(value = "/{eventId}/addPlayersToMatch", method = RequestMethod.POST)
    public ModelAndView addPlayersToMatch(
            @PathVariable String sessionId,
            @PathVariable long eventId,
            @RequestParam("newParticipants") List<UUID> newParticipants,
            @RequestParam Sports sport) {

        eventsService.addUserListToEvent(eventId, newParticipants, sport);
        return new ModelAndView("redirect:/session/" + sessionId
                + "/events/" + eventId + "/assignTeams?added=" + newParticipants.size());
    }

    @RequestMapping(value = "/{eventId}/details", method = RequestMethod.GET)
    public ModelAndView getDetails(@PathVariable("sessionId") long sessionId,
                                   @PathVariable("eventId") long eventId) {

        Session s = sessionService.findSessionById(sessionId);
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
            @Valid @ModelAttribute("assignments") SaveTeamsForm assignments, final BindingResult errors,
                                  @ModelAttribute("loggedUser") final User loggedUser) {

        if(errors.hasErrors()) {
            return assignTeams(sessionId, eventId,assignments,loggedUser);
        }


        eventsService.saveTeams(eventId,sessionId,assignments.toMap());
        return new ModelAndView("redirect:/session/" + sessionId + "/events/" + eventId + "/assignTeams");
    }

    @RequestMapping(value = "/create", method = RequestMethod.GET)
    public ModelAndView createEventForm(@ModelAttribute("eventCreateForm") final EventsCreateForm form,
            @PathVariable("sessionId") long sessionId) {

        ModelAndView mav = new ModelAndView("events/createEvents");
        Session s = sessionService.findSessionById(sessionId);
        mav.addObject("sport", s.getSport());
        return mav;
    }

    @RequestMapping(value = "/create", method = RequestMethod.POST)
    public ModelAndView createEvent(@Valid @ModelAttribute("eventCreateForm") final EventsCreateForm form,
            final BindingResult errors, RedirectAttributes redirectAttributes,
            @PathVariable long sessionId, @ModelAttribute("loggedUser") final User loggedUser) {

        if (errors.hasErrors()) {
            return createEventForm(form, sessionId);
        }
        Events e = eventsService.createEvents(sessionId, loggedUser.getU_id(), form.getScheduledAtAsTimestamp(), form.getLocation(), form.getMax_participants(),
                NO_WINNERS);

            return new ModelAndView("redirect:/session/" + sessionId + "/events/");
    }



    @RequestMapping(value = "/{eventId}/submitFootballStats", method = RequestMethod.POST)
    public ModelAndView submitFootballStats(@PathVariable("sessionId") long sessionId, @PathVariable("eventId") long eventId,
                                            @Valid @ModelAttribute("fStatsFormList") FStatsFormList form,
                                            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return new ModelAndView("redirect:/session/" + sessionId + "/events/" + eventId + "/getDetails");
        }
        eventsService.saveFootballPlayerStats(eventId, sessionId, form.getStats().stream().map(fsf -> fsf.asFootballEventStat(eventId)).collect(Collectors.toList()), form.getWinTeam());

        return new ModelAndView("redirect:/session/" + sessionId + "/events/");
    }

    @RequestMapping(value ="/{eventId}/submitTennisStats", method = RequestMethod.POST)
    public ModelAndView submitTennisStats(@PathVariable("sessionId") long sessionId,
                                          @PathVariable("eventId") long eventId,
                                          @Valid @ModelAttribute("tStatsFormList") TStatsFormList form,
                                          BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return getSubmitStats(sessionId, eventId);
        }
        eventsService.saveTennisPlayerStats(eventId, sessionId, form.getStats().stream().map(tsf -> tsf.asTennisEventStat(eventId)).collect(Collectors.toList()), form.getWinTeam());


        return new ModelAndView("redirect:/session/" + sessionId + "/events/");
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



    @RequestMapping(value = "/{eventId}/viewTeams", method = RequestMethod.GET)
    public ModelAndView viewTeams(@PathVariable("sessionId") long sessionId,
                                  @PathVariable("eventId") long eventId,
                                  @ModelAttribute("loggedUser") final User loggedUser) {

        ModelAndView mav = new ModelAndView("events/viewTeams");
        Events event = eventsService.getEventDetails(eventId);
        Teams t = eventsService.getTeams(eventId, sessionId);
        mav.addObject("team1", t.getTeam(1));
        mav.addObject("team2", t.getTeam(2));
        mav.addObject("event", event);
        mav.addObject("sessionId", sessionId);
        return mav;
    }

}
