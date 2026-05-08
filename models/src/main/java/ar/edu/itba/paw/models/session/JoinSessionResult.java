// models/src/main/java/ar/edu/itba/paw/models/session/JoinSessionResult.java
package ar.edu.itba.paw.models.session;

import ar.edu.itba.paw.models.User;

public class JoinSessionResult {

    private final ParticipationStatus status;
    private final User user;

    public JoinSessionResult(ParticipationStatus status, User user) {
        this.status = status;
        this.user = user;
    }

    public static JoinSessionResult joined(User user) {
        return new JoinSessionResult(ParticipationStatus.ACCEPTED, user);
    }

    public static JoinSessionResult requestSent(User user) {
        return new JoinSessionResult(ParticipationStatus.PENDING, user);
    }

    public boolean isJoined() { return status == ParticipationStatus.ACCEPTED; }
    public boolean isRequestSent() { return status == ParticipationStatus.PENDING; }
    public ParticipationStatus getType() { return status; }
    public User getUser() { return user; }

}
