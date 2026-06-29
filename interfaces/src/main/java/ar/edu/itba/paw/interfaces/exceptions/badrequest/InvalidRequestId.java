package ar.edu.itba.paw.interfaces.exceptions.badrequest;

public class InvalidRequestId extends BadRequestException {
    public InvalidRequestId(String message) {
        super(message);
    }
}
