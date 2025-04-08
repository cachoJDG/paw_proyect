package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.EventsService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.interfaces.MailService;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.form.EventsCreateForm;
import ar.edu.itba.paw.webapp.utils.SessionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.sql.Timestamp;
import java.util.List;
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
    public ModelAndView getEvent(@PathVariable("sessionId") long sessionId, @PathVariable("eventId") long eventId,
            HttpSession session) {
        ModelAndView mav = SessionUtils.checkUserLoggedIn(session);
        if (mav != null) {
            return mav;
        }
        mav = new ModelAndView("events/eventMatch");
        mav.addObject("event", eventId);
//        mav.addObject("allPeopleList",eventsService.peopleInEvent(eventId)); //Lista de todos los participantes del evento
        mav.addObject("teams",eventsService.getTeams(eventId));
        mav.addObject("allPeopleList",eventsService.getTeams(eventId).get(0));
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
    public ModelAndView saveTeams(@PathVariable("sessionId") long sessionId, @PathVariable("eventId") long eventId,
                                  HttpSession session, List<User> teamA, List<User> teamB, List<User> unassigned) {
            ModelAndView mav = SessionUtils.checkUserLoggedIn(session);
            if (mav != null) {
                return mav;
            }
            eventsService.saveTeams(eventId, List.of(teamA, teamB, unassigned)); //Guardo los equipos en la base de datos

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
}
