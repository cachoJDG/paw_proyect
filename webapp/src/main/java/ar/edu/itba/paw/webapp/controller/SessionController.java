package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.models.session.SessionDetails;
import ar.edu.itba.paw.webapp.exception.InvalidPageException;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.form.EditGroupForm;
import ar.edu.itba.paw.webapp.form.FilterForm;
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
    private final UserService userService;

    @Autowired
    public SessionController(final SessionService sessionService, RequestsService requestsService,
            InvitationService invitationService, UserService userService) {
        this.sessionService = sessionService;
        this.requestsService = requestsService;
        this.invitationService = invitationService;
        this.userService = userService;
    }

    @RequestMapping(method = RequestMethod.GET)
    public ModelAndView allSessions(@Valid @ModelAttribute("filterForm") final FilterForm filterForm,
            BindingResult bindingResult,
            @ModelAttribute("loggedUser") final User loggedUser) {

        final ModelAndView mav = new ModelAndView("session/allSessions");
        mav.addObject("filterForm", filterForm);

        int pageNumber = filterForm.getPageOrDefault();
        int pageSize = filterForm.getPageSizeOrDefault();
        int pageMy = filterForm.getPageMyOrDefault();
        int pageJ = filterForm.getPageJoinedOrDefault();

        Integer errorPageNumber = null;
        if (bindingResult.hasFieldErrors("page")) {
            errorPageNumber = filterForm.getPage();
        } else if (bindingResult.hasFieldErrors("pageMy")) {
            errorPageNumber = filterForm.getPageMy();
        } else if (bindingResult.hasFieldErrors("pageJoined")) {
            errorPageNumber = filterForm.getPageJoined();
        } else if (bindingResult.hasFieldErrors("pageSize")) {
            throw new InvalidPageException(filterForm.getPageSize());
        }
        if (errorPageNumber != null) {
            throw new InvalidPageException(errorPageNumber);
        }


        String location = filterForm.getLocation();
        String groupName = filterForm.getGroupName();
        String startDate = filterForm.getStartDate();
        String endDate = filterForm.getEndDate();
        boolean joinedGroups = Boolean.TRUE.equals(filterForm.getJoinedGroups());
        boolean isMyGroups = Boolean.TRUE.equals(filterForm.getMyGroups());
        boolean isPrivate = Boolean.TRUE.equals(filterForm.getIsPrivate());
        boolean withFriends = Boolean.TRUE.equals(filterForm.getWithFriends());
        String sport = filterForm.getSport();

        mav.addObject("sessionCreateForm", new SessionCreateForm());

        if (loggedUser != null) {
            UUID uId = loggedUser.getuId();
            mav.addObject("userSessions", sessionService.getUserSessionsIDs(uId));
            mav.addObject("pendingRequests", requestsService.getUserPendingSessionsIDs(uId));
            long totalCount = sessionService.countFilteredSessions(
                    location, groupName, startDate, endDate,
                    uId, joinedGroups, isMyGroups, isPrivate, sport, withFriends);
            int totalPages = (int) Math.ceil((double) totalCount / pageSize);

            mav.addObject("totalPages", totalPages);
            mav.addObject("pageSize", pageSize);

//            sessions = sessionService.getFilteredSessions(
//                    location, groupName, startDate, endDate,
//                    uId, joinedGroups, isMyGroups, isPrivate,withFriends, sport,
//                    pageNumber, pageSize);
//

//
//            Map<Long, List<User>> sessionFriends = new HashMap<>();
//            for (Session session : sessions) {
//                List<User> friendsInSession = sessionService.getFriendsInSession(loggedUser.getuId(), session.getsId());
//                if (!friendsInSession.isEmpty()) {
//                    sessionFriends.put(session.getsId(), friendsInSession);
//                }
//            }
            Map<Session, List<User>> sessionFriends = sessionService.getFilteredSessionsWithFriends(
                    location, groupName, startDate, endDate,
                    uId, joinedGroups, isMyGroups, isPrivate, withFriends, sport,
                    pageNumber, pageSize);
            mav.addObject("sessionsWithFriends", sessionFriends);
            mav.addObject("sessions",sessionFriends.keySet());


            // MY GROUPS
//            List<Session> myGroups = sessionService.getFilteredSessions(
//                    null, null, null, null, uId, false, true, false,false, null, pageMy, pageSize);

            Map<Session, List<User>> mySessionsWithFriends = sessionService.getFilteredSessionsWithFriends(
                    null, null, null, null, uId, false, true, false,false, null, pageMy, pageSize);

            mav.addObject("myGroups", mySessionsWithFriends.keySet());
            mav.addObject("myGroupsWithFriends", mySessionsWithFriends);
            mav.addObject("pageMy", pageMy);
            mav.addObject("hasNextMy", mySessionsWithFriends.size() >= pageSize);




//            // JOINED GROUPS
//            List<Session> joined = sessionService.getFilteredSessions(
//                    null, null, null, null, uId, true, false, false, false,null, pageJ, pageSize);

            Map<Session, List<User>> joinedSessionsWithFriends = sessionService.getFilteredSessionsWithFriends(null, null, null, null, uId, true, false, false, false,null, pageJ, pageSize);

            mav.addObject("myJoinedGroups", joinedSessionsWithFriends.keySet());
            mav.addObject("myJoinedGroupsWithFriends", joinedSessionsWithFriends);
            mav.addObject("pageJoined", pageJ);
            mav.addObject("hasNextJoined", joinedSessionsWithFriends.size() >= pageSize);




        } else {
            // Paginacion para anonimos
            long totalCount = sessionService.countFilteredSessions(
                    location, groupName, startDate, endDate,
                    null,false,false, isPrivate, sport, withFriends);
            int totalPages = (int) Math.ceil((double) totalCount / pageSize);

            mav.addObject("totalPages", totalPages);
            mav.addObject("pageSize", pageSize);
            // Lo necesario para anonimos
            mav.addObject("userSessions", Collections.emptyList());
            mav.addObject("loggedUser", null);
            List<Session>sessions = sessionService.getFilteredSessions(
                    location, groupName, startDate, endDate,
                    null, false, false, isPrivate, withFriends,sport,
                    pageNumber, pageSize);

            // Initialize matchesLastMonth for anonymous users
            mav.addObject("sessions", sessions);

        }
        // En el controlador que prepara los datos para allSessions.jsp

        return mav;
    }

    @ModelAttribute("locations")
    public Location[] getLocations() {
        return Location.values();
    }

    @ModelAttribute("sports")
    public Sports[] getSports() {
        return Sports.values();
    }

    @RequestMapping(value = "/create", method = RequestMethod.POST)
    public ModelAndView create(@Valid @ModelAttribute("sessionCreateForm") SessionCreateForm form,
            BindingResult errors, RedirectAttributes redirectAttributes,
            @ModelAttribute("loggedUser") final User loggedUser) {

        if (errors.hasErrors()) {
            // 1) Creamos un FilterForm con valores por defecto
            FilterForm filterForm = new FilterForm();
            ModelAndView mav = allSessions(filterForm, errors, loggedUser);
            // Reemplazamos el createForm con el form que vino
            mav.addObject("sessionCreateForm", form);
            // Forzamos apertura de modal
            mav.addObject("openModal", true);
            return mav;
        }

        Session s = sessionService.createSession(
                loggedUser.getuId(),
                form.getDescription(),
                form.getLocation(),
                form.getSport(),
                form.getMaxPlayers(),
                form.getGroupName(),
                form.getIsPrivate());

        sessionService.joinSession(loggedUser.getuId(), s.getsId());
        return new ModelAndView("redirect:/session/" + s.getsId() + "/events/");
    }

    @RequestMapping(value = "/join/{id:\\d+}", method = RequestMethod.POST)
    public ModelAndView joinSession(@PathVariable("id") final long sessionId,
            RedirectAttributes redirectAttributes,
            @ModelAttribute("loggedUser") final User loggedUser) {

        sessionService.joinSession(loggedUser.getuId(), sessionId);
        return new ModelAndView("redirect:/session/" + sessionId + "/events/");
    }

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

        // estos usuarios son los amigos que tengo - los que estan en la sesion - los
        // que ya estan invitados
        // lo condenso en una sola lista para iterar en el jsp.



         // Tamaño de página para amigos a invitar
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
            /// seleccionados
            return addPeopleToSession(sessionId, new UserInvitationForm(), null, null,1);
        }
        invitationService.inviteFriendsToSession(sessionId, friendIds);
        return new ModelAndView("redirect:/session/" + sessionId + "/add-people?success=invite.success.friends");
    }

    @RequestMapping(value = "/{sessionId}/join-from-email/{userId}", method = RequestMethod.GET)
    public ModelAndView joinFromEmail(@PathVariable("sessionId") final long sessionId,
            @PathVariable("userId") final UUID userId,
            @ModelAttribute("loggedUser") final User loggedUser) {
        ModelAndView mav = new ModelAndView("session/confirmJoinFromMail");
        mav.addObject("sessionId", sessionId);
        mav.addObject("userMail", loggedUser.getMail());
        return mav;
    }

    @RequestMapping(value = "/{sessionId}/join-from-email/{userId}", method = RequestMethod.POST)
    public ModelAndView joinFromMailPost(@PathVariable long sessionId, @PathVariable("userId") final UUID userId,
            @ModelAttribute("loggedUser") final User loggedUser) {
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
            @ModelAttribute("editGroupForm") final EditGroupForm form,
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
    public ModelAndView exitGroup(@PathVariable("sessionId") long sessionId,
            @ModelAttribute("loggedUser") final User loggedUser) {
        sessionService.exitSession(loggedUser.getuId(), sessionId);
        return new ModelAndView("redirect:/session/");
    }

    @RequestMapping(value = "/{sessionId}/edit", method = RequestMethod.POST)
    public ModelAndView editGroup(
            @PathVariable("sessionId") long sessionId,
            @Valid @ModelAttribute("editGroupForm") EditGroupForm form,
            BindingResult errors,
            RedirectAttributes redirectAttributes) {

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
