package ar.edu.itba.paw.webapp.utils;

import javax.servlet.http.HttpSession;
import org.springframework.web.servlet.ModelAndView;

import java.util.*;
import java.util.function.Function;

public class WebappUtils {

    public static ModelAndView checkUserLoggedIn(HttpSession session) {
        if (session.getAttribute("user") == null) {
            return new ModelAndView("redirect:/login");
        }
        return null;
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
}