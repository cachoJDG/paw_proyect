package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.exception.UserNotfoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Optional;

@Controller
public class HelloWorldController {

    private final UserService userService;
    //private UserDao userDao;
    // Shouldn't be able to do this.
    // Not sure why maybe because it is not a service and should not be used here

    @Autowired
    public HelloWorldController(final UserService userService) {
        this.userService = userService;
    }

//    @RequestMapping("/")
//    public ModelAndView index(@RequestParam(value = "userId", required = true) final int id)
//    {
//        final ModelAndView mav = new ModelAndView("index");
//        mav.addObject("user", userService.findUserById(id).orElseThrow(UserNotfoundException::new));
//        return mav;
//    }
    @RequestMapping("/")
    public ModelAndView index()
    {
        final ModelAndView mav = new ModelAndView("index");
        return mav;
    }

    @RequestMapping("/{id:\\d+}")
    public ModelAndView profile(@PathVariable("id") final long userId){
        final ModelAndView mav = new ModelAndView("profile");
        mav.addObject("user", userService.findUserById(userId).orElseThrow(UserNotfoundException::new));
        return mav;
    }

//    @RequestMapping(value = "/register", method = RequestMethod.POST)
//    public ModelAndView register(@RequestParam(value = "username", required = true) final String username,
//                                 @RequestParam(value = "password", required = true) final String password){
//
//      User user = userService.createUser(username);
//      final ModelAndView mav = new ModelAndView("index");
//      mav.addObject("user",user);
//      return mav;
//    }

    @RequestMapping(value = "/register", method = RequestMethod.POST)
    public ModelAndView register(@RequestParam(value = "username", required = true) final String username,
                                 @RequestParam(value = "password", required = true) final String password)
    {
        final Optional<User> user = userService.createUser(username);
        return new ModelAndView("redirect:/"+ user.get().getId());
    }

    @RequestMapping(value = "/register", method = RequestMethod.GET)
    public ModelAndView registerForm(){
        final ModelAndView mav = new ModelAndView("register");
        return mav;
    }


    @ExceptionHandler(UserNotfoundException.class)
    @ResponseStatus(code = HttpStatus.NOT_FOUND)
    public ModelAndView my404(){
        return new ModelAndView("404");
    }
}
