package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.EventsService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.interfaces.MailService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserWithStats;
import ar.edu.itba.paw.webapp.auth.PawAuthUser;
import ar.edu.itba.paw.webapp.form.EventsCreateForm;
import ar.edu.itba.paw.webapp.form.FStatsForm;
import ar.edu.itba.paw.webapp.utils.WebappUtils;
import ar.edu.itba.paw.webapp.auth.PawAuthUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.validation.Valid;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import ar.edu.itba.paw.models.Football_Event;
import ar.edu.itba.paw.models.Events;

@Controller
@RequestMapping("/session/{sessionId}/events")
public class EventsController {
    private final EventsService eventsService;
    private final MailService mailService;
    private final SessionService sessionService;
    private final UserService userService;
    private static final int NO_WINNERS = 0;

    @Autowired
    public EventsController(EventsService eventsService, SessionService sessionService, MailService mailService,
            UserService userService) {
        this.eventsService = eventsService;
        this.sessionService = sessionService;
        this.mailService = mailService;
        this.userService = userService;
    }

    @RequestMapping(value = "/", method = RequestMethod.GET)
    public ModelAndView listEvents(@PathVariable("sessionId") long sessionId) {
        ModelAndView mav = new ModelAndView("events/AllEvents");

        Optional<PawAuthUser> loggedUser = WebappUtils.getOptionalLoggedUser();
        if (loggedUser.isPresent()) {
            mav.addObject("isCreator",
                    sessionService.getSessionCreator(sessionId).getU_id().equals(loggedUser.get().getU_id()));
            boolean isUserInSession = sessionService.isUserJoinedInSession(loggedUser.get().getU_id(), sessionId);
            mav.addObject("isUserInSession", isUserInSession);
            Optional<User> user = userService.findUserById(loggedUser.get().getU_id());
            user.ifPresent(u -> mav.addObject("loggedUser", u));
        } else {
            mav.addObject("isCreator", false);
            mav.addObject("isUserInSession", false);
            mav.addObject("loggedUser", null);
        }
        mav.addObject("events", eventsService.findEventsBySessionId(sessionId));
        mav.addObject("players_joined", eventsService.getPlayersJoined(sessionId));

        // Agregar el email del creador de la sesión
        User creator = sessionService.getSessionCreator(sessionId);
        mav.addObject("creatorEmail", creator.getMail());

        // Agregar la fecha actual al modelo
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String currentTimeStr = sdf.format(new java.util.Date());
        mav.addObject("currentTimeStr", currentTimeStr);

        return mav;
    }

    @RequestMapping(value = "/{eventId}", method = RequestMethod.GET)
    public ModelAndView getEvent(@PathVariable("sessionId") long sessionId,
            @PathVariable("eventId") long eventId) {

        return buildEventMatchView(sessionId, eventId, new FStatsForm());
    }

    @RequestMapping(value = "/{eventId}/assignTeams", method = RequestMethod.GET)
    public ModelAndView assignTeams(@PathVariable("sessionId") long sessionId,
                                    @PathVariable("eventId") long eventId) {
        ModelAndView mav = new ModelAndView("events/TeamAssignment");

        // Se obtiene la información del evento (puedes adaptarlo según convenga)
        Optional<Events> eventDetails = eventsService.getEventDetails(eventId);
        mav.addObject("event", eventDetails.orElse(null));

        // Se agregan los identificadores de sesión y evento para la vista
        mav.addObject("sessionId", sessionId);
        mav.addObject("eventId", eventId);

        // Se obtiene el usuario logueado, similar a buildEventMatchView
        mav.addObject("loggedUser", userService.findUserById(WebappUtils.getLoggedUser().getU_id()).orElse(null));

        Map<Integer, List<User>> peopleWithStats = eventsService.getTeams(eventId);
        mav.addObject("team1", peopleWithStats.get(1));
        mav.addObject("team2", peopleWithStats.get(2));
        mav.addObject("unasigned", peopleWithStats.get(0));


//        // Se obtienen los equipos, usando el método que retorna un mapa con UserWithStats
//        Map<Integer, List<UserWithStats>> peopleWithStats = eventsService.getTeamsWithStats(eventId);
//        mav.addObject("team1", peopleWithStats.get(1));
//        mav.addObject("team2", peopleWithStats.get(2));
//        mav.addObject("unasigned", peopleWithStats.get(0));
//
        System.out.println("team1: " + peopleWithStats.get(1));
        System.out.println("team2: " + peopleWithStats.get(2));
        System.out.println("unasigned: " + peopleWithStats.get(0));

        return mav;
    }

    @RequestMapping(value = "/{eventId}", method = RequestMethod.POST)
    public ModelAndView getEvent(@PathVariable("sessionId") long sessionId, @PathVariable("eventId") long eventId,
            @Valid @ModelAttribute("eventCreateForm") final EventsCreateForm form,
            BindingResult bindingResult) {

        // Primero verificar si el usuario está en la sesión
        if (!sessionService.isUserJoinedInSession(WebappUtils.getLoggedUser().getU_id(), sessionId)) {
            // Si no está en la sesión, lo agregamos
            sessionService.joinSession(WebappUtils.getLoggedUser().getU_id(), sessionId);
            return new ModelAndView("redirect:/session/" + sessionId + "/events/");
        }

        // Si ya está en la sesión, verificar si está en el evento
        if (eventsService.isInEvent(eventId, WebappUtils.getLoggedUser().getU_id())) {
//            return new ModelAndView("redirect:/session/" + sessionId +"/events/" + eventId + "/assignTeams" );
            return new ModelAndView("redirect:/session/" + sessionId + "/events/" + eventId);
        } else {
            eventsService.addUserToEvent(eventId, WebappUtils.getLoggedUser().getU_id());
        }

        if (bindingResult.hasErrors()) {
            return buildEventMatchView(sessionId, eventId, new FStatsForm());
        }
//        return new ModelAndView("redirect:/session/" + sessionId +"/events/" + eventId + "/assignTeams" ); // ACA
        return new ModelAndView("redirect:/session/" + sessionId + "/events/");
    }

