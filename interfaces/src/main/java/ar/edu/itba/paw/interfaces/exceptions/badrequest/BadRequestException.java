package ar.edu.itba.paw.interfaces.exceptions.badrequest;

public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
