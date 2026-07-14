package ar.edu.itba.paw.webapp.utils;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.auth.PawAuthUser;
import ar.edu.itba.paw.webapp.auth.PawUserDetailsService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.*;


public final class Utils {
    public static final int IMAGE_MAX_SIZE = 1024 * 1024 * 5;
    public static final int IMAGE_MAX_AGE = 2592000; // 30 days
    public static final String IMAGE_FILENAME_PREFIX = "SportTrack_";
    public final static int NO_TEAM_WINNER = 0;

    public static PawAuthUser getLoggedUser() {

        return (PawAuthUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    private Utils() {
        throw new AssertionError();
    }



    public static Optional<PawAuthUser> getOptionalLoggedUser() {
        var context = SecurityContextHolder.getContext();
        if (context == null) return Optional.empty();

        var authentication = context.getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) return Optional.empty();

        Object principal = authentication.getPrincipal();
        if (principal instanceof PawAuthUser) {
            return Optional.of((PawAuthUser) principal);
        } else {
            return Optional.empty();
        }
    }

    /// pienso usar
    public static void loginAfterVerifyMail(User user, PawUserDetailsService userDetailsService, AuthenticationManager authManager){
        // 1) Grab the current request & session
        ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
        HttpServletRequest request = attrs.getRequest();
        HttpSession session = request.getSession(true);

        // 2) Load full UserDetails (with authorities, enabled flag, etc)
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getMail());

        // 3) Create an authenticated token (3-arg constructor => authenticated=true)
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

        // 4) Attach web details (IP, sessionId) — purely for auditing/logging
        auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

        // 5) Store in SecurityContext
        SecurityContextHolder.getContext().setAuthentication(auth);

        // 6) Persist SecurityContext into HTTP session (so it survives the redirect)
        session.setAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                SecurityContextHolder.getContext()
        );
    }


//    public static void loginAfterVerifyMail(User u, PawUserDetailsService userDetailsService, AuthenticationManager authManager){
//        UserDetails pawAuthUser = userDetailsService.loadUserByUsername(u.getMail());
//        UsernamePasswordAuthenticationToken authToken =
//                new UsernamePasswordAuthenticationToken(pawAuthUser, , pawAuthUser.getAuthorities());
//
//        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(((ServletRequestAttributes) RequestContextHolder
//                .currentRequestAttributes())
//                .getRequest()));
//
//        Authentication authentication = authManager.authenticate(authToken);
//
//        SecurityContextHolder.getContext().setAuthentication(authentication);
//    }



    public static void customLogin(String username, String password, AuthenticationManager authManager) {
        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(username, password);



        // Authenticate the token (this will verify the credentials using your configured AuthenticationProvider)
        Authentication authentication = authManager.authenticate(authToken);

        // Set the authenticated user into the security context
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}