package ar.edu.itba.paw.webapp.controller;


import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.Session;
import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.exception.UserNotfoundException;
import ar.edu.itba.paw.webapp.form.SessionCreateForm;
import ar.edu.itba.paw.webapp.form.UserForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.util.Optional;

@Controller
@RequestMapping("/session")
public class SessionController {

    private final SessionService sessionService;
    private final UserService userService;

    @Autowired
    public SessionController(final SessionService sessionService, UserService userService) {
        this.sessionService = sessionService;
        this.userService = userService;
    }

    @RequestMapping(value = "/", method = RequestMethod.GET)
    public ModelAndView allSessions(HttpSession session){

        if(session.getAttribute("user") == null) {
            return new ModelAndView("redirect:/login");
        }

        final ModelAndView mav = new ModelAndView("session/allSessions");
        mav.addObject("sessions", sessionService.getAllSession());
        return mav;
    }


    @RequestMapping(value = "/create", method = RequestMethod.GET)
    public ModelAndView createForm(@ModelAttribute("sessionCreateForm") final SessionCreateForm form, HttpSession session)
    {
        if(session.getAttribute("user") == null) {
            return new ModelAndView("redirect:/login");
        }
        //return new ModelAndView("session/create");
        return new ModelAndView("session/create");
    }

    @RequestMapping(value = "/create", method = RequestMethod.POST)
    public ModelAndView create(@Valid @ModelAttribute("sessionCreateForm")
                                          final SessionCreateForm form, final BindingResult errors,
                               HttpSession session
    )
    {
        User loggedUser = (User) session.getAttribute("user");
//        if (loggedUser == null) {
//            return new ModelAndView("redirect:/login");  //capaz no es necesario el chequeo
//        }
        if (errors.hasErrors()) {
            return createForm(form,session);
        }
        final Optional<Session> s = sessionService.createSession(
                loggedUser.getId(),
                form.getDescription(),
                form.getLocation(),
                form.getSport(),
                Short.parseShort(form.getMaxPlayers())
        );
        return s.map(value -> new ModelAndView("redirect:/session/" + value.getS_id())).orElseGet(() -> createForm(form,session));
    }

    @RequestMapping("/{id:\\d+}")
    public ModelAndView profile(@PathVariable("id") final long sessionId){
        final ModelAndView mav = new ModelAndView("session/sessionDetails");
        mav.addObject("sessionDetails", sessionService.findSessionDetailsById(sessionId).orElseThrow(UserNotfoundException::new));
        return mav;
    }

    @ModelAttribute("loggedUser")
    public User getLoggedUser(final HttpSession session) {
        return (User) session.getAttribute("user");
    }

//    @RequestMapping(value = "/create-session", method = RequestMethod.GET)

    @RequestMapping(value = "/join/{id:\\d+}", method = RequestMethod.POST)
    public ModelAndView joinSession(@PathVariable("id") final long sessionId, HttpSession session) {
        if (session.getAttribute("user") == null) {
            return new ModelAndView("redirect:/login");
        }

        User loggedUser = (User) session.getAttribute("user");

        if (sessionService.isUserJoinedInSession(loggedUser.getId(), sessionId)) {
            return new ModelAndView("redirect:/session/" + sessionId);
        }

        if (!sessionService.joinSession(loggedUser.getId(), sessionId)) {
            return new ModelAndView("redirect:/session/");
        }

        return new ModelAndView("redirect:/session/" + sessionId);
    }
}
