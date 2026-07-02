package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Locale;

@Component
public class CustomLoginSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {


    private final UserService userService;


   // private final SessionLocaleResolver localeResolver;

    @Autowired
    public CustomLoginSuccessHandler(final UserService userService /*final SessionLocaleResolver localeResolver*/) {
        this.userService = userService;
      //  this.localeResolver = localeResolver;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        String username = authentication.getName();

        User user = userService.findByUsernameOptional(username)
                .orElseThrow(() -> new ServletException("User not found"));

        if (user.getuLanguage() != null) {
            Locale userLocale = Locale.forLanguageTag(user.getuLanguage());
            // Set in session
          //  localeResolver.setLocale(request, response, userLocale);
        }

        super.onAuthenticationSuccess(request, response, authentication);
    }
}