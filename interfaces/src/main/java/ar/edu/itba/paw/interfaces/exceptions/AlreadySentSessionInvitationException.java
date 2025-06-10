package ar.edu.itba.paw.interfaces.exceptions;

public class AlreadySentSessionInvitationException extends RuntimeException {
    public AlreadySentSessionInvitationException(String message) {
        super(message);
    }
}
