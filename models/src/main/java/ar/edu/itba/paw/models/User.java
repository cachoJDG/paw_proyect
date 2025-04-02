package ar.edu.itba.paw.models;

import java.util.Date;

public class User {

    private final String mail;
    private final long u_id;
    private final String password;
    private final String firstName;
    private final String lastName;
    private final Date birthDate;
    private final String gender;
    private final String u_language;
    private final long imageId;

    public User(String mail, long u_id, String password, String firstName, 
                String lastName, Date birthDate, String gender, String language,
                long imageId) {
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

    public long getU_id() {
        return u_id;
    }


    public String getMail() {
        return mail;
    }

}
