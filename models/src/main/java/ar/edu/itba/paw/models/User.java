package ar.edu.itba.paw.models;

import java.util.Objects;
import java.util.UUID;

public class User {

    private final String mail;
    private final UUID u_id;
    private final String password;
    private final String firstName;
    private final String lastName;
    private final String u_language;
    private final long imageId;
    private final Boolean isGuest;
    private final Boolean isVerified;

    public User(String mail, UUID u_id, String password, String firstName,
                String lastName, String language,
                long imageId, Boolean isGuest, Boolean isVerified) {
        this.mail = mail;
        this.u_id = u_id;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.u_language = language;
        this.imageId = imageId;
        this.isGuest = isGuest;
        this.isVerified = isVerified;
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

    public String getU_language() {
        return u_language;
    }

    public long getImageId() {
        return imageId;
    }


    public Boolean isGuest() {
        return isGuest;
    }

    public Boolean isVerified() {
        return isVerified;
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
