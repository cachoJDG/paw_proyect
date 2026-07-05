package ar.edu.itba.paw.webapp.form.rest.user;

import javax.validation.constraints.Email;

public class ForgotPasswordForm {
    @Email(message = "{forgotPasswordForm.email.invalid}")
    private String email;

    public ForgotPasswordForm() {
        // Empty constructor for deserialization
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
