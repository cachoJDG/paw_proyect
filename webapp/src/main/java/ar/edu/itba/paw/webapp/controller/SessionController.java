//package ar.edu.itba.paw.webapp.controller;
//
//import ar.edu.itba.paw.interfaces.*;
//import ar.edu.itba.paw.models.session.Session;
//import ar.edu.itba.paw.models.*;
//import ar.edu.itba.paw.webapp.form.EditSessionForm;
//import ar.edu.itba.paw.webapp.form.user.UserInvitationForm;
//import ar.edu.itba.paw.webapp.utils.Utils;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Controller;
//import org.springframework.validation.BindingResult;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.web.servlet.ModelAndView;
//import org.springframework.web.servlet.mvc.support.RedirectAttributes;
//
//import javax.validation.Valid;
//import java.util.*;
//
//@Controller
//@RequestMapping("/session")
//public class SessionController {
//
//    private final SessionService sessionService;
//    private final RequestsService requestsService;
//    private final InvitationService invitationService;
//
//    private static final int FRIENDS_PAGE_SIZE = 5; // Tamaño de página para amigos a invitar
//
//    private static final Logger LOGGER = LoggerFactory.getLogger(SessionController.class);
//
//
//    @Autowired
//    public SessionController(final SessionService sessionService, RequestsService requestsService,
//            InvitationService invitationService) {
//        this.sessionService = sessionService;
//        this.requestsService = requestsService;
//        this.invitationService = invitationService;
//
//    }
//
//
//    @ModelAttribute("locations")
//    public Location[] getLocations() {
//        return Location.values();
//    }
//
//    @ModelAttribute("sports")
//    public Sports[] getSports() {
//        return Sports.values();
//    }
//
//
//    @DeleteMapping("/{sessionId}/cancel")
//    public ModelAndView deleteSession(@PathVariable("sessionId") final long sessionId) {
//        sessionService.deleteSession(sessionId);
//        return new ModelAndView("redirect:/session/");
//    }
//
//    @RequestMapping(value = "/{sessionId}/add-people", method = RequestMethod.GET)
//    public ModelAndView addPeopleToSession(@PathVariable("sessionId") final long sessionId,
//            @ModelAttribute("userInvitationForm") final UserInvitationForm loggedUser,
//            @RequestParam(required = false) String error,
//            @RequestParam(value = "success", required = false) String success,
//                                           @RequestParam(value = "friendsPage",required = false,defaultValue = "1") Integer friendsPage) {
//
//        final ModelAndView mav = new ModelAndView("session/addPeople");
//        List<User> usersToInvite = sessionService.getUserFriendsNotInSessionNorInvited(Utils.getLoggedUser().getU_id(),sessionId, friendsPage,FRIENDS_PAGE_SIZE);
//
//        mav.addObject("friendsListToInvite", usersToInvite);
//        mav.addObject("friendsPage", friendsPage);
//        mav.addObject("hasNextFriendsPage", !sessionService.getUserFriendsNotInSessionNorInvited(Utils.getLoggedUser().getU_id(),sessionId, friendsPage+1,FRIENDS_PAGE_SIZE).isEmpty());
//        mav.addObject("pageSize", FRIENDS_PAGE_SIZE);
//        mav.addObject("userInvitationForm", loggedUser);
//        mav.addObject("sessionId", sessionId);
//
//        if (error != null) {
//            mav.addObject("error", error);
//        }
//
//        if (success != null) {
//            mav.addObject("success", success);
//        }
//
//        return mav;
//    }
//
//    // POST para invitar un nuevo usuario
//    //vos lo estas chequeando en el resource?
//    @RequestMapping(value = "/{sessionId}/invite/new/", method = RequestMethod.POST)
//    public ModelAndView inviteNewUser(
//            @PathVariable("sessionId") long sessionId,
//            @Valid @ModelAttribute("userInvitationForm") final UserInvitationForm loggedUser, BindingResult errors) {
//        if (errors.hasErrors()) {
//            return addPeopleToSession(sessionId, loggedUser, null, null,1);
//        }
//
//        invitationService.inviteNewUser(
//                sessionId,
//                loggedUser.getEmail());
//
//        return new ModelAndView("redirect:/session/" + sessionId + "/add-people/?success=invite.success");
//    }
//
//    @RequestMapping(value = "/{sessionId}/invite/friends", method = RequestMethod.POST)
//    public ModelAndView inviteFriends(
//            @PathVariable("sessionId") long sessionId,
//            @RequestParam(value = "friendIds") List<UUID> friendIds) {
//
//        // Check if any friends were selected
//        if (friendIds == null || friendIds.isEmpty()) {
//            /// TODO aca habria que poner una alerta de error de que no hay amigos
//
//            return addPeopleToSession(sessionId, new UserInvitationForm(), null, null,1);
//        }
//        invitationService.inviteFriendsToSession(sessionId, friendIds);
//        return new ModelAndView("redirect:/session/" + sessionId + "/add-people?success=invite.success.friends");
//    }
//
//    @RequestMapping(value = "/{sessionId}/join-from-email/{userId}", method = RequestMethod.GET)
//    public ModelAndView joinFromEmail(@PathVariable("sessionId") final long sessionId,
//            @PathVariable("userId") final UUID userId) {
//        ModelAndView mav = new ModelAndView("session/confirmJoinFromMail");
//        mav.addObject("sessionId", sessionId);
//        mav.addObject("userMail", Utils.getLoggedUser().getUsername());
//        return mav;
//    }
//
//    //COMO MANEJAS SI LA SESION ES PRIVADA
//    @RequestMapping(value = "/{sessionId}/join-from-email/{userId}", method = RequestMethod.POST)
//    public ModelAndView joinFromMailPost(@PathVariable long sessionId, @PathVariable("userId") final UUID userId) {
//        ModelAndView mav = new ModelAndView("redirect:/session/" + sessionId + "/events/");
//        invitationService.acceptInvitation(sessionId, userId);
//        return mav;
//    }
//
//    @RequestMapping(value = "/{sessionId}/removeUser", method = RequestMethod.POST)
//    public ModelAndView deleteUser(@PathVariable("sessionId") long sessionId,
//            @RequestParam("userId") UUID userId) {
//        sessionService.deleteUserFromSession(userId, sessionId);
//        return new ModelAndView("redirect:/session/" + sessionId + "/events/");
//    }
//
//    @RequestMapping(value = "/{sessionId}/edit", method = RequestMethod.GET)
//    public ModelAndView editGroup(
//            @ModelAttribute("editGroupForm") final EditSessionForm form,
//            @PathVariable("sessionId") long sessionId) {
//
//        ModelAndView mav = new ModelAndView("session/editGroup");
//
//        Session session = sessionService.findSessionById(sessionId);
//        form.setDescription(session.getDescription());
//        form.setLocation(session.getLocation());
//        form.setMaxPlayers(session.getMaxPlayers());
//        form.setGroupName(session.getGroupName());
//        mav.addObject("sessionId", sessionId);
//        return mav;
//    }
//
//    @RequestMapping(value = "/{sessionId}/exit", method = RequestMethod.POST)
//    public ModelAndView exitGroup(@PathVariable("sessionId") long sessionId) {
//        sessionService.exitSession(Utils.getLoggedUser().getU_id(), sessionId);
//        return new ModelAndView("redirect:/session/");
//    }
//
////    @RequestMapping(value = "/{sessionId}/edit", method = RequestMethod.POST)
////    public ModelAndView editGroup(
////            @PathVariable("sessionId") long sessionId,
////            @Valid @ModelAttribute("editGroupForm") EditSessionForm form,
////            BindingResult errors) {
////
////        if (errors.hasErrors()) {
////            ModelAndView mav = editGroup(form, sessionId);
////            mav.addObject("sessionId", sessionId);
////            return mav;
////        }
////
////        sessionService.updateSession(
////                sessionId,
////                form.getDescription(),
////                form.getLocation(),
////                form.getMaxPlayers(),
////                form.getGroupName());
////
////        return new ModelAndView("redirect:/session/" + sessionId + "/events/");
////    }
//
//}
