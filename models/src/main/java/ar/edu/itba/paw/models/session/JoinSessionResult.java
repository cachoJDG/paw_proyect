// models/src/main/java/ar/edu/itba/paw/models/session/JoinSessionResult.java
package ar.edu.itba.paw.models.session;

import ar.edu.itba.paw.models.User;

public class JoinSessionResult {

    public enum Type { JOINED, REQUEST_SENT }

    private final Type type;
    private final User user;

    public JoinSessionResult(Type type, User user) {
        this.type = type;
        this.user = user;
    }

    public static JoinSessionResult joined(User user) {
        return new JoinSessionResult(Type.JOINED, user);
    }

    public static JoinSessionResult requestSent(User user) {
        return new JoinSessionResult(Type.REQUEST_SENT, user);
    }

    public boolean isJoined() { return type == Type.JOINED; }
    public boolean isRequestSent() { return type == Type.REQUEST_SENT; }
    public Type getType() { return type; }
    public User getUser() { return user; }

}
