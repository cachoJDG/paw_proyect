package ar.edu.itba.paw.models;

import javax.persistence.*;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "user_accounts")
public class User {
// Si quiero tener una sequencia
//    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "users_user_id_seq")
//    @SequenceGenerator(sequenceName = "users_user_id_seq", name = "users_user_id_seq", allocationSize = 1)
    @Id
    @Column(name = "u_id", columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID uId;

    @Column(name = "mail", nullable = false, unique = true)
    private String mail;

    @Column(name = "password", length = 100, nullable = false)
    private String password;

    @Column(name = "u_language", length = 10)
    private String uLanguage;

    @Column(name = "firstname", length = 50)
    private String firstName;

    @Column(name = "lastname", length = 50)
    private String lastName;

    @Column(name = "image_id")
    private long imageId;

    @Column(name = "is_guest", nullable = false)
    private Boolean isGuest;

    @Column(name = "is_verified", nullable = false)
    private Boolean isVerified;


    /* package */ User() {
        // Just for Hibernate, we love you!
    }


    /// TODO si no anda, gago dice que puede ser xq imageId tiene que ser un Long
    public User(String mail,
                String password,
                String firstName,
                String lastName,
                String uLanguage,
                long imageId,
                Boolean isGuest,
                Boolean isVerified) {
        this.mail = mail;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.uLanguage = uLanguage;
        this.imageId = imageId;
        this.isGuest = isGuest;
        this.isVerified = isVerified;
    }

    // constructor para la generacion
    public User(String mail, String password, String uLanguage, String firstName, String lastName) {
        this(mail, password, firstName, lastName, uLanguage, 0L, false, false);
    }

    public User(String email, UUID id, String s, String email1, Object o, String en, long l, boolean b, boolean b1) {
    }

    // Esto se deberia correr antes de guardarlo en la database
    @PrePersist
    public void generateUuid() {
        if (uId == null) {
            uId = UUID.randomUUID();
        }
    }

    public UUID getuId() {
        return uId;
    }

    public String getMail() {
        return mail;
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

    public boolean isGuest() {
        return isGuest;
    }

    public boolean isVerified() {
        return isVerified;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        User user = (User) o;
        return Objects.equals(uId, user.uId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uId);
    }

    @Override
    public String toString() {
        return "User{" +
                "mail='" + mail + '\'' +
                '}';
    }
}
