package ar.edu.itba.paw.models;

import java.time.LocalDate;
import java.util.Date;
import java.util.Objects;
import java.util.UUID;

public class User {

    private final String mail;
    private final UUID u_id;
    private final String password;
    private final String firstName;
    private final String lastName;
    private final LocalDate birthDate;
    private final String gender;
    private final String u_language;
    private final long imageId;
    private final Boolean isAnonymous;


    public User(String mail, UUID u_id, String password, String firstName,
                String lastName, LocalDate birthDate, String gender, String language,
                long imageId, Boolean isAnonymous) {
        this.mail = mail;
        this.u_id = u_id;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthDate = birthDate;
        this.gender = gender;
        this.u_language = language;
        this.imageId = imageId;
        this.isAnonymous = isAnonymous;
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

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public String getGender() {
        return gender;
    }

    public String getU_language() {
        return u_language;
    }

    public long getImageId() {
        return imageId;
    }

    public Boolean getAnonymous() {
        return isAnonymous;
    }

    public UUID getU_id() {
        return u_id;
    }


    public String getMail() {
        return mail;
    }

    @Override
    public String toString() {
        return "User{" +
                "mail='" + mail + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;               // misma instancia
        if (o == null || getClass() != o.getClass()) return false;
        User other = (User) o;
        return Objects.equals(u_id, other.u_id);  // misma clave → mismo usuario
    }

    @Override
    public int hashCode() {
        return Objects.hash(u_id);
    }
}
