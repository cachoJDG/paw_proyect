package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.interfaces.UserService;
import ar.itba.edu.paw.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class HelloWorldController {

    private final UserService us;
    //private UserDao userDao; //Shouldn't be able to do this.

    @Autowired
    private HelloWorldController(final UserService us) { //Injection de dependencias por constructor
        this.us = us;
    }

    @RequestMapping("/")
    public ModelAndView helloWorld() {
        final ModelAndView mav = new ModelAndView("index");
        mav.addObject("user", us.createUser("paw@itba.edu.ar", "mysecret"));

        return mav;
    }

    @RequestMapping("/{id:\\d+}")
    public ModelAndView profile(@PathVariable("id") final long userId) { //va a convertir solo al tipo de dato
        final ModelAndView mav = new ModelAndView("/profile");

        mav.addObject("userId", userId);

        return mav;
    }


    @RequestMapping(value = "/register", method = RequestMethod.POST)
    public ModelAndView register(@RequestParam(value = "email",required = true) final String email,
                                 @RequestParam(value = "password", required = true) final String password) {
        final User newUser = us.createUser(email, password);

        final ModelAndView mav = new ModelAndView("/index");
        mav.addObject("user", newUser);
        return mav;
    }

    @RequestMapping(value = "/register", method = RequestMethod.GET)
    public ModelAndView registerForm() {
        return new ModelAndView("/register");
    }


}