    @RequestMapping(value = "/{eventId}/saveTeams", method = RequestMethod.POST)
    public ModelAndView saveTeams(@PathVariable("sessionId") long sessionId, @PathVariable("eventId") long eventId,
            @RequestParam("assignments") List<String> assignments) {
        // assignments llega con la pinta ["1:teamA", "2:unassigned", "3:teamB"]

        eventsService.saveTeams(eventId, assignments, WebappUtils.getTeamsMapper());

        return new ModelAndView("redirect:/session/" + sessionId + "/events/");
    }

    @RequestMapping(value = "/create", method = RequestMethod.GET)
    public ModelAndView createEventForm(@ModelAttribute("eventCreateForm") final EventsCreateForm form,
            @PathVariable("sessionId") long sessionId) {

        ModelAndView mav = new ModelAndView("events/createEvents");
        mav.addObject("sessionId", sessionId);
        return mav;
    }

    @RequestMapping(value = "/create", method = RequestMethod.POST)
    public ModelAndView createEvent(@Valid @ModelAttribute("eventCreateForm") final EventsCreateForm form,
            final BindingResult errors,
            @PathVariable long sessionId) {

        if (errors.hasErrors()) {
            return createEventForm(form, sessionId);
        }

        List<User> competitors = sessionService.getSesionParticipants(sessionId);
        // for (User competitor : competitors) {
        //// mailService.sendNewEventEmail(competitor.getMail(), form.getLocation(),
        // form.getScheduledAt(),
        //// form.getMax_participants(), sessionId);
        // }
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

            eventsService.createEvents(sessionId, eventTimestamp, form.getLocation(), form.getMax_participants(),
                    NO_WINNERS);

            // Send emails to participants
            // List<User> competitors = sessionService.getSesionParticipants(sessionId);
            // for (User competitor : competitors) {
            // mailService.sendNewEventEmail(competitor.getMail(), form.getLocation(),
            // form.getScheduledAt(),
            // form.getMax_participants(), sessionId);
            // }

            return new ModelAndView("redirect:/session/" + sessionId + "/events/");
        } catch (Exception e) {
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
        return new ModelAndView("redirect:/session/" + sessionId + "/events/" + eventId);
    }

    @RequestMapping(value = "/{eventId}/submitStats", method = RequestMethod.POST)
    public ModelAndView submitStats(@PathVariable("sessionId") long sessionId,
            @PathVariable("eventId") long eventId,
            @Valid @ModelAttribute("fStats") FStatsForm form,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return new ModelAndView("redirect:/session/" + sessionId + "/events/" + eventId);
        }

        // Save the player statistics
        eventsService.savePlayerStats(
                eventId,
                form.getUserId(),
                form.getGoals(),
                form.getAssists(),
                form.getTeam(),
                form.getCard_status(),
                form.getMinutes_played());

        // Get all players with stats for this event
        List<UserWithStats> allStats = eventsService.getAlldata(eventId);

        // Calculate total participants and average score
        int totalParticipants = allStats.size();
        double averageScore = allStats.stream()
                .mapToDouble(stats -> stats.getEvent().getGoals() + stats.getEvent().getAssists())
                .average()
                .orElse(0.0);

        // Find top performer
        String topPerformer = allStats.stream()
                .max((a, b) -> {
                    int scoreA = a.getEvent().getGoals() + a.getEvent().getAssists();
                    int scoreB = b.getEvent().getGoals() + b.getEvent().getAssists();
                    return Integer.compare(scoreA, scoreB);
                })
                .map(stats -> stats.getUser().getMail())
                .orElse("No players");

        // Get event details
        Optional<Events> eventOpt = eventsService.findEventsBySessionId(sessionId).stream()
                .filter(e -> e.getEv_id() == eventId)
                .findFirst();
        String eventName = eventOpt.map(e -> "Event at " + e.getLocation()).orElse("Event " + eventId);

        // Send email to the event players
        for (UserWithStats stats : allStats) {
            User competitor = userService.findUserById(stats.getUser().getU_id())
                    .orElseThrow(() -> new IllegalArgumentException("User not found"));
            mailService.sendEventStatsEmail(competitor.getMail(), eventName, totalParticipants, averageScore,
                    topPerformer);
        }

        return new ModelAndView("redirect:/session/" + sessionId + "/events/" + eventId);
    }

    private ModelAndView buildEventMatchView(long sessionId, long eventId, FStatsForm fStatsForm) {

        ModelAndView mav = new ModelAndView("events/eventMatch");
        mav.addObject("fStats", fStatsForm != null ? fStatsForm : new FStatsForm());

        Optional<Events> eventDetails = eventsService.getEventDetails(eventId);
        mav.addObject("loggedUser", userService.findUserById(WebappUtils.getLoggedUser().getU_id()).orElse(null));
        mav.addObject("event", eventDetails.orElse(null));
        mav.addObject("sessionId", sessionId);

        /// todo add event Name
        mav.addObject("eventId", eventId);

        Map<Integer, List<UserWithStats>> peopleWithStats = eventsService.getTeamsWithStats(eventId);

        mav.addObject("team1", peopleWithStats.get(1));
        mav.addObject("team2", peopleWithStats.get(2));
        mav.addObject("unasigned", peopleWithStats.get(0));

        return mav;
    }

}
