package ar.edu.itba.paw.webapp.auth;

public enum JwtTokenType {
    ACCESS,
    REFRESH;

    public boolean isRefreshToken() {
        return this == REFRESH;
    }

    public static JwtTokenType fromCode(String name) {
        try {
            return valueOf(name);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}