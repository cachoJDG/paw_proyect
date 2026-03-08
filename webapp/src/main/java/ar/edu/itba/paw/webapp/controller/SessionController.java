package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.webapp.auth.PawAuthUser;
import ar.edu.itba.paw.webapp.exception.InvalidPageException;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.form.EditSessionForm;
import ar.edu.itba.paw.webapp.form.rest.FilterForm;
import ar.edu.itba.paw.webapp.form.SessionCreateForm;
import ar.edu.itba.paw.webapp.form.user.UserInvitationForm;
import ar.edu.itba.paw.webapp.utils.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;
import java.util.*;

@Controller
@RequestMapping("/session")
public class SessionController {

    private final SessionService sessionService;
    private final RequestsService requestsService;
    private final InvitationService invitationService;

    private static final int FRIENDS_PAGE_SIZE = 5; // Tamaño de página para amigos a invitar

    private static final Logger LOGGER = LoggerFactory.getLogger(SessionController.class);


    @Autowired
    public SessionController(final SessionService sessionService, RequestsService requestsService,
            InvitationService invitationService) {
        this.sessionService = sessionService;
        this.requestsService = requestsService;
        this.invitationService = invitationService;

    }

//    @RequestMapping(method = RequestMethod.GET)
//    public ModelAndView allSessions(@Valid @ModelAttribute("filterForm") final FilterForm filterForm,
//            BindingResult bindingResult) {
//
//        final ModelAndView mav = new ModelAndView("session/allSessions");
//        mav.addObject("filterForm", filterForm);
//
//        int pageNumber = filterForm.getPageOrDefault();
//        int pageSize = filterForm.getPageSizeOrDefault();
//        int pageMy = filterForm.getPageMyOrDefault();
//        int pageJ = filterForm.getPageJoinedOrDefault();
//
//        Integer errorPageNumber = null;
//        if (bindingResult.hasFieldErrors("page")) {
//            errorPageNumber = filterForm.getPage();
//        } else if (bindingResult.hasFieldErrors("pageMy")) {
//            errorPageNumber = filterForm.getPageMy();
//        } else if (bindingResult.hasFieldErrors("pageJoined")) {
//            errorPageNumber = filterForm.getPageJoined();
//        } else if (bindingResult.hasFieldErrors("pageSize")) {
//            throw new InvalidPageException(filterForm.getPageSize());
//        }
//        if (errorPageNumber != null) {
//            throw new InvalidPageException(errorPageNumber);
//        }
//        Sports sport = null;
//        if(!bindingResult.hasFieldErrors("sport")){
//            sport = filterForm.getSport() != null && !filterForm.getSport().isEmpty() ? Sports.valueOf(filterForm.getSport()) : null;
//        }
//        if(bindingResult.hasFieldErrors("location")){
//            filterForm.setLocation(null);
//        }
//
//
//
//
//        String location = filterForm.getLocation();
//        String groupName = filterForm.getGroupName();
//        String startDate = filterForm.getStartDate();
//        String endDate = filterForm.getEndDate();
//        boolean joinedGroups = Boolean.TRUE.equals(filterForm.getJoinedGroups());
//        boolean isMyGroups = Boolean.TRUE.equals(filterForm.getMyGroups());
//        boolean isPrivate = Boolean.TRUE.equals(filterForm.getIsPrivate());
//        boolean withFriends = Boolean.TRUE.equals(filterForm.getWithFriends());
//
//
//        mav.addObject("sessionCreateForm", new SessionCreateForm());
//
//        Optional<PawAuthUser> maybeUser = Utils.getOptionalLoggedUser();
//        if (maybeUser.isPresent()) {
//            UUID uId = maybeUser.get().getU_id();
//            mav.addObject("userSessions", sessionService.getUserSessionsIDs(uId));
//            mav.addObject("pendingRequests", requestsService.getUserPendingSessionsIDs(uId));
//            long totalCount = sessionService.countFilteredSessions(
//                    location, groupName, startDate, endDate,
//                    uId, joinedGroups, isMyGroups, isPrivate, sport, withFriends);
//            int totalPages = (int) Math.ceil((double) totalCount / pageSize);
//
//            mav.addObject("totalPages", totalPages);
//            mav.addObject("pageSize", pageSize);
//
//            Map<Session, List<User>> sessionFriends = sessionService.getFilteredSessionsWithFriends(
//                    location, groupName, startDate, endDate,
//                    uId, joinedGroups, isMyGroups, isPrivate, withFriends, sport,
//                    pageNumber, pageSize);
//            mav.addObject("sessionsWithFriends", sessionFriends);
//            mav.addObject("sessions",sessionFriends.keySet());
//
//            Map<Session, List<User>> mySessionsWithFriends = sessionService.getFilteredSessionsWithFriends(
//                    null, null, null, null, uId, false, true, false,false, null, pageMy, pageSize);
//
//            mav.addObject("myGroups", mySessionsWithFriends.keySet());
//            mav.addObject("myGroupsWithFriends", mySessionsWithFriends);
//            mav.addObject("pageMy", pageMy);
//            mav.addObject("hasNextMy", mySessionsWithFriends.size() >= pageSize);
//
//
//
//            Map<Session, List<User>> joinedSessionsWithFriends = sessionService.getFilteredSessionsWithFriends(null, null, null, null, uId, true, false, false, false,null, pageJ, pageSize);
//
//            mav.addObject("myJoinedGroups", joinedSessionsWithFriends.keySet());
//            mav.addObject("myJoinedGroupsWithFriends", joinedSessionsWithFriends);
//            mav.addObject("pageJoined", pageJ);
//            mav.addObject("hasNextJoined", joinedSessionsWithFriends.size() >= pageSize);
//
//
//
//
//        } else {
//            // Paginacion para anonimos
//            long totalCount = sessionService.countFilteredSessions(
//                    location, groupName, startDate, endDate,
//                    null,false,false, isPrivate, sport, withFriends);
//            int totalPages = (int) Math.ceil((double) totalCount / pageSize);
//
//            mav.addObject("totalPages", totalPages);
//            mav.addObject("pageSize", pageSize);
//            // Lo necesario para anonimos
//            mav.addObject("userSessions", Collections.emptyList());
//            mav.addObject("loggedUser", null);
//            List<Session>sessions = sessionService.getFilteredSessions(
//                    location, groupName, startDate, endDate,
//                    null, false, false, isPrivate, withFriends,sport,
//                    pageNumber, pageSize);
//
//            // Initialize matchesLastMonth for anonymous users
//            mav.addObject("sessions", sessions);
//
//        }
//        return mav;
//    }

