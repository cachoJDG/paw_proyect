package ar.edu.itba.paw.webapp.utils;

import javax.servlet.http.HttpSession;
import org.springframework.web.servlet.ModelAndView;

public class SessionUtils {

    public static ModelAndView checkUserLoggedIn(HttpSession session) {
        if (session.getAttribute("user") == null) {
            return new ModelAndView("redirect:/login");
        }
        return null;
    }
}