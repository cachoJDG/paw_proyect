package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.interfaces.exceptions.badrequest.InvalidEmailException;
import ar.edu.itba.paw.interfaces.exceptions.badrequest.InvalidRequestId;
import ar.edu.itba.paw.interfaces.exceptions.conflict.*;
import ar.edu.itba.paw.interfaces.exceptions.notfound.*;
import ar.edu.itba.paw.webapp.exception.InvalidPageException;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.auth.PawAuthUser;

import ar.edu.itba.paw.webapp.form.user.UserForm;
import ar.edu.itba.paw.webapp.utils.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@ControllerAdvice
public class GlobalControllerAdvice {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalControllerAdvice.class);
    private final UserService userService;
    private final MessageSource messageSource;

    public GlobalControllerAdvice(UserService userService,
            MessageSource messageSource) {
        this.userService = userService;
        this.messageSource = messageSource;
    }

    @ModelAttribute(value = "loggedUser", binding = false)
    public User injectLoggedUser() {
        Optional<PawAuthUser> maybeAuth = Utils.getOptionalLoggedUser();
        return maybeAuth.map(pawAuthUser -> userService.findUserById(pawAuthUser.getU_id())).orElse(null);
    }

    @ModelAttribute(value = "isLoggedIn", binding = false)
    public boolean injectIsLoggedIn() {
        return Utils.getOptionalLoggedUser().isPresent();
    }

    @ModelAttribute(value = "currentLocale", binding = false)
    public String currentLocale() {
        return LocaleContextHolder.getLocale().toLanguageTag();
    }

    @ExceptionHandler(ParticipantLimitExceededException.class)
    public ModelAndView handleParticipantLimit(
            ParticipantLimitExceededException ex,
            HttpServletRequest request) {

        @SuppressWarnings("unchecked")
        Map<String, String> pathVars = (Map<String, String>) request
                .getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);

        String sessionId = pathVars.get("sessionId");
        String eventId = pathVars.get("eventId");

        return new ModelAndView("redirect:/session/"
                + sessionId + "/events/"
                + eventId + "/assignTeams?error=participant.limit");
    }

    @ExceptionHandler(SessionFullException.class)
    public ModelAndView handleSessionFull(SessionFullException ex, HttpServletRequest request) {
        @SuppressWarnings("unchecked")
        Map<String, String> pathVars = (Map<String, String>) request
                .getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);

        String sessionId = pathVars.get("sessionId");
        LOGGER.warn("Sesión {} llena: {}", sessionId, ex.getMessage());

        // 1) Obtengo el locale actual
        Locale locale = LocaleContextHolder.getLocale();

        // 2) Mensaje internacionalizado (clave "invalid.page" en
        // i18n/messages*.properties)
        String errorMessage = messageSource.getMessage(
                "session.full",
                new Object[] {  },
                locale);
        return new ModelAndView("redirect:/session/" + sessionId + "/add-people?error="+ errorMessage);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ModelAndView handleUserNotFound(UserNotFoundException ex) {
        LOGGER.error("Usuario no encontrado", ex);
        return new ModelAndView("error/404");
    }

    @ExceptionHandler(InvalidPageException.class)
    public ModelAndView handleInvalidPage(
            InvalidPageException ex,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        LOGGER.warn("Parámetro page inválido en {}: {}",
                request.getRequestURI(), ex.getMessage());

        // 1) Obtengo el locale actual
        Locale locale = LocaleContextHolder.getLocale();

        // 2) Mensaje internacionalizado (clave "invalid.page" en
        // i18n/messages*.properties)
        String errorMessage = messageSource.getMessage(
                "invalid.page",
                new Object[] { ex.getPage() },
                locale);

        return new ModelAndView("redirect:/error/400?error=" + errorMessage);
    }

    @ExceptionHandler(UserExistsException.class)
    public ModelAndView handleUserExistsException(UserExistsException ex) {
        ModelAndView mav = new ModelAndView("register");
        UserForm form = new UserForm();
        form.setUsername(ex.getEmail());
        mav.addObject("registerForm", form);
        mav.addObject("error", "user.exists");
        LOGGER.warn("Attempted to create account with existing email: {}", ex.getEmail());
        return mav;
    }

    @ExceptionHandler(UserAlreadyInSessionException.class)
    public ModelAndView handleUserAlreadyInSession(UserAlreadyInSessionException ex, HttpServletRequest request) {
        @SuppressWarnings("unchecked")
        Map<String, String> pathVars = (Map<String, String>) request
                .getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);

        String sessionId = pathVars.get("sessionId");
        LOGGER.warn("User already in session {}: {}", sessionId, ex.getMessage());
        return new ModelAndView(
                "redirect:/session/" + sessionId + "/add-people?error=invite.error.alreadyInSession");
    }
    @ExceptionHandler(AlreadySentSessionInvitationException.class)
    public ModelAndView handleUserAlreadyInvitedToSession(AlreadySentSessionInvitationException ex, HttpServletRequest request) {
        @SuppressWarnings("unchecked")
        Map<String, String> pathVars = (Map<String, String>) request
                .getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);

        String sessionId = pathVars.get("sessionId");
        LOGGER.warn("User already Invited to session {}: {}", sessionId, ex.getMessage());
        return new ModelAndView(
                "redirect:/session/" + sessionId + "/add-people?error=invite.error.alreadyInvited");
    }

