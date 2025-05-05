package ar.edu.itba.paw.webapp.utils;

import javax.servlet.http.HttpSession;

import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.webapp.auth.PawAuthUser;
import ar.edu.itba.paw.webapp.form.stats.FStatsFormList;
import ar.edu.itba.paw.webapp.form.stats.StatFormList;
import ar.edu.itba.paw.webapp.form.stats.TStatsFormList;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.ModelAndView;

import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;

public final class WebappUtils {

    public static PawAuthUser getLoggedUser() {

        return (PawAuthUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    private WebappUtils() {}

    /// TODO, no entendi del todo el supplier. MI IDEA ES QUE CADA VEZ QUE HAGO GET ME HAGA UN
    /// OBJETO NUEVO, pero no se si esta bien hecho
    private static final EnumMap<Sports, Supplier<StatFormList>> formStatsHelperMap = new EnumMap<>(Sports.class){
        {
            put(Sports.FOOTBALL,FStatsFormList::new );
            put(Sports.TENNIS, TStatsFormList::new);
        }
    };

    public static EnumMap<Sports,Supplier<StatFormList>> getHelperMap(){
        return formStatsHelperMap;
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