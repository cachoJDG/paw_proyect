package ar.edu.itba.paw.interfaces.exceptions;

public class InvalidRequestId extends RuntimeException {
    public InvalidRequestId(String message) {
        super(message);
    }
}
