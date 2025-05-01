package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.MailService;
import ar.edu.itba.paw.interfaces.UserService;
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

import javax.validation.Valid;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final UserService userService;
    private final MailService mailService;
    private static final Logger LOGGER = LoggerFactory.getLogger(ProfileController.class);

    @Autowired
    public ProfileController(final UserService userService, final MailService mailService) {
        this.userService = userService;
        this.mailService = mailService;
    }

    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public ModelAndView showProfile(@PathVariable UUID id) {
        Optional<User> maybeUser = userService.findUserById(id);
        if (!maybeUser.isPresent()) {
            return new ModelAndView("error/404");
        }

        User user = maybeUser.get();
        ModelAndView mav = new ModelAndView("profile");
        mav.addObject("user", user);

        // Formulario de datos personales
        UserDetailsForm detailsForm = new UserDetailsForm();
        detailsForm.setFirstName(user.getFirstName());
        detailsForm.setLastName(user.getLastName());
        detailsForm.setGender(user.getGender());
        detailsForm.setLanguage(user.getU_language());
        mav.addObject("userDetailsForm", detailsForm);

        // Formulario de contraseña
        UserForm pwdForm = new UserForm();
        pwdForm.setUsername(user.getMail());
        mav.addObject("userForm", pwdForm);

        return mav;
    }

    @RequestMapping(value = "/{id}/password", method = RequestMethod.POST)
    public ModelAndView changePassword(@PathVariable UUID id,
                                       @Valid @ModelAttribute("userForm") UserForm form,
                                       BindingResult errors) {
        if (errors.hasErrors()) {
            // Renderizamos de nuevo la vista con errores
            ModelAndView mav = showProfile(id);
            mav.addObject("org.springframework.validation.BindingResult.userForm", errors);
            mav.addObject("userForm", form);
            return mav;
        }
        LOGGER.error("Changing password for user {}", id);

        userService.updatePassword(id, form.getPassword());

        //Locale locale = LocaleContextHolder.getLocale();

        // Obtengo el u_language del usuario y lo formateo a Locale
        String userLanguage = userService.getLanguage(id);

        if (userLanguage == null) {
            userLanguage = "en";
        }

        Locale locale = Locale.forLanguageTag(userLanguage);

        User user = userService.findUserById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));

        mailService.sendPasswordChangeEmail(user.getMail(), locale);

        // En caso de éxito, redirigimos al GET del perfil
        return new ModelAndView("redirect:/profile/" + id);
    }

    @RequestMapping(value = "/{id}/details", method = RequestMethod.POST)
    public ModelAndView updateDetails(@PathVariable UUID id,
                                      @Valid @ModelAttribute("userDetailsForm") UserDetailsForm form,
                                      BindingResult errors) {


        if (errors.hasErrors()) {
            // Renderizamos de nuevo la vista con errores

            LOGGER.error("Error while updating details for user {}", errors);
            ModelAndView mav = showProfile(id);
            mav.addObject("org.springframework.validation.BindingResult.userDetailsForm", errors);
            mav.addObject("userDetailsForm", form);
            return mav;
        }
        userService.updateUserDetailsWithoutPassword(
                id,
                form.getFirstName(),
                form.getLastName(),
                form.getGender(),
                form.getLanguage()
        );
        // En caso de éxito, redirigimos al GET del perfil
        return new ModelAndView("redirect:/profile/" + id);
    }
}
