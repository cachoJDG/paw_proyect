package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.RequestsService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

@Controller
@RequestMapping("/profile/friends")
public class FriendsController {
    private static final Logger LOG = LoggerFactory.getLogger(FriendsController.class);

    private final UserService userService;
    private final RequestsService requestsService;

    public FriendsController(final UserService userService, final RequestsService requestsService) {
        this.userService = userService;
        this.requestsService = requestsService;
    }

    @RequestMapping(value = "/send", method = RequestMethod.POST)
    public ModelAndView sendFriendRequest(@ModelAttribute("loggedUser") final User loggedUser, @RequestParam final String friendUserMail,
                                    final RedirectAttributes redirectAttributes) {
        LOG.info("Sending friend to user {}", friendUserMail);
        requestsService.sendFriendRequest(loggedUser.getuId(), friendUserMail);
        return new ModelAndView("redirect:/profile/" + loggedUser.getuId());
    }

    @RequestMapping(value = "/cancel", method = RequestMethod.POST)
    public ModelAndView cancelFriendRequest(@ModelAttribute("loggedUser") final User loggedUser, @RequestParam final UUID friendUserId,
                                    final RedirectAttributes redirectAttributes) {
        LOG.info("Cancelling friend request to user {}", friendUserId);
        requestsService.cancelFriendRequest(loggedUser.getuId(), friendUserId);
        return new ModelAndView("redirect:/profile/" + loggedUser.getuId());
    }

    @RequestMapping(value = "/reject", method = RequestMethod.POST)
    public ModelAndView rejectFriendRequest(@ModelAttribute("loggedUser") final User loggedUser, @RequestParam final UUID friendUserId,
                                    final RedirectAttributes redirectAttributes) {
        LOG.info("Rejecting friend request from user {}", friendUserId);
        requestsService.rejectFriendRequest(loggedUser.getuId(), friendUserId);
        return new ModelAndView("redirect:/profile/" + loggedUser.getuId());
    }

}
