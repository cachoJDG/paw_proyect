package ar.edu.itba.paw.interfaces.exceptions.badrequest;

public class InvalidEmailException extends BadRequestException {
    public InvalidEmailException(String message) {
        super(message);
    }
}
