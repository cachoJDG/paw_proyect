package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.UserService;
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
import org.springframework.web.servlet.ModelAndView;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**  Aplica a todos los controladores de tu web-app  */
@ControllerAdvice
public class GlobalControllerAdvice {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalControllerAdvice.class);
    private final UserService userService;

    @Autowired
    public GlobalControllerAdvice(UserService userService) {
        this.userService = userService;
    }

    /* ------------------------------------------------------------------------
     * 1.  Atributos de modelo COMUNES
     * --------------------------------------------------------------------- */

    /** Inyecta siempre el usuario logueado (o null) con la key 'loggedUser'.  */
    @ModelAttribute("loggedUser")
    public User injectLoggedUser() {
        Optional<PawAuthUser> maybeAuth = WebappUtils.getOptionalLoggedUser();
        if (maybeAuth.isEmpty()) {
            return null;
        }
        return userService.findUserById(maybeAuth.get().getU_id()).orElse(null);
    }

    /** Útil en JSP para saber si hay sesión iniciada. */
    @ModelAttribute("isLoggedIn")
    public boolean injectIsLoggedIn() {
        return WebappUtils.getOptionalLoggedUser().isPresent();
    }

    /** Ejemplo: idioma actual del usuario (por si lo necesitas en las vistas). */
    @ModelAttribute("currentLocale")
    public String currentLocale() {
        return LocaleContextHolder.getLocale().toLanguageTag();
    }

    /* ------------------------------------------------------------------------
     * 2.  DataBinding global (formato de fechas dd/MM/yyyy <-> LocalDate)
     * --------------------------------------------------------------------- */
    @InitBinder
    public void globalBinder(WebDataBinder binder) {
        DateTimeFormatterRegistrar registrar = new DateTimeFormatterRegistrar();
        registrar.setDateFormatter(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        if (binder.getConversionService() instanceof FormatterRegistry) {
            registrar.registerFormatters((FormatterRegistry) binder.getConversionService());
        }
    }

    /* ------------------------------------------------------------------------
     * 3.  Manejadores de excepciones globales
     * --------------------------------------------------------------------- */

    /** 404 de usuarios.  Compártelo con cualquier controlador. */
    @ExceptionHandler(UserNotfoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ModelAndView handleUserNotFound() {
        return new ModelAndView("error/404");
    }

    /** 400 genérico: parámetro mal formado, etc. */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public Map<String, String> handleBadRequest(IllegalArgumentException ex) {
        LOGGER.error("Bad request: {}", ex.getMessage());
        Map<String, String> body = new HashMap<>();
        body.put("error", ex.getMessage());
        return body;
    }

//    /** 500 genérico: log y vista de error */
//    @ExceptionHandler(Exception.class)
//    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
//    public ModelAndView handleGeneric(Exception ex) {
//        LOGGER.error("Unexpected error", ex);
//        return new ModelAndView("error/500");
//    }
}
