//// src/main/java/ar/edu/itba/paw/webapp/config/CommonDataInterceptor.java
//package ar.edu.itba.paw.webapp.config;
//
//import ar.edu.itba.paw.interfaces.UserService;
//import ar.edu.itba.paw.models.User;
//import ar.edu.itba.paw.webapp.auth.PawAuthUser;
//import ar.edu.itba.paw.webapp.utils.WebappUtils;
//import org.springframework.context.i18n.LocaleContextHolder;
//import org.springframework.web.servlet.HandlerInterceptor;
//import org.springframework.web.servlet.ModelAndView;
//
//import javax.servlet.http.HttpServletRequest;
//import javax.servlet.http.HttpServletResponse;
//import java.util.Optional;
//
//public class CommonDataInterceptor implements HandlerInterceptor {
//
//    private final UserService userService;
//
//    public CommonDataInterceptor(UserService userService) {
//        this.userService = userService;
//    }
//
//    @Override
//    public void postHandle(HttpServletRequest request,
//                           HttpServletResponse response,
//                           Object handler,
//                           ModelAndView mav) throws Exception {
//        if (mav == null || mav.getViewName() == null) return;
//
//        // no inyectar nada en redirects
//        if (mav.getViewName().startsWith("redirect:")) return;
//
//        Optional<PawAuthUser> auth = WebappUtils.getOptionalLoggedUser();
//        User u = auth
//                .flatMap(a -> userService.findUserById(a.getU_id()))
//                .orElse(null);
//
//        mav.addObject("loggedUser", u);
//        mav.addObject("isLoggedIn", auth.isPresent());
//        mav.addObject("currentLocale", LocaleContextHolder.getLocale().toLanguageTag());
//    }
//}
