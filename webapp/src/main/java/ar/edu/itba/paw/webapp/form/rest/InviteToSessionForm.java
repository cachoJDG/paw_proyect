package ar.edu.itba.paw.webapp.form.rest;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotNull;

public class InviteToSessionForm {

    @NotNull()
    @Email(message = "{Email.InviteToSessionForm.email}")
    private String email;

    public InviteToSessionForm() {
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

}
