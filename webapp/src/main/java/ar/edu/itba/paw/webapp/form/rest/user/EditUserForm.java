package ar.edu.itba.paw.webapp.form.rest.user;

import ar.edu.itba.paw.webapp.form.annotations.LanguageConstraint;

import javax.validation.constraints.Size;

public class EditUserForm {

    @Size(max = 20, message = "first name must be at most 20 characters long")
    private String firstName;

    @Size(max = 20, message = "last name must be at most 20 characters long")
    private String lastName;

    @LanguageConstraint
    private String language;

    @Size(min=6, max=20, message = "password must be between 6 and 20 characters long")
    private String password;

    private Long imageId;

    public EditUserForm() {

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

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Long getImageId() {
        return imageId;
    }

    public void setImageId(Long imageId) {
        this.imageId = imageId;
    }
}
