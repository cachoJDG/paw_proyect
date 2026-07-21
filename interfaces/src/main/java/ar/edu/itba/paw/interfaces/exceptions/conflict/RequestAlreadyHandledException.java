package ar.edu.itba.paw.interfaces.exceptions.conflict;

public class RequestAlreadyHandledException extends ConflictException {
    private static final String DEFAULT_MESSAGE = "exception.already.handled.request";

    public RequestAlreadyHandledException() {
        super(DEFAULT_MESSAGE);
    }

    public RequestAlreadyHandledException(String message) {
        super(message);
    }
}
