package ar.edu.itba.paw.interfaces.exceptions.conflict;

public class OwnerCannotLeaveException extends ConflictException {
    private static final String DEFAULT_MESSAGE = "exception.owner.cannot.leave";

    public OwnerCannotLeaveException() {
        super(DEFAULT_MESSAGE);
    }
}
