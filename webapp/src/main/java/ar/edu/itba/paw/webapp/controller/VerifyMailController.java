package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.auth.PawUserDetailsService;
import ar.edu.itba.paw.webapp.form.user.PasswordForm;
import ar.edu.itba.paw.webapp.utils.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.validation.Valid;
import java.util.UUID;

@Controller
@RequestMapping("/verify")
public class VerifyMailController {
    private static final Logger LOGGER = LoggerFactory.getLogger(VerifyMailController.class);
    private final UserService userService;
    private final PawUserDetailsService userDetailsService;

    @Autowired
    public VerifyMailController(final UserService userService,
            final PawUserDetailsService userDetailsService) {
        this.userService = userService;
        this.userDetailsService = userDetailsService;
    }

    @RequestMapping(value = "/email", method = RequestMethod.GET)
    public ModelAndView verifyEmail(@RequestParam("email") String email) {
        ModelAndView mav = new ModelAndView("verifyMail");
        mav.addObject("email", email);
        return mav;
    }

    @RequestMapping(value = "/email/{requestId}")
    public ModelAndView verifyEmail(@PathVariable UUID requestId) {
        User user = userService.verifyUser(requestId);
        if (user != null) {
            try {
                var userDetails = userDetailsService.loadUserByUsername(user.getMail());
                Authentication authentication = new UsernamePasswordAuthenticationToken(
                        userDetails, user.getPassword(), userDetails.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(authentication);
                return new ModelAndView("verifyMailSuccess");
            } catch (Exception e) {
                LOGGER.error("Error authenticating user after verification", e);
                // TODO: estoy tapando el error 500 con esta vista
                // El primer usuario que se registra, no se le verifica a menos de q se reenvie el mail de verificacion
                return new ModelAndView("verifyMailSuccess");
            }
        }
        return new ModelAndView("verifyMailSuccess");
    }

    @RequestMapping(value = "/email/send", method = RequestMethod.POST)
    public ModelAndView resendEmail(@RequestParam("email") String email) {
        userService.resendVerificationMail(email);
        return new ModelAndView("redirect:/verify/email?email=" + email);
    }

    @RequestMapping(value = "/changePassword", method = RequestMethod.POST)
    public ModelAndView changePassword(@RequestParam("email") String email) {
        userService.createTokenPasswordChange(email);
        return new ModelAndView("redirect:/login");
    }

    @RequestMapping(value = "/changePassword/{requestId}", method = RequestMethod.GET)
    public ModelAndView changePassword(@PathVariable UUID requestId,
            @ModelAttribute("passwordForm") PasswordForm passwordForm) {
        ModelAndView mav = new ModelAndView("resetPassword");
        mav.addObject("token", requestId.toString());
        return mav;
    }

    @RequestMapping(value = "/changePassword/{requestId}/send", method = RequestMethod.POST)
    public ModelAndView changePasswordSent(@PathVariable UUID requestId,
            @Valid @ModelAttribute("passwordForm") PasswordForm passwordForm, final BindingResult errors) {
        if (errors.hasErrors()) {
            return changePassword(requestId, passwordForm);
        }

        if (userService.isTokenAndPasswordValid(passwordForm.getPassword(), passwordForm.getRepeatPassword(),
                requestId)) {
            return new ModelAndView("redirect:/login?success=password_changed");
        } else {
            return new ModelAndView("redirect:/login?error=invalid_token");
        }
    }
}
