package ar.edu.itba.paw.interfaces.exceptions;

public class SessionNotFoundException extends RuntimeException {
    private static final String DEFAULT_MESSAGE = "Session not found";

    public SessionNotFoundException() {
        super(DEFAULT_MESSAGE);
    }

    public SessionNotFoundException(String message) {
        super(message);
    }
}
