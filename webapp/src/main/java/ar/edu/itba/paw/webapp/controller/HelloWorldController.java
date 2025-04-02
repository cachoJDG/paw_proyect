package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.interfaces.MailService;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.exception.UserNotfoundException;
import ar.edu.itba.paw.webapp.form.LoginForm;
import ar.edu.itba.paw.webapp.form.UserForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.util.Optional;

@Controller
public class HelloWorldController {

    private final UserService userService;
    private final MailService mailService;
    // private UserDao userDao;
    // Shouldn't be able to do this.
    // Not sure why maybe because it is not a service and should not be used here

    @Autowired
    public HelloWorldController(final UserService userService, final MailService mailService) {
        this.userService = userService;
        this.mailService = mailService;
    }

    // @RequestMapping("/")
    // public ModelAndView index(@RequestParam(value = "userId", required = true)
    // final int id)
    // {
    // final ModelAndView mav = new ModelAndView("index");
    // mav.addObject("user",
    // userService.findUserById(id).orElseThrow(UserNotfoundException::new));
    // return mav;
    // }
    @RequestMapping("/")
    public ModelAndView index(@ModelAttribute("registerForm") final UserForm form) {
        return new ModelAndView("index");
    }

    @RequestMapping("/{id:\\d+}")
    public ModelAndView profile(@PathVariable("id") final long userId) {
        final ModelAndView mav = new ModelAndView("profile");
        mav.addObject("user", userService.findUserById(userId).orElseThrow(UserNotfoundException::new));
        return mav;
    }

    // @RequestMapping(value = "/register", method = RequestMethod.POST)
    // public ModelAndView register(@RequestParam(value = "username", required =
    // true) final String username,
    // @RequestParam(value = "password", required = true) final String password){
    //
    // User user = userService.createUser(username);
    // final ModelAndView mav = new ModelAndView("index");
    // mav.addObject("user",user);
    // return mav;
    // }
    @RequestMapping(value = "/login", method = RequestMethod.GET)
    public ModelAndView loginForm(@Valid @ModelAttribute("loginForm") final LoginForm form) {
        return new ModelAndView("login");
    }

    @RequestMapping(value = "/login", method = RequestMethod.POST)
    public ModelAndView login(@Valid @ModelAttribute("loginForm") final LoginForm form,
            final BindingResult errors, HttpSession session) {
        if (errors.hasErrors()) {
            return loginForm(form);
        }
        final Optional<User> u = userService.findUserByUsername(form.getUsername());
        if (u.isEmpty()) {
            return new ModelAndView("redirect:/register");
        }
        session.setAttribute("user", u.get());
        return new ModelAndView("redirect:/" + u.get().getU_id());
    }

    @RequestMapping(value = "/register", method = RequestMethod.POST)
    public ModelAndView register(@Valid @ModelAttribute("registerForm") final UserForm form,
            final BindingResult errors, HttpSession session) {
        if (errors.hasErrors()) {
            return registerForm(form);
        }
        final Optional<User> u = userService.createUser(form.getUsername());

        // Enviar email de bienvenida
        if (u.isPresent()) {
            mailService.sendWelcomeEmail(form.getUsername(), form.getUsername());
            session.setAttribute("user", u.get());
            return new ModelAndView("redirect:/"+ u.get().getU_id());

        }
            return new ModelAndView("redirect:/register");
    }



    @RequestMapping(value = "/register", method = RequestMethod.GET)
    public ModelAndView registerForm(@Valid @ModelAttribute("registerForm") final UserForm form) {
        return new ModelAndView("register");
    }


    @ExceptionHandler(UserNotfoundException.class)
    @ResponseStatus(code = HttpStatus.NOT_FOUND)
    public ModelAndView my404() {
        return new ModelAndView("404");
    }
}
