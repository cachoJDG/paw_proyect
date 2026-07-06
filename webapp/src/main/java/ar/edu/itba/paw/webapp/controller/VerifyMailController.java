//package ar.edu.itba.paw.webapp.controller;
//
//import ar.edu.itba.paw.interfaces.UserService;
//import ar.edu.itba.paw.models.User;
//import ar.edu.itba.paw.webapp.auth.PawUserDetailsService;
//import ar.edu.itba.paw.webapp.form.user.PasswordForm;
//import ar.edu.itba.paw.webapp.utils.Utils;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.stereotype.Controller;
//import org.springframework.validation.BindingResult;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.web.servlet.ModelAndView;
//
//import javax.validation.Valid;
//import java.util.UUID;
//
//@Controller
//@RequestMapping("/verify")
//public class VerifyMailController {
//    private static final Logger LOGGER = LoggerFactory.getLogger(VerifyMailController.class);
//    private final UserService userService;
//    private final PawUserDetailsService userDetailsService;
//    private final AuthenticationManager authenticationManager;
//
//    @Autowired
//    public VerifyMailController(final UserService userService,
//            final PawUserDetailsService userDetailsService, AuthenticationManager authenticationManager) {
//        this.userService = userService;
//        this.userDetailsService = userDetailsService;
//        this.authenticationManager = authenticationManager;
//    }
//
//    //TODO JUAMBA este falta, hay que pensar un rato como vamos a hacer este flujo, y lo del boton de reenviar el mail
//    @RequestMapping(value = "/email", method = RequestMethod.GET)
//    public ModelAndView verifyEmail(@RequestParam("email") String email) {
//        ModelAndView mav = new ModelAndView("verifyMail");
//        mav.addObject("email", email);
//        return mav;
//    }
//
//
//    @RequestMapping(value = "/email/{requestId}")
//    public ModelAndView verifyEmail(@PathVariable UUID requestId) {
//        User user = userService.verifyUser(requestId);
//        ModelAndView mav = new ModelAndView("verifyMailSuccess");
//
//
//        if (user != null) {
//            Utils.loginAfterVerifyMail(user,userDetailsService,authenticationManager);
//           // Utils.customLogin(user.getMail(), user.getPassword(), authenticationManager);
//            mav.addObject("message", "Your account has been verified. You can now log in.");
//        } else {
//            mav.addObject("message", "Invalid verification link. Please try again or request a new verification email.");
//        }
//        return mav;
//    }
//
//    @RequestMapping(value = "/email/send", method = RequestMethod.POST)
//    public ModelAndView resendEmail(@RequestParam("email") String email) {
//        userService.resendVerificationMail(email);
//        return new ModelAndView("redirect:/verify/email?email=" + email);
//    }
//
//
//    @RequestMapping(value = "/changePassword", method = RequestMethod.POST)
//    public ModelAndView changePassword(@RequestParam("email") String email) {
//        userService.createTokenPasswordChange(email);
//        return new ModelAndView("redirect:/login");
//    }
//
//    @RequestMapping(value = "/changePassword/{requestId}", method = RequestMethod.GET)
//    public ModelAndView changePassword(@PathVariable UUID requestId,
//            @ModelAttribute("passwordForm") PasswordForm passwordForm) {
//        ModelAndView mav = new ModelAndView("resetPassword");
//        mav.addObject("token", requestId.toString());
//        return mav;
//    }
//
//    @RequestMapping(value = "/changePassword/{requestId}/send", method = RequestMethod.POST)
//    public ModelAndView changePasswordSent(@PathVariable UUID requestId,
//            @Valid @ModelAttribute("passwordForm") PasswordForm passwordForm, final BindingResult errors) {
//        if (errors.hasErrors()) {
//            return changePassword(requestId, passwordForm);
//        }
//
////        if (userService.changePasswordWithRequestToken(passwordForm.getPassword(), passwordForm.getRepeatPassword(),
////                requestId)) {
//            return new ModelAndView("redirect:/login?success=password_changed");
////        } else {
////            return new ModelAndView("redirect:/login?error=invalid_token");
////        }
//    }
//}