    @ModelAttribute("locations")
    public Location[] getLocations() {
        return Location.values();
    }

    @ModelAttribute("sports")
    public Sports[] getSports() {
        return Sports.values();
    }

//    @RequestMapping(value = "/create", method = RequestMethod.POST)
//    public ModelAndView create(@Valid @ModelAttribute("sessionCreateForm") SessionCreateForm form,
//            BindingResult errors, RedirectAttributes redirectAttributes
//            ) {
//
//        if (errors.hasErrors()) {
//            FilterForm filterForm = new FilterForm();
//            ModelAndView mav = allSessions(filterForm, errors);
//            mav.addObject("sessionCreateForm", form);
//            mav.addObject("openModal", true);
//            return mav;
//        }
//
//        Session s = sessionService.createSession(
//                Utils.getLoggedUser().getU_id(),
//                form.getDescription(),
//                form.getLocation(),
//                Sports.valueOf(form.getSport()),
//                form.getMaxPlayers(),
//                form.getGroupName(),
//                form.getIsPrivate());
//
//        sessionService.joinSession(Utils.getLoggedUser().getU_id(), s.getsId());
//        return new ModelAndView("redirect:/session/" + s.getsId() + "/events/");
//    }

//    @RequestMapping(value = "/join/{id:\\d+}", method = RequestMethod.POST)
//    public ModelAndView joinSession(@PathVariable("id") final long sessionId,
//            RedirectAttributes redirectAttributes
//            ) {
//
//        sessionService.joinSession(Utils.getLoggedUser().getU_id(), sessionId);
//        return new ModelAndView("redirect:/session/" + sessionId + "/events/");
//    }

    @DeleteMapping("/{sessionId}/cancel")
    public ModelAndView deleteSession(@PathVariable("sessionId") final long sessionId) {
        sessionService.deleteSession(sessionId);
        return new ModelAndView("redirect:/session/");
    }

    @RequestMapping(value = "/{sessionId}/add-people", method = RequestMethod.GET)
    public ModelAndView addPeopleToSession(@PathVariable("sessionId") final long sessionId,
            @ModelAttribute("userInvitationForm") final UserInvitationForm loggedUser,
            @RequestParam(required = false) String error,
            @RequestParam(value = "success", required = false) String success,
                                           @RequestParam(value = "friendsPage",required = false,defaultValue = "1") Integer friendsPage) {

        final ModelAndView mav = new ModelAndView("session/addPeople");
        List<User> usersToInvite = sessionService.getUserFriendsNotInSessionNorInvited(Utils.getLoggedUser().getU_id(),sessionId, friendsPage,FRIENDS_PAGE_SIZE);

        mav.addObject("friendsListToInvite", usersToInvite);
        mav.addObject("friendsPage", friendsPage);
        mav.addObject("hasNextFriendsPage", !sessionService.getUserFriendsNotInSessionNorInvited(Utils.getLoggedUser().getU_id(),sessionId, friendsPage+1,FRIENDS_PAGE_SIZE).isEmpty());
        mav.addObject("pageSize", FRIENDS_PAGE_SIZE);
        mav.addObject("userInvitationForm", loggedUser);
        mav.addObject("sessionId", sessionId);

        if (error != null) {
            mav.addObject("error", error);
        }

        if (success != null) {
            mav.addObject("success", success);
        }

        return mav;
    }

