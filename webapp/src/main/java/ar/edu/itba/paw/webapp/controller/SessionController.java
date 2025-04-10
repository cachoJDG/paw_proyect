package ar.edu.itba.paw.webapp.controller;


import ar.edu.itba.paw.interfaces.MailService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.Session;
import ar.edu.itba.paw.models.SessionStats;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.exception.UserNotfoundException;
import ar.edu.itba.paw.webapp.form.SessionCreateForm;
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
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/session")
public class SessionController {

    private final SessionService sessionService;
    private final UserService userService;
    private final MailService mailService;

    @Autowired
    public SessionController(final SessionService sessionService, final UserService userService,
                             final MailService mailService) {
        this.sessionService = sessionService;
        this.userService = userService;
        this.mailService = mailService;
    }

    @RequestMapping( method = RequestMethod.GET)
    public ModelAndView allSessions(HttpSession session){

        User loggedUser = (User) session.getAttribute("user");

        if(loggedUser == null) {
            return new ModelAndView("redirect:/login");
        }

        final ModelAndView mav = new ModelAndView("session/allSessions");
        mav.addObject("sessionCreateForm", new SessionCreateForm());
        mav.addObject("sessions", sessionService.getAllSession());
        mav.addObject("userSessions", sessionService.getUserSessionsIDs(loggedUser.getU_id()));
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
    public ModelAndView create(@Valid @ModelAttribute("sessionCreateForm") final SessionCreateForm form,
                               final BindingResult errors,
                               final HttpSession session)
    {
        User loggedUser = (User) session.getAttribute("user");
//        if (loggedUser == null) {
//            return new ModelAndView("redirect:/login");  //capaz no es necesario el chequeo
//        }
        if (errors.hasErrors()) {
            return createForm(form,session);
        }
        final Optional<Session> s = sessionService.createSession(
                loggedUser.getU_id(),
                form.getDescription(),
                form.getLocation(),
                form.getSport(),
                form.getMaxPlayers()
        );
        sessionService.joinSession(loggedUser.getU_id(), s.get().getS_id());
        return s.map(value -> new ModelAndView("redirect:/session/" + value.getS_id())).orElseGet(() -> createForm(form,session));
    }

    @RequestMapping("/{id:\\d+}")
    public ModelAndView profile(@PathVariable("id") final long sessionId){
        final ModelAndView mav = new ModelAndView("session/sessionDetails");
        mav.addObject("sessionDetails", sessionService.findSessionDetailsById(sessionId).orElseThrow(UserNotfoundException::new));
        mav.addObject("participants",sessionService.getSesionParticipants(sessionId));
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

        // Should work with exceptions!
         sessionService.joinSession(loggedUser.getU_id(), sessionId);

         // Send new member email to the session creator
        Optional<Session> sessionOptional = sessionService.findSessionById(sessionId);
        if (sessionOptional.isPresent()) {
            User sessionCreator = sessionService.getSessionCreator(sessionId);
            User newMember = userService.findUserById(loggedUser.getU_id()).orElseThrow(UserNotfoundException::new);
//            mailService.sendNewMemberEmail(sessionCreator.getMail(), newMember.getMail());
        }

        return new ModelAndView("redirect:/session/" + sessionId + "/events/");
    }

    @RequestMapping(value="/{sessionId}/",method = RequestMethod.POST)
    public ModelAndView seeSessionDetails(@PathVariable("sessionId") long sessionId, HttpSession session) {
        if (session.getAttribute("user") == null) {
            return new ModelAndView("redirect:/login");
        }

        final ModelAndView mav = new ModelAndView("session/sessionDetails");
        mav.addObject("sessionDetails", sessionService.findSessionDetailsById(sessionId).orElseThrow(UserNotfoundException::new));
        mav.addObject("participants",sessionService.getSesionParticipants(sessionId));
        return mav;
    }

    @RequestMapping(value="/{sessionId}/",method = RequestMethod.GET)
    public ModelAndView seeSessionDetailsGet(@PathVariable("sessionId") long sessionId, HttpSession session) {

        final ModelAndView mav = new ModelAndView("session/sessionDetails");
        mav.addObject("sessionDetails", sessionService.findSessionDetailsById(sessionId).orElseThrow(UserNotfoundException::new));
        mav.addObject("participants",sessionService.getSesionParticipants(sessionId));
        return mav;
    }

    @RequestMapping(value="/{sessionId}/stats/", method = RequestMethod.GET)
    public ModelAndView seeSessionStats(@PathVariable("sessionId") long sessionId, HttpSession session) {
        if (session.getAttribute("user") == null) {
            return new ModelAndView("redirect:/login");
        }

        final ModelAndView mav = new ModelAndView("stats/SessionStats");

        mav.addObject("sessionDetails", sessionService.findSessionDetailsById(sessionId)
                .orElseThrow(UserNotfoundException::new));

        List<SessionStats> stats = sessionService.getSessionStats(sessionId);
        List<User> participants = sessionService.getSesionParticipants(sessionId);
        Map<String, SessionStats> emailStatsMap = mapEmailToStats(stats, participants);

        mav.addObject("emailStatsMap", emailStatsMap);

        return mav;
    }


    @RequestMapping(value="/{sessionId}/stats/",method = RequestMethod.POST)
    public ModelAndView seeSessionStatsPost(@PathVariable("sessionId") long sessionId, HttpSession session) {

        final ModelAndView mav = new ModelAndView("stats/SessionStats");
        List<SessionStats> stats = sessionService.getSessionStats(sessionId);
        mav.addObject("sessionDetails", sessionService.findSessionDetailsById(sessionId).orElseThrow(UserNotfoundException::new));
        List<User> participants = sessionService.getSesionParticipants(sessionId);
        Map<String, SessionStats> emailStatsMap = mapEmailToStats(stats, participants);
        mav.addObject("emailStatsMap", emailStatsMap);
        return mav;
    }

    private Map<String, SessionStats> mapEmailToStats(List<SessionStats> statsList, List<User> userList) {
        Map<UUID, String> uuidToEmail = userList.stream()
                .collect(Collectors.toMap(User::getU_id, User::getMail));

        Map<String, SessionStats> result = new HashMap<>();

        for (SessionStats stats : statsList) {
            UUID userId = stats.getU_id();
            String email = uuidToEmail.get(userId);
            if (email != null) {
                result.put(email, stats);
            }
        }

        return result;
    }

}
