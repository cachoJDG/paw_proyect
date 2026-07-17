package ar.edu.itba.paw.interfaces.exceptions.badrequest;

public class NotInSessionException extends BadRequestException {
    public NotInSessionException(String message) {
        super(message);
    }
}
