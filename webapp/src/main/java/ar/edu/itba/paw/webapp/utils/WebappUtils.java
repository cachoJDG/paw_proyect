package ar.edu.itba.paw.webapp.utils;

import javax.servlet.http.HttpSession;

import ar.edu.itba.paw.webapp.auth.PawAuthUser;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.ModelAndView;

import java.util.*;
import java.util.function.Function;

public class WebappUtils {

    public static PawAuthUser getLoggedUser() {
        System.out.println("PRINCIPAL" + SecurityContextHolder.getContext().getAuthentication().getPrincipal());
        return (PawAuthUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }


    public static Optional<PawAuthUser> getOptionalLoggedUser() {
        Object o = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if(o instanceof PawAuthUser) {
            return Optional.of((PawAuthUser) o);
        }
        else {
            return Optional.empty();
        }
    }

    public static Function<List<String>, Map<Integer,List<UUID>>> getTeamsMapper() {
        return teams -> {
            Map<Integer, List<UUID>> map = new HashMap<>();
            for (String team : teams) {
                String[] parts = team.split(":");
                UUID userId = UUID.fromString(parts[0]);
                int teamId = Integer.parseInt(parts[1]);
                map.computeIfAbsent(teamId, k -> new ArrayList<>()).add(userId);
            }
            return map;
        };
    }


    public static void customLogin(String username, String password, AuthenticationManager authManager) {
        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(username, password);

        // Authenticate the token (this will verify the credentials using your configured AuthenticationProvider)
        Authentication authentication = authManager.authenticate(authToken);

        // Set the authenticated user into the security context
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}