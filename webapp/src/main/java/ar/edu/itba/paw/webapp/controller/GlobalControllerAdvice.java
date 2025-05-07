package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.interfaces.exceptions.SessionFullException;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.auth.PawAuthUser;
import ar.edu.itba.paw.webapp.exception.UserNotfoundException;
import ar.edu.itba.paw.webapp.utils.WebappUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.PropertyEditorRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.format.FormatterRegistry;
import org.springframework.format.datetime.standard.DateTimeFormatterRegistrar;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@ControllerAdvice
public class GlobalControllerAdvice {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalControllerAdvice.class);
    private final UserService userService;

    @Autowired
    public GlobalControllerAdvice(UserService userService) {
        this.userService = userService;
    }


    @ModelAttribute(value = "loggedUser", binding = false)
    public User injectLoggedUser() {
        Optional<PawAuthUser> maybeAuth = WebappUtils.getOptionalLoggedUser();
        if (maybeAuth.isEmpty()) {
            return null;
        }
        return userService.findUserById(maybeAuth.get().getU_id()).orElse(null);
    }

    @ModelAttribute(value = "isLoggedIn", binding = false)
    public boolean injectIsLoggedIn() {
        return WebappUtils.getOptionalLoggedUser().isPresent();
    }

    @ModelAttribute(value ="currentLocale", binding = false)
    public String currentLocale() {
        return LocaleContextHolder.getLocale().toLanguageTag();
    }

    @ExceptionHandler(SessionFullException.class)
    public ModelAndView handleSessionFull(
            SessionFullException ex,
            HttpServletRequest request) {

        // Extrae {sessionId} de la URL
        @SuppressWarnings("unchecked")
        Map<String, String> pathVars = (Map<String, String>)
                request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);

        String sessionId = pathVars.get("sessionId");
        LOGGER.warn("Sesión {} llena: {}", sessionId, ex.getMessage());

        // Redirige incluyendo el código de error para mostrar alerta
        return new ModelAndView(
                "redirect:/session/" + sessionId + "/add-people?error=session.error.full"
        );
    }

    /**
     * Si en cualquier controlador se lanza UserNotfoundException,
     * mostramos página 404.
     */
    @ExceptionHandler(UserNotfoundException.class)
    public ModelAndView handleUserNotFound(UserNotfoundException ex) {
        LOGGER.error("Usuario no encontrado", ex);
        return new ModelAndView("error/404");
    }



}
