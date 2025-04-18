package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.form.user.UserDetailsForm;
import ar.edu.itba.paw.webapp.form.user.UserForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;
import java.util.Optional;
import java.util.UUID;

/**
 * Muestra el perfil del usuario y gestiona las dos ediciones:
 * (a) cambio de contraseña, (b) actualización de datos personales.
 */
@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final UserService userService;

    @Autowired
    public ProfileController(final UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{id}")
    public ModelAndView showProfile(@PathVariable UUID id) {

        Optional<User> maybeUser = userService.findUserById(id);
        if (!maybeUser.isPresent()) {
            // Usa tu propia vista o redirección para "usuario no encontrado"
            return new ModelAndView("error/404");
        }

        User user = maybeUser.get();
        ModelAndView mav = new ModelAndView("profile");
        mav.addObject("user", user);

        /* --------- Formulario de datos personales --------- */
        UserDetailsForm detailsForm = new UserDetailsForm();
        detailsForm.setFirstName(user.getFirstName());
        detailsForm.setLastName(user.getLastName());
        detailsForm.setGender(user.getGender());
        detailsForm.setBirthDate(user.getBirthDate());
        mav.addObject("userDetailsForm", detailsForm);

        /* --------- Formulario de contraseña --------- */
        UserForm pwdForm = new UserForm();
        pwdForm.setUsername(user.getFirstName());   // username/mail para validación
        mav.addObject("userForm", pwdForm);

        return mav;
    }

    /*------------------------------------------------------------------
     * POST  /profile/{id}/password   (cambio de contraseña)
     *-----------------------------------------------------------------*/
    @PostMapping("/{id}/password")
    public String changePassword(@PathVariable UUID id,
                                 @Valid @ModelAttribute("userForm") UserForm form,
                                 BindingResult br,
                                 RedirectAttributes ra) {

        if (br.hasErrors()) {
            ra.addFlashAttribute("org.springframework.validation.BindingResult.userForm", br);
            ra.addFlashAttribute("userForm", form);
            return "redirect:/profile/" + id;
        }

        boolean ok = userService.updatePassword(id, form.getPassword());
        ra.addFlashAttribute("successPwd", ok);
        return "redirect:/profile/" + id;
    }

    /*------------------------------------------------------------------
     * POST  /profile/{id}/details   (datos personales)
     *-----------------------------------------------------------------*/
    @PostMapping("/{id}/details")
    public String updateDetails(@PathVariable UUID id,
                                @Valid @ModelAttribute("userDetailsForm") UserDetailsForm form,
                                BindingResult br,
                                RedirectAttributes ra) {

        if (br.hasErrors()) {
            ra.addFlashAttribute("org.springframework.validation.BindingResult.userDetailsForm", br);
            ra.addFlashAttribute("userDetailsForm", form);
            return "redirect:/profile/" + id;
        }

        boolean ok = userService.updateUserDetails(
                id,
                form.getFirstName(),
                form.getLastName(),
                form.getGender(),
                form.getBirthDate());

        ra.addFlashAttribute("successDetails", ok);
        return "redirect:/profile/" + id;
    }
}
