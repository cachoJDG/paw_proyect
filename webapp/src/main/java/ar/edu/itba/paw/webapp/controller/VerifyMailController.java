package ar.edu.itba.paw.webapp.controller;


import ar.edu.itba.paw.interfaces.MailService;
import ar.edu.itba.paw.interfaces.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.util.UUID;

@Controller
@RequestMapping("/verify")
public class VerifyMailController {
    private static final Logger LOGGER = LoggerFactory.getLogger(VerifyMailController.class);
    private final UserService userService;
    private final MailService mailService;
    private final AuthenticationManager authenticationManager;

    @Autowired
    public VerifyMailController(final UserService userService, MailService mailService, final AuthenticationManager authenticationManager) {
        this.userService = userService;
        this.mailService = mailService;
        this.authenticationManager = authenticationManager;
    }

    @RequestMapping(value = "/email", method = RequestMethod.GET)
    public ModelAndView verifyEmail(@RequestParam("email") String email) {
        ModelAndView mav = new ModelAndView("verifyMail");
        mav.addObject("email", email);
        return mav;
    }


    /// TODO esto deberia ser un POST pero no se como acceder con una URL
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

    @RequestMapping(value = "/changePassword", method = RequestMethod.POST)
    public ModelAndView changePassword(@RequestParam("email") String email) {
        ModelAndView mav = new ModelAndView("verifyMail");
        mav.addObject("email", email);
        return mav;
    }


}
