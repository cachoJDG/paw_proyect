package ar.edu.itba.paw.interfaces.exceptions.conflict;

public class AlreadySentSessionInvitationException extends ConflictException {
    public AlreadySentSessionInvitationException(String message) {
        super(message);
    }
}
