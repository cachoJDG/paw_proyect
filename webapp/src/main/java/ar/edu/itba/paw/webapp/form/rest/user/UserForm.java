package ar.edu.itba.paw.webapp.form.rest.user;

import ar.edu.itba.paw.webapp.form.annotations.PasswordMatches;

import javax.validation.constraints.*;

@PasswordMatches
public class UserForm {

    @Size(min = 1)
    @Email
    private String username;

    @Size(min = 6, max = 25)
    private String password;
    private String repeatPassword;

    @Size(max = 25)
    @NotBlank
    private String firstName;

    @Size(max = 25)
    @NotBlank
    private String lastName;

    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }
    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }
    public String getRepeatPassword() {
        return repeatPassword;
    }
    public void setRepeatPassword(String repeatPassword) {
        this.repeatPassword = repeatPassword;
    }

    public String getFirstName() {return firstName;}
    public void setFirstName(String firstName) {this.firstName = firstName;}
    public String getLastName() {return lastName;}
    public void setLastName(String lastName) {this.lastName = lastName;}
}