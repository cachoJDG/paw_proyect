// models/src/main/java/ar/edu/itba/paw/models/session/JoinSessionResult.java
package ar.edu.itba.paw.models.session;

import ar.edu.itba.paw.models.User;

public class JoinSessionResult {

    private final ParticipantStatus status;
    private final User user;

    public JoinSessionResult(ParticipantStatus status, User user) {
        this.status = status;
        this.user = user;
    }

    public static JoinSessionResult joined(User user) {
        return new JoinSessionResult(ParticipantStatus.JOINED, user);
    }

    public static JoinSessionResult requestSent(User user) {
        return new JoinSessionResult(ParticipantStatus.PENDING, user);
    }

    public boolean isJoined() { return status == ParticipantStatus.JOINED; }
    public boolean isRequestSent() { return status == ParticipantStatus.PENDING; }
    public ParticipantStatus getType() { return status; }
    public User getUser() { return user; }

}
