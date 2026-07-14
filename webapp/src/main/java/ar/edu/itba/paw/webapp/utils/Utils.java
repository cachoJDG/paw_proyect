package ar.edu.itba.paw.webapp.utils;

import ar.edu.itba.paw.webapp.auth.PawAuthUser;
import org.springframework.security.core.context.SecurityContextHolder;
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


}