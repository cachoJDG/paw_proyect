package ar.edu.itba.paw.interfaces.exceptions.notfound;

public class SessionRequestNotExistsException extends NotFoundException {
    public SessionRequestNotExistsException(String message) {
        super(message);
    }
}
