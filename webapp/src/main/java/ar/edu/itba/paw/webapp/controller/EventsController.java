package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.EventsService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.webapp.utils.SessionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpSession;

@Controller
@RequestMapping("/session/{sessionId}/events")
public class EventsController {
    private final EventsService eventsService;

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
    @RequestMapping(value="/{eventId}", method = RequestMethod.GET)
    public ModelAndView getEvent(@PathVariable("sessionId") long sessionId, @PathVariable("eventId") long eventId, HttpSession session) {
        ModelAndView mav = SessionUtils.checkUserLoggedIn(session);
        if (mav != null) {
            return mav;
        }
        mav = new ModelAndView("events/eventDetails");
        mav.addObject("event", eventsService.findEventsBySessionId(sessionId));
        return mav;
    }
    @RequestMapping(value = "/create", method = RequestMethod.GET)
    public ModelAndView createEventForm(@PathVariable("sessionId") long sessionId, HttpSession session) {
        ModelAndView mav = SessionUtils.checkUserLoggedIn(session);
        if (mav != null) {
            return mav;
        }
        mav = new ModelAndView("events/createEvents");
        mav.addObject("sessionId", sessionId);
        return mav;
    }
}

