package ar.edu.itba.paw.interfaces.exceptions;

public class SessionFullException extends RuntimeException {
    public SessionFullException(String message) {
        super(message);
    }
}