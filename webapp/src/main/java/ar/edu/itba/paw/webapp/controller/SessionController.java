package ar.edu.itba.paw.webapp.controller;


import ar.edu.itba.paw.interfaces.ImageService;
import ar.edu.itba.paw.interfaces.MailService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.Session;
import ar.edu.itba.paw.models.SessionStats;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.auth.PawAuthUser;
import ar.edu.itba.paw.webapp.exception.UserNotfoundException;
import ar.edu.itba.paw.webapp.form.SessionCreateForm;
import ar.edu.itba.paw.webapp.form.UserForm;
import ar.edu.itba.paw.webapp.utils.WebappUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import javax.validation.Valid;
import java.security.Security;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/session")
public class SessionController {

    private final SessionService sessionService;
    private final UserService userService;
    private final MailService mailService;
    private final ImageService imageService;

    @Autowired
    public SessionController(final SessionService sessionService, final UserService userService,
                             final MailService mailService, ImageService imageService) {
        this.sessionService = sessionService;
        this.userService = userService;
        this.mailService = mailService;
        this.imageService = imageService;
    }
    @RequestMapping(path = "/{sessionId}/image", method = RequestMethod.POST)
    public ModelAndView addSessionImage(@PathVariable("sessionId") final long sessionId,
                                        @RequestParam("image") final MultipartFile image) {
        System.out.println("CONTROLLER");
        System.out.println("IMAGE: " + image.getOriginalFilename());
        imageService.uploadSessionImage(sessionId,image);
        return new ModelAndView("redirect:/session/" + sessionId);
    }

    //ResponseEntity<T> te permite basicamente devolver una custom HTTP response
    //vos le podes meter los headers que quieras, el content que quieras y el
    //status code que quieras.
    //aca la estoy usando con T = byte[] para agarrar la imagen que es un byte[]
    // si lo lees se explica solo mas o menos, al final yo te devuelvo una
    //responseEntity con el content (imageBytes), los headers y un httpStatus
    @RequestMapping(path = "/{sessionId}/image", method = RequestMethod.GET)
    public ResponseEntity<byte[]> getSessionImage(@PathVariable("sessionId") final long sessionId) {

        final byte[] imageBytes = imageService.getSessionImage(sessionId);
        System.out.println(Arrays.toString(imageBytes));
        if (imageBytes == null) {
            return ResponseEntity.notFound().build();
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_JPEG);
        return new ResponseEntity<>(imageBytes, headers, HttpStatus.OK);
    }



    @RequestMapping(method = RequestMethod.GET)
    public ModelAndView allSessions() {
        final ModelAndView mav = new ModelAndView("session/allSessions");
        mav.addObject("sessionCreateForm", new SessionCreateForm());
        mav.addObject("sessions", sessionService.getAllSession());
        Optional<PawAuthUser> loggedUser = WebappUtils.getOptionalLoggedUser();
        if (loggedUser.isPresent()) {
            mav.addObject("userSessions", sessionService.getUserSessionsIDs(loggedUser.get().getU_id()));
            Optional<User> user = userService.findUserById(loggedUser.get().getU_id());
            user.ifPresent(u -> mav.addObject("loggedUser", u));
        } else {
            mav.addObject("userSessions", Collections.emptyList());
        }

        return mav;
    }


    @RequestMapping(value = "/create", method = RequestMethod.GET)
    public ModelAndView createForm(@ModelAttribute("sessionCreateForm") final SessionCreateForm form) {
        return new ModelAndView("session/create");
    }

    @RequestMapping(value = "/create", method = RequestMethod.POST)
    public ModelAndView create(@Valid @ModelAttribute("sessionCreateForm") final SessionCreateForm form,
            final BindingResult errors) {

        if (errors.hasErrors()) {
            return createForm(form);
        }
        final Optional<Session> s = sessionService.createSession(
                WebappUtils.getLoggedUser().getU_id(),
                form.getDescription(),
                form.getLocation(),
                form.getSport(),
                form.getMaxPlayers());
        if (s.isEmpty()) {
            throw new RuntimeException("Session creation failed");
        }

        sessionService.joinSession(WebappUtils.getLoggedUser().getU_id(), s.get().getS_id());
        return s.map(value -> new ModelAndView("redirect:/session/" + value.getS_id()))
                .orElseGet(() -> createForm(form));
    }

    @RequestMapping("/{id:\\d+}")
    public ModelAndView sessionDetails(@PathVariable("id") final long sessionId){
        final ModelAndView mav = new ModelAndView("session/sessionDetails");
        mav.addObject("sessionDetails", sessionService.findSessionDetailsById(sessionId).orElseThrow(UserNotfoundException::new));
        mav.addObject("participants",sessionService.getSesionParticipants(sessionId));
        mav.addObject("sessionImage", imageService.getSessionImage(sessionId));
        return mav;
    }

    // @RequestMapping(value = "/create-session", method = RequestMethod.GET)

    @RequestMapping(value = "/join/{id:\\d+}", method = RequestMethod.POST)
    public ModelAndView joinSession(@PathVariable("id") final long sessionId) {




        // Should work with exceptions!
        sessionService.joinSession(WebappUtils.getLoggedUser().getU_id(), sessionId);

        // Send new member email to the session creator
        Optional<Session> sessionOptional = sessionService.findSessionById(sessionId);
        if (sessionOptional.isPresent()) {
            User sessionCreator = sessionService.getSessionCreator(sessionId);
            User newMember = userService.findUserById(WebappUtils.getLoggedUser().getU_id())
                    .orElseThrow(UserNotfoundException::new);
            // mailService.sendNewMemberEmail(sessionCreator.getMail(),
            // newMember.getMail());
        }

        return new ModelAndView("redirect:/session/" + sessionId + "/events/");
    }

    @RequestMapping(value = "/{sessionId}/", method = RequestMethod.POST)
    public ModelAndView seeSessionDetails(@PathVariable("sessionId") long sessionId) {

        final ModelAndView mav = new ModelAndView("session/sessionDetails");
        mav.addObject("sessionDetails",
                sessionService.findSessionDetailsById(sessionId).orElseThrow(UserNotfoundException::new));
        mav.addObject("participants", sessionService.getSesionParticipants(sessionId));
        return mav;
    }

    @RequestMapping(value = "/{sessionId}/", method = RequestMethod.GET)
    public ModelAndView seeSessionDetailsGet(@PathVariable("sessionId") long sessionId) {

        final ModelAndView mav = new ModelAndView("session/sessionDetails");
        mav.addObject("sessionDetails",
                sessionService.findSessionDetailsById(sessionId).orElseThrow(UserNotfoundException::new));
        mav.addObject("participants", sessionService.getSesionParticipants(sessionId));
        return mav;
    }

    @RequestMapping(value = "/{sessionId}/stats/", method = RequestMethod.GET)
    public ModelAndView seeSessionStats(@PathVariable("sessionId") long sessionId, PawAuthUser user) {

        final ModelAndView mav = new ModelAndView("stats/SessionStats");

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

}