    // POST para invitar un nuevo usuario
    @RequestMapping(value = "/{sessionId}/invite/new/", method = RequestMethod.POST)
    public ModelAndView inviteNewUser(
            @PathVariable("sessionId") long sessionId,
            @Valid @ModelAttribute("userInvitationForm") final UserInvitationForm loggedUser, BindingResult errors) {
        if (errors.hasErrors()) {
            return addPeopleToSession(sessionId, loggedUser, null, null,1);
        }

        invitationService.inviteNewUser(
                sessionId,
                loggedUser.getEmail());

        return new ModelAndView("redirect:/session/" + sessionId + "/add-people/?success=invite.success");
    }

    @RequestMapping(value = "/{sessionId}/invite/friends", method = RequestMethod.POST)
    public ModelAndView inviteFriends(
            @PathVariable("sessionId") long sessionId,
            @RequestParam(value = "friendIds") List<UUID> friendIds) {

        // Check if any friends were selected
        if (friendIds == null || friendIds.isEmpty()) {
            /// TODO aca habria que poner una alerta de error de que no hay amigos

            return addPeopleToSession(sessionId, new UserInvitationForm(), null, null,1);
        }
        invitationService.inviteFriendsToSession(sessionId, friendIds);
        return new ModelAndView("redirect:/session/" + sessionId + "/add-people?success=invite.success.friends");
    }

    @RequestMapping(value = "/{sessionId}/join-from-email/{userId}", method = RequestMethod.GET)
    public ModelAndView joinFromEmail(@PathVariable("sessionId") final long sessionId,
            @PathVariable("userId") final UUID userId) {
        ModelAndView mav = new ModelAndView("session/confirmJoinFromMail");
        mav.addObject("sessionId", sessionId);
        mav.addObject("userMail", Utils.getLoggedUser().getUsername());
        return mav;
    }

    @RequestMapping(value = "/{sessionId}/join-from-email/{userId}", method = RequestMethod.POST)
    public ModelAndView joinFromMailPost(@PathVariable long sessionId, @PathVariable("userId") final UUID userId) {
        ModelAndView mav = new ModelAndView("redirect:/session/" + sessionId + "/events/");
        invitationService.acceptInvitation(sessionId, userId);
        return mav;
    }

    @RequestMapping(value = "/{sessionId}/removeUser", method = RequestMethod.POST)
    public ModelAndView deleteUser(@PathVariable("sessionId") long sessionId,
            @RequestParam("userId") UUID userId) {
        sessionService.deleteUserFromSession(userId, sessionId);
        return new ModelAndView("redirect:/session/" + sessionId + "/events/");
    }

    @RequestMapping(value = "/{sessionId}/edit", method = RequestMethod.GET)
    public ModelAndView editGroup(
            @ModelAttribute("editGroupForm") final EditSessionForm form,
            @PathVariable("sessionId") long sessionId) {

        ModelAndView mav = new ModelAndView("session/editGroup");

        Session session = sessionService.findSessionById(sessionId);
        form.setDescription(session.getDescription());
        form.setLocation(session.getLocation());
        form.setMaxPlayers(session.getMaxPlayers());
        form.setGroupName(session.getGroupName());
        mav.addObject("sessionId", sessionId);
        return mav;
    }

    @RequestMapping(value = "/{sessionId}/exit", method = RequestMethod.POST)
    public ModelAndView exitGroup(@PathVariable("sessionId") long sessionId) {
        sessionService.exitSession(Utils.getLoggedUser().getU_id(), sessionId);
        return new ModelAndView("redirect:/session/");
    }

    @RequestMapping(value = "/{sessionId}/edit", method = RequestMethod.POST)
    public ModelAndView editGroup(
            @PathVariable("sessionId") long sessionId,
            @Valid @ModelAttribute("editGroupForm") EditSessionForm form,
            BindingResult errors) {

        if (errors.hasErrors()) {
            ModelAndView mav = editGroup(form, sessionId);
            mav.addObject("sessionId", sessionId);
            return mav;
        }

        sessionService.updateSession(
                sessionId,
                form.getDescription(),
                form.getLocation(),
                form.getMaxPlayers(),
                form.getGroupName());

        return new ModelAndView("redirect:/session/" + sessionId + "/events/");
    }

}
