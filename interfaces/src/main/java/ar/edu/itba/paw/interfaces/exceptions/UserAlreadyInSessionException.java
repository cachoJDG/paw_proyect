package ar.edu.itba.paw.interfaces.exceptions;

public class UserAlreadyInSessionException extends RuntimeException {
    public UserAlreadyInSessionException(String message) {
        super(message);
    }
}