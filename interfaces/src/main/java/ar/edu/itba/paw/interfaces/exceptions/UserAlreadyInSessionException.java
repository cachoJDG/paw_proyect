package ar.edu.itba.paw.interfaces.exceptions;

public class UserAlreadyInSessionException extends RuntimeException {

    private static final String DEFAULT_MESSAGE = "Session not found";

    public UserAlreadyInSessionException() {
        super(DEFAULT_MESSAGE);
    }

    public UserAlreadyInSessionException(String message) {
        super(message);
    }
}