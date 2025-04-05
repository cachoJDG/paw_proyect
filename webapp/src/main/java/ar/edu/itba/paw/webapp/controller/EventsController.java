package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.EventsService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.webapp.form.EventsCreateForm;
import ar.edu.itba.paw.webapp.utils.SessionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Logger;
import java.util.logging.Level;

@Controller
@RequestMapping("/session/{sessionId}/events")
public class EventsController {
    private final EventsService eventsService;
    private static final int NO_WINNERS = 0;
    private static final Logger LOGGER = Logger.getLogger(EventsController.class.getName());

    @Autowired
    public EventsController(EventsService eventsService, SessionService sessionService) {
        this.eventsService = eventsService;
    }

    @RequestMapping(value = "/", method = RequestMethod.GET)
    public ModelAndView listEvents(@PathVariable("sessionId") long sessionId, HttpSession session) {
        ModelAndView mav = SessionUtils.checkUserLoggedIn(session);
        if (mav != null) {
            return mav;
        }
        mav = new ModelAndView("events/AllEvents");
        mav.addObject("events", eventsService.findEventsBySessionId(sessionId));
        return mav;
    }

    @RequestMapping(value = "/{eventId}", method = RequestMethod.GET)
    public ModelAndView getEvent(@PathVariable("sessionId") long sessionId, @PathVariable("eventId") long eventId,
            HttpSession session) {
        ModelAndView mav = SessionUtils.checkUserLoggedIn(session);
        if (mav != null) {
            return mav;
        }
        mav = new ModelAndView("events/eventDetails");
        mav.addObject("event", eventsService.findEventsBySessionId(sessionId));
        return mav;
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

        try {
            if (form.getScheduledAt() == null) {
                LOGGER.warning("scheduledAt is null");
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
