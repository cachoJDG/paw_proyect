package ar.edu.itba.paw.webapp.controller;


import ar.edu.itba.paw.interfaces.MailService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.form.user.PasswordForm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Optional;
import java.util.UUID;

@Controller
@RequestMapping("/verify")
public class VerifyMailController {
    private static final Logger LOGGER = LoggerFactory.getLogger(VerifyMailController.class);
    private final UserService userService;
    private final AuthenticationManager authenticationManager;

    @Autowired
    public VerifyMailController(final UserService userService, final AuthenticationManager authenticationManager) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
    }

    @RequestMapping(value = "/email", method = RequestMethod.GET)
    public ModelAndView verifyEmail(@RequestParam("email") String email) {
        ModelAndView mav = new ModelAndView("verifyMail");
        mav.addObject("email", email);
        return mav;
    }


    /// TODO PREGUNTAR  esto deberia ser un POST pero no se como acceder con una URL
    @RequestMapping(value = "/email/{requestId}")
    public ModelAndView verifyEmail(@PathVariable UUID requestId){
        ModelAndView mav = new ModelAndView("verifyMailSuccess");
        userService.verifyUser(requestId);
        return mav;
    }

    @RequestMapping(value = "/email/send", method = RequestMethod.POST)
    public ModelAndView resendEmail(@RequestParam("email") String email) {


        /// TODO: enviar el mail de vuelta

        //mailService.sendVerificationEmail(email);
        return new ModelAndView("redirect:/verify/email?email=" + email);
    }

    @RequestMapping(value = "/changePassword", method = RequestMethod.POST) //MANDA EL MAIL CON EL TOKEN
    public ModelAndView changePassword(@RequestParam("email") String email) {
        Optional<User> user = userService.findUserByEmail(email);
        //CREO LA ENTRADA EN LA BASE DE DATOS
        //TODO MANDAR MAIL NICO
        user.ifPresent(value -> userService.createTokenPasswordChange(value.getU_id()));
        return new ModelAndView("redirect:/login");
    }

    @RequestMapping(value = "/changePassword/{requestId}", method = RequestMethod.GET)
    public ModelAndView changePassword(@PathVariable UUID requestId, @ModelAttribute ("passwordForm") PasswordForm passwordForm) {
        ModelAndView mav = new ModelAndView("resetPassword");
        mav.addObject("token", requestId.toString());
        return mav;
    }

    @RequestMapping(value = "/changePassword/{requestId}/send", method = RequestMethod.POST)
    public ModelAndView changePasswordSent(@PathVariable UUID requestId, @ModelAttribute ("passwordForm") PasswordForm passwordForm,final BindingResult errors) {
        if(errors.hasErrors()){
            return changePassword(requestId, passwordForm);
        }
        ModelAndView mav = new ModelAndView("redirect:/login");
        if (!userService.isTokenValid(requestId)) {
            userService.deleteTokenPasswordChange(requestId);
            return new ModelAndView("redirect:/login?error=invalid_token");
        }
        Optional<User> user = userService.findUserByRequestId(requestId);
        if(user.isEmpty()){
            return mav;
        }
        if (passwordForm.getPassword().equals(passwordForm.getRepeatPassword())) {
            userService.updatePassword(user.get().getU_id(), passwordForm.getPassword());
            userService.deleteTokenPasswordChange(requestId);
            return new ModelAndView("redirect:/login?success=password_changed");
        }
        return mav;
    }


}
