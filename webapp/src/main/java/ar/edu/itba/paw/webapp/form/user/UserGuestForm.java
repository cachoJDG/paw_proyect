package ar.edu.itba.paw.webapp.form.user;

import javax.validation.Valid;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

public class UserGuestForm {

    // Para invitar usuario existente
    @NotBlank
    @Email
    private String email;

    @Valid
    private PasswordForm password;

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public PasswordForm getPassword() {
        return password;
    }
    public void setPassword(PasswordForm password) {
        this.password = password;
    }
}
