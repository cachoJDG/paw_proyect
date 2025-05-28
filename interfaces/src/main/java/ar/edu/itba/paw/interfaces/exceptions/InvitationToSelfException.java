package ar.edu.itba.paw.interfaces.exceptions;

import java.util.UUID;

public class InvitationToSelfException extends RuntimeException {

    private final UUID userId;

    public InvitationToSelfException(UUID userId) {
        super();
        this.userId = userId;
    }

    public UUID getUserId() {
        return userId;
    }
}