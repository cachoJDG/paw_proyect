package ar.edu.itba.paw.interfaces.exceptions.conflict;

public class UserExistsException extends ConflictException {

    private final String email;

    public UserExistsException(String email) {
        super("exception.user.Exists");
        this.email = email;
    }

    public String getEmail() {
        return email;
    }
}
