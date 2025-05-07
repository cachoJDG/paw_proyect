package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.EventsService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.webapp.form.user.PasswordForm;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.form.user.UserDetailsForm;
import ar.edu.itba.paw.webapp.form.user.UserForm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private static final int DEFAULT_PAGE_UPCOMING = 1;
    private static final int DEFAULT_PAGE_PAST     = 1;
    private static final int DEFAULT_PAGE_SIZE     = 7;

    private final UserService userService;
    private final EventsService eventsService;
    private static final Logger LOGGER = LoggerFactory.getLogger(ProfileController.class);

    @Autowired
    public ProfileController(final UserService userService, EventsService eventsService) {
        this.userService = userService;
        this.eventsService = eventsService;
    }

    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public ModelAndView showProfile(
            @PathVariable UUID id,
            @RequestParam(value="pageUpcoming", defaultValue="1") int pageUpcoming,
            @RequestParam(value="pagePast",     defaultValue="1") int pagePast,
            @RequestParam(value="pageSize",     defaultValue="7") int pageSize) {
        Optional<User> maybeUser = userService.findUserById(id);
        if (!maybeUser.isPresent()) {
            return new ModelAndView("error/404");
        }

        User user = maybeUser.get();
        ModelAndView mav = new ModelAndView("profile2");
        mav.addObject("user", user);

        // Formulario de datos personales
        UserDetailsForm detailsForm = new UserDetailsForm();
        detailsForm.setFirstName(user.getFirstName());
        detailsForm.setLastName(user.getLastName());
        detailsForm.setLanguage(user.getU_language());
        mav.addObject("userDetailsForm", detailsForm);

        // Formulario de contraseña
        PasswordForm pwdForm = new PasswordForm();
        mav.addObject("passForm", pwdForm);
        mav.addObject("FootballEvents",userService.getFootballStatsByUserId(id));
        mav.addObject("TennisEvents",userService.getTennisStatsByUserId(id));
        mav.addObject("TotalSessions",userService.getMyTotalSessions(id));
        mav.addObject("TotalEvents",userService.getMyTotalEvents(id));

        mav.addObject("upcomingEvents",
                eventsService.getUpcomingEventsByUserId(id, pageUpcoming, pageSize));
        mav.addObject("pastEvents",
                eventsService.getPastEventsByUserId(id, pagePast, pageSize));
        mav.addObject("uploadedEvents",
                eventsService.getUploadedEventsByUserId(id, pagePast, pageSize));

        mav.addObject("currentPageUpcoming", pageUpcoming);
        mav.addObject("currentPagePast",     pagePast);
        mav.addObject("pageSize",            pageSize);

//        mav.addObject("PastEvents",eventsService.getAllEventsByUserId(id).get("past"));
//        mav.addObject("UpcomingEvents",eventsService.getAllEventsByUserId(id).get("upcoming"));
//        mav.addObject("uploadedEvents",eventsService.getAllEventsByUserId(id).get("already_uploaded"));
        return mav;
    }

    @RequestMapping(value = "/{id}/password", method = RequestMethod.POST)
    public ModelAndView changePassword(@PathVariable UUID id,
            @Valid @ModelAttribute("passForm") PasswordForm form,
            BindingResult errors, RedirectAttributes redirectAttributes) {

        if (errors.hasErrors()) {
            // Renderizamos de nuevo la vista con errores
            ModelAndView mav = showProfile(id,DEFAULT_PAGE_UPCOMING, DEFAULT_PAGE_PAST, DEFAULT_PAGE_SIZE);
            mav.addObject("org.springframework.validation.BindingResult.userForm", errors);
            mav.addObject("passForm", form);
            mav.addObject("openPasswordModal", true);
            return mav;
        }
        LOGGER.error("Changing password for user {}", id);

        userService.updatePassword(id, form.getPassword());

        return new ModelAndView("redirect:/profile/" + id);
    }

    @RequestMapping(value = "/{id}/details", method = RequestMethod.POST)
    public ModelAndView updateDetails(@PathVariable UUID id,
            @Valid @ModelAttribute("userDetailsForm") UserDetailsForm form,
            BindingResult errors,
            HttpServletRequest request, RedirectAttributes redirectAttributes) {

        if (errors.hasErrors()) {
            // Renderizamos de nuevo la vista con errores
            LOGGER.error("Error while updating details for user {}", errors);
            ModelAndView mav = showProfile(id,DEFAULT_PAGE_UPCOMING,DEFAULT_PAGE_PAST,DEFAULT_PAGE_SIZE );
            mav.addObject("org.springframework.validation.BindingResult.userDetailsForm", errors);
            mav.addObject("userDetailsForm", form);
            return mav;
        }

        // Actualizar los detalles del usuario
        userService.updateUserDetailsWithoutPassword(
                id,
                form.getFirstName(),
                form.getLastName(),
                form.getLanguage());

        // Actualizar el idioma en la sesión
        if (form.getLanguage() != null) {
            Locale newLocale = new Locale(form.getLanguage());
            LocaleContextHolder.setLocale(newLocale);
            request.getSession().setAttribute(SessionLocaleResolver.LOCALE_SESSION_ATTRIBUTE_NAME, newLocale);
        }

        // En caso de éxito, redirigimos al GET del perfil
        return new ModelAndView("redirect:/profile/" + id);
    }
}
