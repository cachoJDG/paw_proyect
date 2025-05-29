package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.RequestsService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.utils.Utils;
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

    private final UserService userService;
    private final RequestsService requestsService;

    public FriendsController(final UserService userService, final RequestsService requestsService) {
        this.userService = userService;
        this.requestsService = requestsService;
    }

    @RequestMapping(value = "/send", method = RequestMethod.POST)
    public ModelAndView sendFriendRequest(@RequestParam final String friendUserMail,
                                    final RedirectAttributes redirectAttributes) {
        requestsService.sendFriendRequest(Utils.getLoggedUser().getU_id(), friendUserMail);
        redirectAttributes.addFlashAttribute("friendsFeedback","success");
        return new ModelAndView("redirect:/profile/" + Utils.getLoggedUser().getU_id() + "?activeMainTab=friends");
    }

    @RequestMapping(value = "/cancel", method = RequestMethod.POST)
    public ModelAndView cancelFriendRequest( @RequestParam final UUID friendUserId,
                                    final RedirectAttributes redirectAttributes) {
        requestsService.cancelFriendRequest(Utils.getLoggedUser().getU_id(), friendUserId);
        return new ModelAndView("redirect:/profile/" + Utils.getLoggedUser().getU_id() + "?activeMainTab=friends");
    }

    @RequestMapping(value = "/reject", method = RequestMethod.POST)
    public ModelAndView rejectFriendRequest( @RequestParam final UUID friendUserId,
                                    final RedirectAttributes redirectAttributes) {
        requestsService.rejectFriendRequest(Utils.getLoggedUser().getU_id(), friendUserId);
        return new ModelAndView("redirect:/profile/" + Utils.getLoggedUser().getU_id());
    }

    @RequestMapping(value = "/accept", method = RequestMethod.POST)
    public ModelAndView acceptFriendRequest( @RequestParam final UUID friendUserId,
                                    final RedirectAttributes redirectAttributes) {
        requestsService.acceptFriendRequest(Utils.getLoggedUser().getU_id(), friendUserId);
        return new ModelAndView("redirect:/profile/" + Utils.getLoggedUser().getU_id());

    }


    @RequestMapping(value = "/remove", method = RequestMethod.POST)
    public ModelAndView removeFriend( @RequestParam final UUID friendUserId,
                                    final RedirectAttributes redirectAttributes) {
        requestsService.removeFriend(Utils.getLoggedUser().getU_id(), friendUserId);
        return new ModelAndView("redirect:/profile/" + Utils.getLoggedUser().getU_id());
    }
}
