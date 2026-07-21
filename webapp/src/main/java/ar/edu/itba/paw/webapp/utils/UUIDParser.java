package ar.edu.itba.paw.webapp.utils;

import java.util.UUID;
import java.util.regex.Pattern;

public class UUIDParser {

    private static final Pattern UUID_REGEX =
            Pattern.compile("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$");

    public static boolean isValidUUID(String str) {
        if (str == null) {
            return false;
        }
        return UUID_REGEX.matcher(str).matches();
    }


    private UUIDParser() {
        throw new AssertionError();
    }
}
