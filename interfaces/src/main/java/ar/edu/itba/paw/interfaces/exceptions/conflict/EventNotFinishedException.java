package ar.edu.itba.paw.interfaces.exceptions.conflict;

public class EventNotFinishedException extends ConflictException {
    public EventNotFinishedException(String message) {
        super(message);
    }
}
