package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.EventsService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.interfaces.MailService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserWithStats;
import ar.edu.itba.paw.webapp.form.EventsCreateForm;
import ar.edu.itba.paw.webapp.form.FStatsForm;
import ar.edu.itba.paw.webapp.utils.WebappUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import javax.servlet.http.HttpSession;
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
    public ModelAndView listEvents(@PathVariable("sessionId") long sessionId, HttpSession session) {
        ModelAndView mav = WebappUtils.checkUserLoggedIn(session);
        if (mav != null) {
            return mav;
        }
        mav = new ModelAndView("events/AllEvents");
        mav.addObject("events", eventsService.findEventsBySessionId(sessionId));
        // mav.addObject("already_joined", eventsService.isInEvent()) LA IDEA ES PARA
        // QUE NO SE PUEDA UNIR AL MISMO EVENTO
        mav.addObject("players_joined", eventsService.getPlayersJoined(sessionId)); // Para saber la cantidad de
                                                                                    // jugadres unidos
        return mav;
    }

    @RequestMapping(value = "/{eventId}", method = RequestMethod.GET)
    public ModelAndView getEvent(@PathVariable("sessionId") long sessionId,
            @PathVariable("eventId") long eventId,
            HttpSession session) {
        ModelAndView mav = WebappUtils.checkUserLoggedIn(session);
        if (mav != null)
            return mav;
        return buildEventMatchView(sessionId, eventId, new FStatsForm());
    }

    @RequestMapping(value = "/{eventId}", method = RequestMethod.POST)
    public ModelAndView getEvent(@PathVariable("sessionId") long sessionId, @PathVariable("eventId") long eventId,
            HttpSession session, @Valid @ModelAttribute("eventCreateForm") final EventsCreateForm form,
            BindingResult bindingResult) {
        ModelAndView mav = WebappUtils.checkUserLoggedIn(session);
        if (mav != null) {
            return mav;
        }
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return new ModelAndView("redirect:/login");
        }
        if (eventsService.isInEvent(eventId, user.getU_id())) { // Si ya se unio al evento entonces no lo tengo que
                                                                // crear en la tabla
            return new ModelAndView("redirect:/session/" + sessionId + "/events/" + eventId);
        } else {
            eventsService.addUserToEvent(eventId, user.getU_id()); // Agrego al usario a la tabla de eventos
        }
        if (bindingResult.hasErrors()) {
            return buildEventMatchView(sessionId, eventId, new FStatsForm());
        }
        // eventsService.updateEvent(eventId, form.getLocation(),
        // form.getScheduledAtAsTimestamp(), form.getMax_participants());
        return new ModelAndView("redirect:/session/" + sessionId + "/events/");
    }

    @RequestMapping(value = "/{eventId}/saveTeams", method = RequestMethod.POST)
    public ModelAndView saveTeams(@PathVariable("sessionId") long sessionId, @PathVariable("eventId") long eventId,
            HttpSession session, @RequestParam("assignments") List<String> assignments) {
        // assignments llega con la pinta ["1:teamA", "2:unassigned", "3:teamB"]

        ModelAndView mav = WebappUtils.checkUserLoggedIn(session);
        if (mav != null) {
            return mav;
        }

        eventsService.saveTeams(eventId, assignments, WebappUtils.getTeamsMapper());

        // return new ModelAndView("redirect:/session/" + sessionId + "/events/");
        return new ModelAndView("redirect:/session/" + sessionId + "/events/" + eventId);
    }

    @RequestMapping(value = "/create", method = RequestMethod.GET)
    public ModelAndView createEventForm(@ModelAttribute("eventCreateForm") final EventsCreateForm form,
            @PathVariable("sessionId") long sessionId, HttpSession session) {
        ModelAndView mav = WebappUtils.checkUserLoggedIn(session);
        if (mav != null) {
            return mav;
        }
        mav = new ModelAndView("events/createEvents");
        mav.addObject("sessionId", sessionId);
        return mav;
    }

    @RequestMapping(value = "/create", method = RequestMethod.POST)
    public ModelAndView createEvent(@Valid @ModelAttribute("eventCreateForm") final EventsCreateForm form,
            final BindingResult errors,
            @PathVariable long sessionId,
            HttpSession session) {
        ModelAndView mav = WebappUtils.checkUserLoggedIn(session);
        if (mav != null) {
            return mav;
        }
        if (errors.hasErrors()) {
            return createEventForm(form, sessionId, session);
        }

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
//            List<User> competitors = sessionService.getSesionParticipants(sessionId);
//            for (User competitor : competitors) {
//                mailService.sendNewEventEmail(competitor.getMail(), form.getLocation(),
//                        form.getScheduledAt(),
//                        form.getMax_participants(), sessionId);
//            }

            return new ModelAndView("redirect:/session/" + sessionId + "/events/");
        } catch (Exception e) {
            mav = new ModelAndView("events/createEvents");
            mav.addObject("sessionId", sessionId);
            mav.addObject("errorMessage", "Error creating event: " + e.getMessage());
            return mav;
        }
    }

    @RequestMapping(value = "/{eventId}/submitStats", method = RequestMethod.POST)
    public ModelAndView submitStats(@PathVariable("sessionId") long sessionId,
            @PathVariable("eventId") long eventId,
            @Valid @ModelAttribute("fStats") FStatsForm form,
            BindingResult bindingResult,
            HttpSession session) {
        ModelAndView mav = WebappUtils.checkUserLoggedIn(session);
        if (mav != null) {
            return mav;
        }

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
            User competitor = userService.findUserById(stats.getUser().getU_id()).orElseThrow(() -> new IllegalArgumentException("User not found"));
            mailService.sendEventStatsEmail(competitor.getMail(), eventName, totalParticipants, averageScore, topPerformer);
        }

        return new ModelAndView("redirect:/session/" + sessionId + "/events/" + eventId);
    }

    private ModelAndView buildEventMatchView(long sessionId, long eventId, FStatsForm fStatsForm) {

        ModelAndView mav = new ModelAndView("events/eventMatch");
        mav.addObject("fStats", fStatsForm != null ? fStatsForm : new FStatsForm());
        mav.addObject("event", eventId);
        mav.addObject("sessionId", sessionId);

        List<UserWithStats> peopleWithStats = eventsService.getAlldata(eventId);

        mav.addObject("peopleWithStats", peopleWithStats);

        Map<Integer, List<User>> teams = eventsService.getTeams(eventId);
        mav.addObject("team1", teams.get(1));
        mav.addObject("team2", teams.get(2));
        mav.addObject("unasigned", teams.get(0));

        return mav;
    }

}
