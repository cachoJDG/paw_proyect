package ar.edu.itba.paw.interfaces.exceptions.conflict;

import java.util.UUID;

public class InvitationToSelfException extends ConflictException {
    private static final String DEFAULT_MESSAGE = "Cannot send an invitation to yourself";

    private final UUID userId;

    public InvitationToSelfException(UUID userId) {
        super(DEFAULT_MESSAGE);
        this.userId = userId;
    }

    public UUID getUserId() {
        return userId;
    }
}