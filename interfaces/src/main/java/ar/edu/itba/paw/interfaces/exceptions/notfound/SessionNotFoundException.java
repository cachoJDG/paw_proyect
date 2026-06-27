package ar.edu.itba.paw.interfaces.exceptions.notfound;

public class SessionNotFoundException extends NotFoundException {
    private static final String DEFAULT_MESSAGE = "Session not found";

    public SessionNotFoundException() {
        super(DEFAULT_MESSAGE);
    }

    public SessionNotFoundException(String message) {
        super(message);
    }
}
