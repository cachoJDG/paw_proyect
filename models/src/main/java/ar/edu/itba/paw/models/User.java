package ar.edu.itba.paw.models;

import java.util.Date;
import java.util.UUID;

public class User {

    private final String mail;
    private final UUID u_id;
    private final String password;
    private final String firstName;
    private final String lastName;
    private final Date birthDate;
    private final String gender;
    private final String u_language;
    private final UUID imageId;


    public User(String mail, UUID u_id, String password, String firstName,
                String lastName, Date birthDate, String gender, String language,
                UUID imageId) {
        this.mail = mail;
        this.u_id = u_id;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthDate = birthDate;
        this.gender = gender;
        this.u_language = language;
        this.imageId = imageId;
    }

    public String getPassword() {
        return password;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public Date getBirthDate() {
        return birthDate;
    }

    public String getGender() {
        return gender;
    }

    public String getU_language() {
        return u_language;
    }

    public UUID getImageId() {
        return imageId;
    }




    public UUID getU_id() {
        return u_id;
    }


    public String getMail() {
        return mail;
    }

}
