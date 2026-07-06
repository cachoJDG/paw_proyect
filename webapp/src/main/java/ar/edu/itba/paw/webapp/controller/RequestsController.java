package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.RequestsService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.utils.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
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

    //TODO JUAMBA este supongo que todo el flujo de invitaciones a sessions y si son privadas
    //publicas como unirse etc ya lo hiciste todo en el sessio resource con el /participations

//    @RequestMapping(value = "/join",method = RequestMethod.POST)
//    public ModelAndView requestJoin(@PathVariable long sessionId) {
//        requestsService.requestJoin(sessionId, Utils.getLoggedUser().getU_id());
//        return new ModelAndView("redirect:/session/");
//    }

//    @RequestMapping(value = "/accept",method = RequestMethod.POST)
//    public ModelAndView acceptJoin(@RequestParam UUID userId, @PathVariable long sessionId) {
//        LOGGER.info("Accept join session {}, by user {}",sessionId, userService.findUserById(userId).getMail());
//
//        requestsService.acceptJoin(sessionId, userId);
//        return new ModelAndView("redirect:/session/" + sessionId + "/events/");
//    }
//    @RequestMapping(value = "/reject",method = RequestMethod.POST)
//    public ModelAndView rejectJoin(@RequestParam UUID userId, @PathVariable long sessionId) {
//        LOGGER.info("Reject join session {}, by user {}",sessionId, userService.findUserById(userId).getMail());
//
//        requestsService.rejectJoin(sessionId, userId);
//        return new ModelAndView("redirect:/session/" + sessionId + "/events/");
//    }

    @RequestMapping(value = "/confirm",method = RequestMethod.GET)
    public ModelAndView confirmGet(@PathVariable long sessionId) {
        ModelAndView mav = new ModelAndView("confirmRequest");
        mav.addObject("sessionId", sessionId);
        return mav;
    }

}
