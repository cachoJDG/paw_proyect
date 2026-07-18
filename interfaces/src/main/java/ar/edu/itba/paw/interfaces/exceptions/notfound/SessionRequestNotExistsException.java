package ar.edu.itba.paw.interfaces.exceptions.notfound;

public class SessionRequestNotExistsException extends NotFoundException {

    private static final String DEFAULT_MESSAGE = "exception.session.request.not.exists";

    public SessionRequestNotExistsException() {
        super(DEFAULT_MESSAGE);
    }


    public SessionRequestNotExistsException(String message) {
        super(message);
    }
}
