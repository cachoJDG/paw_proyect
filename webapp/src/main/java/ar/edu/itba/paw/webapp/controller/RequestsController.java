package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.RequestsService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.auth.PawAuthUser;
import ar.edu.itba.paw.webapp.utils.WebappUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.util.UUID;

@Controller
@RequestMapping("/session/{sessionId}/request")
public class RequestsController {
    private static final Logger LOGGER = LoggerFactory.getLogger(RequestsController.class);

    private final UserService userService;
    private final RequestsService requestsService;

    @Autowired
    public RequestsController(final UserService userService,final RequestsService requestsService) {
        this.userService = userService;
        this.requestsService = requestsService;
    }

    @RequestMapping(value = "/join",method = RequestMethod.POST)
    public ModelAndView requestJoin(@PathVariable long sessionId) {
        PawAuthUser authUser = WebappUtils.getLoggedUser();
        LOGGER.info("Request to join session {}, by user {}",sessionId, userService.findUserById(authUser.getU_id()).get().getMail());
        requestsService.requestJoin(sessionId, authUser.getU_id());
        return new ModelAndView("redirect:/session/");
    }

    @RequestMapping(value = "/accept",method = RequestMethod.POST)
    public ModelAndView acceptJoin(@RequestParam UUID userId, @PathVariable long sessionId) {
        LOGGER.info("Accept join session {}, by user {}",sessionId, userService.findUserById(userId).get().getMail());
        requestsService.acceptJoin(sessionId, userId);
        return new ModelAndView("redirect:/session/" + sessionId + "/events/");
    }
    @RequestMapping(value = "/reject",method = RequestMethod.POST)
    public ModelAndView rejectJoin(@RequestParam UUID userId, @PathVariable long sessionId) {
        LOGGER.info("Reject join session {}, by user {}",sessionId, userService.findUserById(userId).get().getMail());
        requestsService.rejectJoin(sessionId, userId);
        return new ModelAndView("redirect:/session/" + sessionId + "/events/");
    }
}
