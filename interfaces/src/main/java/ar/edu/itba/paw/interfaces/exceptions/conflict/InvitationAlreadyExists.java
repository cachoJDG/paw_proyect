package ar.edu.itba.paw.interfaces.exceptions.conflict;

public class InvitationAlreadyExists extends ConflictException {
    private static final String DEFAULT_MESSAGE = "exception.invitation.AlreadyExists";

    public InvitationAlreadyExists() {
        super(DEFAULT_MESSAGE);
    }

    public InvitationAlreadyExists(String message) {
        super(message);
    }
}
