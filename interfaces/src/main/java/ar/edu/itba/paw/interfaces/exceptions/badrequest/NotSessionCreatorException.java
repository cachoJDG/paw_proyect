package ar.edu.itba.paw.interfaces.exceptions.badrequest;

public class NotSessionCreatorException extends BadRequestException {
    public NotSessionCreatorException(String message) {
        super(message);
    }
}
