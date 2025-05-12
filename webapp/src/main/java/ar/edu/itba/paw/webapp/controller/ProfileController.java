package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.EventsService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.webapp.form.user.PasswordForm;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.form.user.UserDetailsForm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.UUID;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_PAGE_SIZE     = 7;

    private static final String DEFAULT_PAGE_SIZE_PARAM = "7";
    private static final String DEFAULT_PAGE_PARAM = "1";



    private final UserService userService;
    private final EventsService eventsService;
    private static final Logger LOGGER = LoggerFactory.getLogger(ProfileController.class);

    @Autowired
    public ProfileController(final UserService userService, EventsService eventsService) {
        this.userService = userService;
        this.eventsService = eventsService;
    }

    /// TODO, creo que el form deberia estar como @ModelAttribute en los parametros de la funcion,
    /// y no que lo instancies ahi abajo
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public ModelAndView showProfile(
            @PathVariable UUID id,
            @RequestParam(value="pageUpcoming", defaultValue=DEFAULT_PAGE_PARAM) int pageUpcoming,
            @RequestParam(value="pagePast",     defaultValue=DEFAULT_PAGE_PARAM) int pagePast,
            @RequestParam(value="pagePast",     defaultValue=DEFAULT_PAGE_PARAM) int pageUploaded,
            @RequestParam(value="pageSize",     defaultValue=DEFAULT_PAGE_SIZE_PARAM) int pageSize) {
        User user = userService.findUserById(id);


        pageSize = Math.min(pageSize, DEFAULT_PAGE_SIZE);

        ModelAndView mav = new ModelAndView("profile");
        mav.addObject("user", user);

        // Formulario de datos personales
        UserDetailsForm detailsForm = new UserDetailsForm();
        detailsForm.setFirstName(user.getFirstName());
        detailsForm.setLastName(user.getLastName());
        detailsForm.setLanguage(user.getuLanguage());
        mav.addObject("userDetailsForm", detailsForm);

        // Formulario de contraseña
        PasswordForm pwdForm = new PasswordForm();
        mav.addObject("passForm", pwdForm);

        /// TODO esto que sea optional puede estar bien en este caso
        mav.addObject("FootballEvents",userService.getFootballStatsByUserId(id).orElse(null));
        mav.addObject("TennisEvents",userService.getTennisStatsByUserId(id).orElse(null));
        mav.addObject("TotalSessions",userService.getNumberOfSessionsJoined(id));
        mav.addObject("TotalEvents",userService.getNumberOfEventsJoined(id));

        mav.addObject("upcomingEvents",
                eventsService.getUpcomingEventsByUserId(id, pageUpcoming, pageSize));
        mav.addObject("pastEvents",
                eventsService.getPastEventsByUserId(id, pagePast, pageSize));
        mav.addObject("uploadedEvents",
                eventsService.getUploadedEventsByUserId(id, pagePast, pageSize));

        mav.addObject("currentPageUpcoming", pageUpcoming);
        mav.addObject("currentPagePast",     pagePast);
        mav.addObject("currentPageUploaded", pageUploaded);
        mav.addObject("pageSize",            pageSize);

        return mav;
    }


    @RequestMapping(value = "/{id}/password", method = RequestMethod.POST)
    public ModelAndView changePassword(@PathVariable UUID id,
            @Valid @ModelAttribute("passForm") PasswordForm form,
            BindingResult errors, RedirectAttributes redirectAttributes) {

        if (errors.hasErrors()) {

            ModelAndView mav = showProfile(id,DEFAULT_PAGE, DEFAULT_PAGE,DEFAULT_PAGE, DEFAULT_PAGE_SIZE);
            mav.addObject("org.springframework.validation.BindingResult.userForm", errors);
            mav.addObject("passForm", form);
            mav.addObject("openPasswordModal", true);
            return mav;
        }


        userService.updatePassword(id, form.getPassword());

        return new ModelAndView("redirect:/profile/" + id);
    }

    @RequestMapping(value = "/{id}/details", method = RequestMethod.POST)
    public ModelAndView updateDetails(@PathVariable UUID id,
            @Valid @ModelAttribute("userDetailsForm") UserDetailsForm form,
            BindingResult errors,
            HttpServletRequest request) {

        if (errors.hasErrors()) {


            ModelAndView mav = showProfile(id,DEFAULT_PAGE,DEFAULT_PAGE,DEFAULT_PAGE,DEFAULT_PAGE_SIZE );
            mav.addObject("org.springframework.validation.BindingResult.userDetailsForm", errors);
            mav.addObject("userDetailsForm", form);
            return mav;
        }

        /// TODO, hay alguna razon por la que sean 2 llamados distintos al service?
        /// si el primero ya recibe el language, no se puede hacer todo en uno?

        userService.updateUserDetailsWithoutPassword(
                id,
                form.getFirstName(),
                form.getLastName(),
                form.getLanguage());


        if (form.getLanguage() != null) {
            userService.changeUserLocale(form.getLanguage(), request);
        }


        return new ModelAndView("redirect:/profile/" + id);
    }
}