@ExceptionHandler(InvalidEmailException.class)
    public ModelAndView handleInvalidEmail(InvalidEmailException ex) {
        LOGGER.warn("Invalid email: {}", ex.getMessage());
        return new ModelAndView("login");
}

@ExceptionHandler(InvalidRequestId.class)
    public ModelAndView handleInvalidRequestId(InvalidRequestId ex) {
    LOGGER.warn("Invalid request id: {}", ex.getMessage());
    return new ModelAndView("redirect:/login?error=invalid_mailToken");
}

//TODO no se que tan buena práctica es guardarme cosas en la exception. IS FLASH ATTRIBUTE OK HERE?.
@ExceptionHandler(ReceiverNotFoundException.class)
public ModelAndView handleReceiverNotFound(ReceiverNotFoundException ex, RedirectAttributes redirectAttributes) {
  LOGGER.warn("Receiver not found: {}", ex.getEmail());
  redirectAttributes.addFlashAttribute("friendsFeedback", "NotFound");
  return new ModelAndView("redirect:/profile/" + ex.getSenderId() + "?activeMainTab=friends");
}

/// TODO no se que onda lo de flash attribute, si cambian el de arriba cambien este tambien supongo.
@ExceptionHandler(ReceiverIsGuestException.class)
public ModelAndView handleReceiverIsGuest(ReceiverIsGuestException ex, RedirectAttributes redirectAttributes) {
    LOGGER.warn("Receiver is Guest: {}", ex.getEmail());
    redirectAttributes.addFlashAttribute("friendsFeedback", "NotFound");
    return new ModelAndView("redirect:/profile/" + ex.getSenderId() + "?activeMainTab=friends");
}

@ExceptionHandler(InvitationToSelfException.class)
public ModelAndView handleInvitationToSelf(InvitationToSelfException ex, RedirectAttributes redirectAttributes) {
   LOGGER.warn("Usuario {} intentó enviarse una solicitud de amistad a sí mismo", ex.getUserId());
   redirectAttributes.addFlashAttribute("friendsFeedback", "SelfInvitation");
   return new ModelAndView("redirect:/profile/" + ex.getUserId() + "?activeMainTab=friends");
}

@ExceptionHandler(AlreadySentFriendRequestException.class)
public ModelAndView handleAlreadySentInvitation(AlreadySentFriendRequestException ex, RedirectAttributes redirectAttributes) {
    LOGGER.warn("Invitación ya enviada: usuario {} a usuario {}", ex.getSenderId(), ex.getReceiverId());
    redirectAttributes.addFlashAttribute("friendsFeedback", "AlreadySent");
    return new ModelAndView("redirect:/profile/" + ex.getSenderId() + "?activeMainTab=friends");
}


@ExceptionHandler(SessionNotFoundException.class)
public ModelAndView handleSessionNotFound() {
    LOGGER.error("Session not found");
    return new ModelAndView("error/404");
}

@ExceptionHandler(EventNotFoundException.class)
public ModelAndView handleEventNotFound() {
    LOGGER.error("Event not found");
    return new ModelAndView("error/404");
}

@ExceptionHandler(SessionRequestNotExistsException.class)
public ModelAndView handleSessionRequestNotExists() {
  LOGGER.error("Session request not exists");
  return new ModelAndView("redirect:/session/");
    }
}
