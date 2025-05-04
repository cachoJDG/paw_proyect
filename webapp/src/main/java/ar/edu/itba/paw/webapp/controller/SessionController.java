package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.auth.PawAuthUser;
import ar.edu.itba.paw.webapp.exception.UserNotfoundException;
import ar.edu.itba.paw.webapp.form.FilterForm;
import ar.edu.itba.paw.webapp.form.SessionCreateForm;
import ar.edu.itba.paw.webapp.form.user.UserInvitationForm;
import ar.edu.itba.paw.webapp.utils.WebappUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.validation.BeanPropertyBindingResult;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/session")
public class SessionController {

    private final SessionService sessionService;
    private final UserService userService;
    private final ImageService imageService;
    private final RequestsService requestsService;
    private final InvitationService invitationService;

    private static final Logger LOGGER = LoggerFactory.getLogger(SessionController.class);

    @Autowired
    public SessionController(final SessionService sessionService, final UserService userService,
            ImageService imageService, RequestsService requestsService, InvitationService invitationService, InvitationService invitationService1) {
        this.sessionService = sessionService;
        this.userService = userService;
        this.imageService = imageService;
        this.requestsService = requestsService;
        this.invitationService = invitationService1;
    }

    @RequestMapping(method = RequestMethod.GET)
    public ModelAndView allSessions(@Valid @ModelAttribute("filterForm") final FilterForm filterForm) {

        final ModelAndView mav = new ModelAndView("session/allSessions");
        mav.addObject("filterForm", filterForm);

        int pageNumber = filterForm.getPageOrDefault();
        int pageSize = filterForm.getSizeOrDefault();

        int pageMy = filterForm.getPageMyOrDefault();
        int sizeMy = filterForm.getSizeMyOrDefault();
        int pageJ = filterForm.getPageJoinedOrDefault();
        int sizeJ = filterForm.getSizeJoinedOrDefault();

        Optional<PawAuthUser> loggedUser = WebappUtils.getOptionalLoggedUser();
        List<SessionDetails> sessions;

        String location = filterForm.getLocation();
        String groupName = filterForm.getGroupName();
        String startDate = filterForm.getStartDate();
        String endDate = filterForm.getEndDate();
        boolean joinedGroups = Boolean.TRUE.equals(filterForm.getJoinedGroups());

        mav.addObject("sessionCreateForm", new SessionCreateForm());

        if (loggedUser.isPresent()) {
            UUID uId = loggedUser.get().getU_id();
            mav.addObject("userSessions", sessionService.getUserSessionsIDs(uId));
            mav.addObject("pendingRequests", requestsService.getUserPendingSessionsIDs(uId));
            userService.findUserById(uId).ifPresent(u -> mav.addObject("loggedUser", u));

            sessions = sessionService.getFilteredSessions(
                    location, groupName, startDate, endDate,
                    uId, joinedGroups, false,
                    pageNumber, pageSize);
            // MY GROUPS
            List<SessionDetails> myGroups = sessionService.getFilteredSessions(
                    null, null, null, null, uId, false, true, pageMy, sizeMy);
            mav.addObject("myGroups", myGroups);
            mav.addObject("pageMy", pageMy);
            mav.addObject("sizeMy", sizeMy);
            mav.addObject("hasNextMy", myGroups.size() >= sizeMy);

            // JOINED GROUPS
            List<SessionDetails> joined = sessionService.getFilteredSessions(
                    null, null, null, null, uId, true, false, pageJ, sizeJ);
            mav.addObject("myJoinedGroups", joined);
            mav.addObject("pageJoined", pageJ);
            mav.addObject("sizeJoined", sizeJ);
            mav.addObject("hasNextJoined", joined.size() >= sizeJ);

            // mav.addObject("myGroups", sessionService.getFilteredSessions(
            // null, null, null, null,
            // uId, false, true,
            // pageNumber, pageSize
            // ));
            //
            // mav.addObject("myJoinedGroups", sessionService.getFilteredSessions(
            // null, null, null, null,
            // uId, true, false,
            // pageNumber, pageSize
            // ));
        } else {
            mav.addObject("userSessions", Collections.emptyList());
            mav.addObject("loggedUser", null);
            sessions = sessionService.getFilteredSessions(
                    location, groupName, startDate, endDate,
                    null, false, false,
                    pageNumber, pageSize);
        }

        mav.addObject("sessions", sessions);
        return mav;
    }

    @RequestMapping(value = "/create", method = RequestMethod.GET)
    public ModelAndView createForm(@ModelAttribute("sessionCreateForm") final SessionCreateForm form) {
        return new ModelAndView("createSession");
    }

    @ModelAttribute("locations")
    public Location[] getLocations() {
        return Location.values();
    }

    @RequestMapping(value = "/create", method = RequestMethod.POST)
    public ModelAndView create(@Valid @ModelAttribute("sessionCreateForm") SessionCreateForm form,
            BindingResult errors) {

        if (errors.hasErrors()) {
            // 1) Creamos un FilterForm con valores por defecto
            FilterForm filterForm = new FilterForm();
            ModelAndView mav = allSessions(filterForm);
            // Reemplazamos el createForm con el form que vino
            mav.addObject("sessionCreateForm", form);
            // Forzamos apertura de modal
            mav.addObject("openModal", true);
            return mav;
        }

        Optional<Session> s = sessionService.createSession(
                WebappUtils.getLoggedUser().getU_id(),
                form.getDescription(),
                form.getLocation(),
                form.getSport(),
                form.getMaxPlayers(),
                form.getGroupName(),
                form.getIsPrivate()
        );

        if (s.isEmpty()) {
            throw new RuntimeException("Session creation failed");
        }

        sessionService.joinSession(WebappUtils.getLoggedUser().getU_id(), s.get().getS_id());
        return s
                .map(v -> new ModelAndView("redirect:/session/" + v.getS_id() + "/events/"))
                .orElseGet(() -> createForm(form));
    }

