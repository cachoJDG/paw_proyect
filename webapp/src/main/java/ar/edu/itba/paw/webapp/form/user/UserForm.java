package ar.edu.itba.paw.webapp.form.user;

import ar.edu.itba.paw.webapp.form.annotations.PasswordMatches;

import javax.validation.constraints.Email;


import javax.validation.constraints.Size;

//aca habria que poner una FieldMatch annotation
//para validar el password y confirm password
//pero hay que crearla a mano.


@PasswordMatches(message = "Passwords don't match")
public class UserForm {
    @Size(min = 1)
    @Email
    private String username;
    @Size(min = 6, max = 100)
    private String password;
    @Size(min = 6, max = 100)
    private String repeatPassword;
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
}