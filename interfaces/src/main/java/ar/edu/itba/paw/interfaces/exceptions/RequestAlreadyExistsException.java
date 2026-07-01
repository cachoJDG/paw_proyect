package ar.edu.itba.paw.interfaces.exceptions;

@Deprecated
public class RequestAlreadyExistsException extends ar.edu.itba.paw.interfaces.exceptions.conflict.RequestAlreadyExistsException {

    public RequestAlreadyExistsException() {
        super();
    }

    public RequestAlreadyExistsException(String message) {
        super(message);
    }
}
