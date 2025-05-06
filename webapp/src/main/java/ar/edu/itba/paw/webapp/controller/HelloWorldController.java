package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.interfaces.MailService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.exception.UserNotfoundException;

import ar.edu.itba.paw.webapp.form.user.PasswordForm;
import ar.edu.itba.paw.webapp.form.user.UserDetailsForm;
import ar.edu.itba.paw.webapp.form.user.UserForm;
import ar.edu.itba.paw.webapp.form.user.UserGuestForm;
import ar.edu.itba.paw.webapp.utils.WebappUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.validation.Valid;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Controller
public class HelloWorldController {

    private static final Logger LOGGER = LoggerFactory.getLogger(HelloWorldController.class);

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final SessionService sessionService;

    @Autowired
    public HelloWorldController(final UserService userService, final AuthenticationManager authenticationManager,
            final SessionService sessionService) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.sessionService = sessionService;
    }

    // lo dejo aca para tenerlo que se puede hacer, para agarrar el usuario
    // logueado:
    // String email = (String)
    // SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    // User user =
    // userService.findUserByUsername(email).orElseThrow(UserNotfoundException::new);
    // orElseThrow es que si esta vacio te tira una exception

    @RequestMapping("/")
    public ModelAndView index(@ModelAttribute("registerForm") final UserForm form) {
        return new ModelAndView("redirect:/session/");
    }

    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public ModelAndView profile(@PathVariable UUID id,
            @ModelAttribute("UserDetailsForm") final UserDetailsForm form) {
        final ModelAndView mav = new ModelAndView("profile2");
        mav.addObject("user", userService.findUserById(id).orElseThrow(UserNotfoundException::new));
        mav.addObject("userDetailsForm", form);
        return mav;
    }

    // @RequestMapping(value = "/{id}/details", method = RequestMethod.POST)
    // public ModelAndView details(@PathVariable UUID id,
    // @ModelAttribute("UserDetailsForm") final UserDetailsForm form,
    // final BindingResult errors) {
    // if (errors.hasErrors()) {
    // return profile(id, form);
    // }
    //
    // if (userService.updateUserDetails(id, form.getPassword(),
    // form.getFirstName(),
    // form.getLastName(), form.getGender(), form.getBirthDate())) {
    // return new ModelAndView("redirect:/" + id);
    // } else {
    // throw new UserNotfoundException();
    // }
    // }

    @RequestMapping(value = "/login", method = RequestMethod.GET)
    public ModelAndView loginForm(@RequestParam(value = "error", required = false) String error) {
        ModelAndView mav = new ModelAndView("login");
        mav.addObject("error", error);
        return mav;
    }



    @RequestMapping(value = "/register", method = RequestMethod.POST)
    public ModelAndView register(@Valid @ModelAttribute("registerForm") final UserForm form,
            final BindingResult errors) {
        if (errors.hasErrors()) {
            return registerForm(form);
        }
        if(userService.createUser(form.getUsername(), form.getPassword(), form.getFirstName(), form.getLastName()).isPresent()){
            WebappUtils.customLogin(form.getUsername(), form.getPassword(), authenticationManager);
            return new ModelAndView("redirect:/session/");
        }
        return registerForm(form);

//        String email = form.getUsername();
//        String rawPassword = form.getPassword();
//        String firstName = form.getFirstName();
//        String lastName = form.getLastName();
//
//        Optional<User> existingOpt = userService.findUserByUsername(email);
//        User user;
//        if (existingOpt.isPresent()) {
//            Optional<User> guestOpt = userService.findGuestByMail(email);
//            if (guestOpt.isPresent()) {
//                user = userService.registerGuest(guestOpt.get().getU_id(), rawPassword);
//            } else {
//                return registerForm(form, null);
//            }
//        } else {
//            Optional<User> createdOpt = userService.createUser(email, rawPassword, firstName, lastName);
//            if (createdOpt.isEmpty()) {
//                return registerForm(form, null);
//            }
//            user = createdOpt.get();
//        }




//        sessionService.joinSession(user.getU_id(), sessionId);
//        if (sessionId != null) {
//            try {
//                sessionService.joinSession(user.getU_id(), sessionId);
//                return new ModelAndView("redirect:/session/" + sessionId + "/events/");
//            } catch (Exception e) {
//                LOGGER.error("Error al unir usuario a sesión {}: {}", sessionId, e.getMessage());
//                // aunque falle el join, igual redirigimos a la vista de eventos
//                return new ModelAndView("redirect:/session/" + sessionId + "/events/");
//            }
//        }


    }

    @RequestMapping(value = "/register/guest", method = RequestMethod.POST)
    public ModelAndView registerGuest(@Valid @ModelAttribute("registerForm") final UserGuestForm form,
                                      final BindingResult errors){
        if(errors.hasErrors()){
            return registerGuestForm(form, form.getUserId(), form.getSessionId());
        }

        userService.registerGuest(form.getUserId(), form.getPassword().getPassword(),form.getSessionId());
        WebappUtils.customLogin(form.getEmail(), form.getPassword().getPassword(), authenticationManager);

        return new ModelAndView("redirect:/session/" + form.getSessionId() + "/events/");
    }
    @RequestMapping(value = "/register/guest", method = RequestMethod.GET)
    public ModelAndView registerGuestForm(@ModelAttribute("registerForm") final UserGuestForm form,
                                          @RequestParam UUID userId,
                                          @RequestParam(required = false) Long sessionId){

        ModelAndView mav = new ModelAndView("registerGuest");
        mav.addObject("email",userService.findUserById(userId).orElseThrow(UserNotfoundException::new).getMail());
        mav.addObject("userId", userId);
        mav.addObject("sessionId", sessionId);
        return mav;
    }

    @RequestMapping(value = "/register", method = RequestMethod.GET)
    public ModelAndView registerForm(@ModelAttribute("registerForm") final UserForm form) {
        return new ModelAndView("register");
    }

    @ExceptionHandler(UserNotfoundException.class)
    @ResponseStatus(code = HttpStatus.NOT_FOUND)
    public ModelAndView my404() {
        return new ModelAndView("error/404");
    }

}
