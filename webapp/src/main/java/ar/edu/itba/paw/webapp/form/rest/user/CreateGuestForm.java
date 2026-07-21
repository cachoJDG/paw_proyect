package ar.edu.itba.paw.webapp.form.rest.user;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class CreateGuestForm {

    @NotBlank
    @Email(message = "{createGuestForm.email.invalid}")
    @Size(max = 50, message = "{createGuestForm.email.size}")
    private String email;

    public CreateGuestForm() {
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
