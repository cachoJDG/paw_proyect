package ar.edu.itba.paw.interfaces.exceptions.conflict;

public class LessThanCurrentParticipantsException extends ConflictException {
    private static final String DEFAULT_MESSAGE = "exception.maxParticipants.LessThanCurrentParticipants";
    public LessThanCurrentParticipantsException() {
        super(DEFAULT_MESSAGE);
    }
}
