package ar.edu.itba.paw.interfaces.exceptions.notfound;

public class EventNotFoundException extends NotFoundException {
    private static final String DEFAULT_MESSAGE = "exception.event.not.found";

    public EventNotFoundException() {
        super(DEFAULT_MESSAGE);
    }

    public EventNotFoundException(String message) {
        super(message);
    }
}
