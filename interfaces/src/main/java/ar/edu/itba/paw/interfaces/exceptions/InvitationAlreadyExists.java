package ar.edu.itba.paw.interfaces.exceptions;

public class InvitationAlreadyExists extends RuntimeException {
    private static final String DEFAULT_MESSAGE = "An invitation for this user already exists or has pending join request";

    public InvitationAlreadyExists() {
        super(DEFAULT_MESSAGE);
    }

    public InvitationAlreadyExists(String message) {
        super(message);
    }
}
