package ar.edu.itba.paw.interfaces.exceptions;

public class RequestAlreadyHandledException extends RuntimeException {
    public RequestAlreadyHandledException(String message) {
        super(message);
    }
}
