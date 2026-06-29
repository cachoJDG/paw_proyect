package ar.edu.itba.paw.interfaces.exceptions.forbidden;

public class NotSessionCreatorException extends ForbiddenException {
    public NotSessionCreatorException(String message) {
        super(message);
    }
}
