package ar.edu.itba.paw.interfaces.exceptions;

public class UserAlreadyInSessionException extends RuntimeException {

    private static final String DEFAULT_MESSAGE = "User is already in the session";

    public UserAlreadyInSessionException() {
        super(DEFAULT_MESSAGE);
    }

    public UserAlreadyInSessionException(String message) {
        super(message);
    }
}