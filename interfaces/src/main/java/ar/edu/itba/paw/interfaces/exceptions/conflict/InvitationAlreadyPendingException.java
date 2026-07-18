package ar.edu.itba.paw.interfaces.exceptions.conflict;

public class InvitationAlreadyPendingException extends ConflictException {
    public InvitationAlreadyPendingException(String message) {
        super(message);
    }
}
