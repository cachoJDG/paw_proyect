package ar.edu.itba.paw.webapp.form.rest.user;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class RegisterGuestForm {

    @NotBlank
    @Size(min = 6, max = 25)
    private String password;

    @NotNull
    private Long sessionId;

    public RegisterGuestForm() {
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }
}
