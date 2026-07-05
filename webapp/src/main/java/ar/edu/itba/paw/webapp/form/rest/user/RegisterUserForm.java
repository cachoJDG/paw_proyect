package ar.edu.itba.paw.webapp.form.rest.user;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class RegisterUserForm {

    @NotBlank
    @Email(message = "{registerUserForm.email.invalid}")
    @Size(max = 50, message = "{registerUserForm.email.size}")
    private String email;

    @NotBlank
    @Size(min = 6, max = 20, message = "{registerUserForm.password.size}")
    private String password;

    @NotBlank
    @Size(max = 20, message = "{registerUserForm.firstName.size}")
    private String firstName;

    @NotBlank
    @Size(max = 20, message = "{registerUserForm.lastName.size}")
    private String lastName;

    public RegisterUserForm() {
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
}
