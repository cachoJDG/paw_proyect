package ar.edu.itba.paw.interfaces.exceptions;

@Deprecated
public class UserExistsException extends ar.edu.itba.paw.interfaces.exceptions.conflict.UserExistsException {

    public UserExistsException(String email) {
        super(email);
    }
}
