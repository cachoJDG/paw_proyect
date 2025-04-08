package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.Football_Event;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ar.edu.itba.paw.interfaces.EventsService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.interfaces.MailService;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.form.EventsCreateForm;
import ar.edu.itba.paw.webapp.form.FStatsForm;
import ar.edu.itba.paw.webapp.utils.SessionUtils;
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
import java.util.LinkedHashMap;
import java.util.UUID;

@Controller
@RequestMapping("/session/{sessionId}/events")
public class EventsController {
    private final EventsService eventsService;
    private final MailService mailService;
    private final SessionService sessionService;
    private static final int NO_WINNERS = 0;

    @Autowired
    public EventsController(EventsService eventsService, SessionService sessionService, MailService mailService) {
        this.eventsService = eventsService;
        this.sessionService = sessionService;
        this.mailService = mailService;
    }

    @RequestMapping(value = "/", method = RequestMethod.GET)
    public ModelAndView listEvents(@PathVariable("sessionId") long sessionId, HttpSession session) {
        ModelAndView mav = SessionUtils.checkUserLoggedIn(session);
        if (mav != null) {
            return mav;
        }
        mav = new ModelAndView("events/AllEvents");
        mav.addObject("events", eventsService.findEventsBySessionId(sessionId));
//        mav.addObject("already_joined", eventsService.isInEvent()) LA IDEA ES PARA QUE NO SE PUEDA UNIR AL MISMO EVENTO
        mav.addObject("players_joined", eventsService.getPlayersJoined(sessionId)); //Para saber la cantidad de jugadres unidos
        return mav;
    }

    @RequestMapping(value = "/{eventId}", method = RequestMethod.GET)
    public ModelAndView getEvent(@PathVariable("sessionId") long sessionId,
                                 @PathVariable("eventId") long eventId,
                                 HttpSession session) {
        ModelAndView mav = SessionUtils.checkUserLoggedIn(session);
        if (mav != null) {
            return mav;
        }
        mav = new ModelAndView("events/eventMatch");
        mav.addObject("event", eventId);
        mav.addObject("sessionId", sessionId); // Optional, if you need it in the JSP

        // ESTO DEBERIA ARREGLARME EL PROBLEMA DEL FSTATS
        mav.addObject("fStats", new FStatsForm());

        List<String> people = eventsService.peopleInEvent(eventId);
        List<Football_Event> stats = eventsService.getAlldata(eventId);

        Map<String, Football_Event> peopleWithStats = new LinkedHashMap<>();
        for (int i = 0; i < people.size(); i++) {
            peopleWithStats.put(people.get(i), stats.get(i));
        }
        mav.addObject("allPeopleList", eventsService.peopleInEvent(eventId));
        mav.addObject("peopleWithStats", peopleWithStats);

        try {
            Map<Integer, List<User>> teams = eventsService.getTeams(eventId);
            if (teams != null && !teams.isEmpty()) {
                mav.addObject("team1", teams.get(1));
                mav.addObject("team2", teams.get(2));
                mav.addObject("teamsAssigned", true);
            } else {
                mav.addObject("teamsAssigned", false);
            }
        } catch (Exception e) {
            e.printStackTrace();
            mav.addObject("teamsAssigned", false);
        }

        return mav;
    }


