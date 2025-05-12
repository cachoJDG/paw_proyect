package ar.edu.itba.paw.models;

import java.util.Objects;
import java.util.UUID;

public class User {

    private final String mail;
    private final UUID uId;
    private final String password;
    private final String firstName;
    private final String lastName;
    private final String uLanguage;
    private final long imageId;
    private final Boolean isGuest;
    private final Boolean isVerified;

    public User(String mail, UUID uId, String password, String firstName,
                String lastName, String language,
                long imageId, Boolean isGuest, Boolean isVerified) {
        this.mail = mail;
        this.uId = uId;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.uLanguage = language;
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

    public String getuLanguage() {
        return uLanguage;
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

    public UUID getuId() {
        return uId;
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
        return Objects.equals(uId, other.uId);  // misma clave → mismo usuario
    }

    @Override
    public int hashCode() {
        return Objects.hash(uId);
    }
}
