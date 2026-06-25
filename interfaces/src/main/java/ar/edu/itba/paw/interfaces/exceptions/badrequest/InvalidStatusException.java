package ar.edu.itba.paw.interfaces.exceptions.badrequest;

public class InvalidStatusException extends BadRequestException {
    public InvalidStatusException(String message) {
        super(message);
    }
}