    @RequestMapping(value = "/{eventId}", method = RequestMethod.POST)
    public ModelAndView getEvent(@PathVariable("sessionId") long sessionId, @PathVariable("eventId") long eventId,
            HttpSession session, @Valid @ModelAttribute("eventCreateForm") final EventsCreateForm form,
            BindingResult bindingResult) {
        ModelAndView mav = SessionUtils.checkUserLoggedIn(session);
        if (mav != null) {
            return mav;
        }
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return new ModelAndView("redirect:/login");
        }
        if (eventsService.isInEvent(eventId, user.getU_id())) { //Si ya se unio al evento entonces no lo tengo que crear en la tabla
            return new ModelAndView("redirect:/session/" + sessionId + "/events/" + eventId);
        }else{
            eventsService.addUserToEvent(eventId, user.getU_id()); //Agrego al usario a la tabla de eventos
        }
        if (bindingResult.hasErrors()) {
            return new ModelAndView("events/eventMatch");
        }
        //eventsService.updateEvent(eventId, form.getLocation(), form.getScheduledAtAsTimestamp(), form.getMax_participants());
        return new ModelAndView("redirect:/session/" + sessionId + "/events/");
    }

    @RequestMapping(value = "/{eventId}/saveTeams", method = RequestMethod.POST)
    public ModelAndView saveTeams(@PathVariable("sessionId") long sessionId,
                                  @PathVariable("eventId") long eventId,
                                  HttpSession session,
                                  @RequestParam("team1Data") String team1Json,
                                  @RequestParam("team2Data") String team2Json) {
        ModelAndView mav = SessionUtils.checkUserLoggedIn(session);
        if (mav != null) {
            return mav;
        }

        // Parse JSON strings back to lists
        ObjectMapper mapper = new ObjectMapper();
        try {
            List<User> teamA = mapper.readValue(team1Json, new TypeReference<>() {
            });
            List<User> teamB = mapper.readValue(team2Json, new TypeReference<>() {
            });

            // Save teams to database
            eventsService.saveTeams(UUID.fromString(String.valueOf(eventId)), List.of(teamA, teamB));

        } catch (Exception e) {
            // Handle error
            return new ModelAndView("redirect:/session/" + sessionId + "/events/" + eventId);
        }

        return new ModelAndView("redirect:/session/" + sessionId + "/events/");
    }

    @RequestMapping(value = "/create", method = RequestMethod.GET)
    public ModelAndView createEventForm(@ModelAttribute("eventCreateForm") final EventsCreateForm form,
            @PathVariable("sessionId") long sessionId, HttpSession session) {
        ModelAndView mav = SessionUtils.checkUserLoggedIn(session);
        if (mav != null) {
            return mav;
        }
        mav = new ModelAndView("events/createEvents");
        mav.addObject("sessionId", sessionId);
        return mav;
    }

    @RequestMapping(value = "/create", method = RequestMethod.POST)
    public ModelAndView createEvent(@Valid @ModelAttribute("eventCreateForm") final EventsCreateForm form,
            @PathVariable long sessionId,
            HttpSession session) {
        ModelAndView mav = SessionUtils.checkUserLoggedIn(session);
        if (mav != null) {
            return mav;
        }

        List<User> competitors = sessionService.getSesionParticipants(sessionId);
        for (User competitor : competitors) {
            mailService.sendNewEventEmail(competitor.getMail(), form.getLocation(), form.getScheduledAt(),
                    form.getMax_participants(), sessionId);
        }

        try {
            if (form.getScheduledAt() == null) {
                mav = new ModelAndView("events/createEvents");
                mav.addObject("sessionId", sessionId);
                mav.addObject("errorMessage", "Event date.");
                return mav;
            }

            Timestamp eventTimestamp = form.getScheduledAtAsTimestamp();
            eventsService.createEvents(sessionId, eventTimestamp, form.getLocation(), form.getMax_participants(),
                    NO_WINNERS);
            return new ModelAndView("redirect:/session/" + sessionId + "/events/");
        } catch (Exception e) {
            mav = new ModelAndView("events/createEvents");
            mav.addObject("sessionId", sessionId);
            mav.addObject("errorMessage", "Error: " + e.getMessage());
            return mav;
        }
    }
    @RequestMapping(value = "/{eventId}/submitStats", method = RequestMethod.POST)
    public ModelAndView submitStats(@PathVariable("sessionId") long sessionId,
                                    @PathVariable("eventId") long eventId,
                                    @Valid @ModelAttribute("fStats") FStatsForm form,
                                    BindingResult bindingResult,
                                    HttpSession session) {
        ModelAndView mav = SessionUtils.checkUserLoggedIn(session);
        if (mav != null) {
            return mav;
        }

        if (bindingResult.hasErrors()) {
            return new ModelAndView("redirect:/session/" + sessionId + "/events/" + eventId);
        }

        // Set the event ID
        //form.setEv_id(eventId);

        // Save the player statistics
        /*eventsService.savePlayerStats(
                eventId,
                form.getU_id(),
                form.getGoals(),
                form.getAssists(),
                form.getTeam(),
                form.getCard_status(),
                form.getMinutes_played()
        );*/

        return new ModelAndView("redirect:/session/" + sessionId + "/events/" + eventId);
    }
}
