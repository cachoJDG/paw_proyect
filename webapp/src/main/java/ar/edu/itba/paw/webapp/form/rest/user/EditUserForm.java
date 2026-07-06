package ar.edu.itba.paw.webapp.form.rest.user;

import ar.edu.itba.paw.webapp.form.annotations.LanguageConstraint;

import javax.validation.constraints.Size;

public class EditUserForm {

    @Size(max = 20, message = "{editUserForm.firstName.size}")
    private String firstName;

    @Size(max = 20, message = "{editUserForm.lastName.size}")
    private String lastName;

    //TODO: Oliva tiene que poder ser null.
    @LanguageConstraint(message = "{editUserForm.language.invalid}")
    private String language;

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



    public Long getImageId() {
        return imageId;
    }

    public void setImageId(Long imageId) {
        this.imageId = imageId;
    }
}
