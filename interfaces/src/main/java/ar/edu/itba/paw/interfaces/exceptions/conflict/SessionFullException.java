package ar.edu.itba.paw.interfaces.exceptions.conflict;

public class SessionFullException extends ConflictException {
    public SessionFullException(String message) {
        super(message);
    }
    public SessionFullException(){
        super("exception.session.IsFull");
    }
}