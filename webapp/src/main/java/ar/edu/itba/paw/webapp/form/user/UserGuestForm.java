package ar.edu.itba.paw.webapp.form.user;

import javax.validation.Valid;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Locale;
import java.util.UUID;

public class UserGuestForm {

    @Valid
    private PasswordForm password;

    @NotNull
    private UUID userId;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @NotBlank
    private String email;

    @NotNull
    private Long sessionId;

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

    public PasswordForm getPassword() {
        return password;
    }
    public void setPassword(PasswordForm password) {
        this.password = password;
    }
}
