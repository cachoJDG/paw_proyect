package ar.edu.itba.paw.webapp.auth.handlers;

public class AuthErrorDto {
    private String message;

    public AuthErrorDto() { }

    public AuthErrorDto(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}