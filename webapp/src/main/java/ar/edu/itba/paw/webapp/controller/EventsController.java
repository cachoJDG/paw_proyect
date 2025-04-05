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
            BindingResult bindingResult,
            HttpSession session) {
        ModelAndView mav = SessionUtils.checkUserLoggedIn(session);
        if (mav != null) {
            return mav;
        }

        // Log para depuración
        LOGGER.info("Formulario recibido: location=" + form.getLocation() +
                ", scheduledAt=" + form.getScheduledAt() +
                ", max_participants=" + form.getMax_participants());

        if (bindingResult.hasErrors()) {
            LOGGER.warning("Errores de validación: " + bindingResult.getAllErrors());
            mav = new ModelAndView("events/createEvents");
            mav.addObject("sessionId", sessionId);
            mav.addObject("errorMessage", "Hay errores en el formulario. Por favor, corrija los campos marcados.");
            return mav;
        }

        try {
            // Verificar si scheduledAt es null
            if (form.getScheduledAt() == null) {
                LOGGER.warning("scheduledAt es null");
                mav = new ModelAndView("events/createEvents");
                mav.addObject("sessionId", sessionId);
                mav.addObject("errorMessage", "La fecha del evento es obligatoria.");
                return mav;
            }

            // Convertir a Timestamp de manera segura
            Timestamp eventTimestamp = form.getScheduledAtAsTimestamp();
            LOGGER.info("Timestamp convertido: " + eventTimestamp);

            eventsService.createEvents(sessionId, eventTimestamp, form.getLocation(), form.getMax_participants(),
                    NO_WINNERS);
            return new ModelAndView("redirect:/session/" + sessionId + "/events/");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error al crear el evento", e);
            mav = new ModelAndView("events/createEvents");
            mav.addObject("sessionId", sessionId);
            mav.addObject("errorMessage", "Error al crear el evento: " + e.getMessage());
            return mav;
        }
    }
}
