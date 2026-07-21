package ar.edu.itba.paw.interfaces.exceptions.conflict;

public class EventNotFinishedException extends ConflictException {

    private static final String DEFAULT_MESSAGE = "exception.event.not.finished";

    public EventNotFinishedException(String message) {
        super(message);
    }

    public EventNotFinishedException() {
        super(DEFAULT_MESSAGE);
    }
}
