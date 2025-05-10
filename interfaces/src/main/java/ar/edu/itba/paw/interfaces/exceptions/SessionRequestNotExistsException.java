package ar.edu.itba.paw.interfaces.exceptions;

public class SessionRequestNotExistsException extends RuntimeException {
    public SessionRequestNotExistsException(String message) {
        super(message);
    }
}
