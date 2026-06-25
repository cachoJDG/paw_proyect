package ar.edu.itba.paw.interfaces.exceptions.conflict;

public class RequestAlreadyHandledException extends ConflictException {
    public RequestAlreadyHandledException(String message) {
        super(message);
    }
}