    @RequestMapping(value = "/join/{id:\\d+}", method = RequestMethod.POST)
    public ModelAndView joinSession(@PathVariable("id") final long sessionId) {

        // Should work with Exceptions!
        sessionService.joinSession(WebappUtils.getLoggedUser().getU_id(), sessionId);
        return new ModelAndView("redirect:/session/" + sessionId + "/events/");
    }

    @DeleteMapping("/{sessionId}/cancel")
    public ModelAndView deleteSession(@PathVariable("sessionId") final long sessionId) {
        sessionService.deleteSession(sessionId);
        return new ModelAndView("redirect:/session/");
    }

    // GET para abrir pantalla de invitar personas
    @RequestMapping(value = "/{sessionId}/add-people", method = RequestMethod.GET)
    public ModelAndView addPeopleToSession(@PathVariable("sessionId") final long sessionId) {
        final ModelAndView mav = new ModelAndView("session/addPeople");

        Optional<Session> sessionOptional = sessionService.findSessionById(sessionId);
        if (sessionOptional.isEmpty()) {
            // Manejo de error si no existe la sesión (podrías redirigir o lanzar error)
            return new ModelAndView("redirect:/session/");
        }

        Session session = sessionOptional.get();

        mav.addObject("userInvitationForm", new UserInvitationForm());
        mav.addObject("sessionId", sessionId);

        return mav;
    }

    // POST para invitar un usuario existente todo Mandarle el mail
    /*
     * @RequestMapping(value = "/{sessionId}/invite/existing/", method =
     * RequestMethod.POST)
     * public ModelAndView
     * inviteExistingUser(@ModelAttribute("userInvitationForm") @Valid
     * UserInvitationForm form,
     * BindingResult errors,
     *
     * @PathVariable String sessionId) {
     *
     * final ModelAndView mav = new ModelAndView();
     *
     * //Todo lo que pasa es que el validationForm esta pensado para el otro tipo
     * que no tiene datos
     * if (errors.hasErrors()) {
     * LOGGER.warn("Validation errors inviting existing user {} to session {}",
     * form.getEmail(), sessionId);
     * }
     *
     * try {
     * UUID userId = userService.findUserByUsername(form.getEmail())
     * .orElseThrow(() -> {
     * LOGGER.warn("User not found with email {}", form.getEmail());
     * return new UserNotfoundException();
     * }).getU_id();
     *
     * sessionService.joinSession(userId, Long.parseLong(sessionId));
     * // @RequestMapping(value = "/join/{id:\\d+}", method = RequestMethod.POST)
     * Todo nico mail
     *
     * return new ModelAndView("redirect:/session/" + sessionId + "/add-people");
     *
     * } catch (Exception e) {
     * LOGGER.error("Error while adding existing user {} to session {}: {}",
     * form.getEmail(), sessionId, e.getMessage(), e);
     * mav.setViewName("session/addPeople");
     * mav.addObject("userInvitationForm", form);
     * mav.addObject("inviteError", true);
     * return mav;
     * }
     * }
     */

    // POST para invitar un nuevo usuario
    @RequestMapping(value = "/{sessionId}/invite/new/", method = RequestMethod.POST)
    public ModelAndView inviteNewUser(
            @PathVariable("sessionId") long sessionId,
            @RequestParam("name") String name,
            @RequestParam("email") String email,
            @RequestParam(value = "message", defaultValue = "") String message) {

        LOGGER.info("Inviting new user {} to session {}", email, sessionId);

        invitationService.inviteNewUser(
                sessionId,
                name,
                email,
                message);

        return new ModelAndView("redirect:/session/" + sessionId + "/add-people/");
    }

    @RequestMapping(value = "/{sessionId}/stats/", method = RequestMethod.GET)
    public ModelAndView seeSessionStats(@PathVariable("sessionId") long sessionId, PawAuthUser user) {

        final ModelAndView mav = new ModelAndView("stats/SessionStats");

        /// todo usa get sessionWithUserStats en vez de hacer el mapa aca
        // List<UserWithSessionStats> s =
        // sessionService.getSessionStatsWithUser(sessionId);

        mav.addObject("sessionDetails", sessionService.findSessionDetailsById(sessionId)
                .orElseThrow(UserNotfoundException::new));

        List<SessionStats> stats = sessionService.getSessionStats(sessionId);
        List<User> participants = sessionService.getSesionParticipants(sessionId);
        Map<String, SessionStats> emailStatsMap = mapEmailToStats(stats, participants);

        mav.addObject("emailStatsMap", emailStatsMap);

        return mav;
    }

    @RequestMapping(value = "/{sessionId}/stats/", method = RequestMethod.POST)
    public ModelAndView seeSessionStatsPost(@PathVariable("sessionId") long sessionId) {

        final ModelAndView mav = new ModelAndView("stats/SessionStats");
        List<SessionStats> stats = sessionService.getSessionStats(sessionId);
        mav.addObject("sessionDetails",
                sessionService.findSessionDetailsById(sessionId).orElseThrow(UserNotfoundException::new));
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

    @RequestMapping(value = "/{sessionId}/join-from-email", method = RequestMethod.GET)
    public ModelAndView joinFromEmail(@PathVariable("sessionId") final long sessionId) {
        UUID userId = WebappUtils.getLoggedUser().getU_id();
        sessionService.joinSession(userId, sessionId);
        return new ModelAndView("redirect:/session/");
    }

}
