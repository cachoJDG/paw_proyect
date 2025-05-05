package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.interfaces.MailService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.exception.UserNotfoundException;

import ar.edu.itba.paw.webapp.form.user.UserDetailsForm;
import ar.edu.itba.paw.webapp.form.user.UserForm;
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
        final ModelAndView mav = new ModelAndView("profile");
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
            final BindingResult errors, @RequestParam(required = false) Long sessionId) {
        if (errors.hasErrors()) {
            return registerForm(form, sessionId);
        }
        final Optional<User> u = userService.createUser(form.getUsername(), form.getPassword());

        if (u.isPresent()) {
            LOGGER.info("Registered new user with mail {}", u.get().getMail());

            WebappUtils.customLogin(form.getUsername(), form.getPassword(), authenticationManager);

            // If there's a sessionId, join the user to the session
            if (sessionId != null) {
                try {
                    LOGGER.info("User {} joining session {}", u.get().getMail(), sessionId);
                    sessionService.joinSession(u.get().getU_id(), sessionId);
                    return new ModelAndView("redirect:/session/" + sessionId + "/events/");
                } catch (Exception e) {
                    LOGGER.error("Error joining session: {}", e.getMessage());
                    // If joining fails, still redirect to the session page
                    return new ModelAndView("redirect:/session/" + sessionId + "/events/");
                }
            }

            return new ModelAndView("redirect:/session/");
        }
        return new ModelAndView("redirect:/register");
    }

    @RequestMapping(value = "/register", method = RequestMethod.GET)
    public ModelAndView registerForm(@ModelAttribute("registerForm") final UserForm form,
            @RequestParam(required = false) Long sessionId) {
        ModelAndView mav = new ModelAndView("register");
        mav.addObject("sessionId", sessionId);
        return mav;
    }

    @ExceptionHandler(UserNotfoundException.class)
    @ResponseStatus(code = HttpStatus.NOT_FOUND)
    public ModelAndView my404() {
        return new ModelAndView("error/404");
    }

}
