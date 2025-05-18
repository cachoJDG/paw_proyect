package ar.edu.itba.paw.models;

import ar.edu.itba.paw.models.event.EventStat;
import ar.edu.itba.paw.models.profile.ProfileFootballStats;
import ar.edu.itba.paw.models.profile.ProfileTennisStats;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.models.session.SessionStats;

import javax.persistence.*;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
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

    @OneToMany(mappedBy = "creator_id", fetch = FetchType.LAZY)
    private Set<Session> sessionsCreated;

    @OneToMany(mappedBy = "u_id", fetch = FetchType.LAZY)
    private Set<EventStat> eventStats;

    @OneToMany(mappedBy = "u_id", fetch = FetchType.LAZY)
    private Set<SessionStats> sessionStats;

    @OneToOne(mappedBy = "u_id")
    private ProfileFootballStats footballStats;

    @OneToOne(mappedBy = "u_id")
    private ProfileTennisStats tennisStats;

    // TODO preguntar si es correcto hacer esto
    @ManyToMany
    @JoinTable(
            name = "users_per_session",
            joinColumns = @JoinColumn(name = "u_id"),
            inverseJoinColumns = @JoinColumn(name = "s_id")
    )
    private Set<Session> joinedSessions;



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

    public Set<Session> getSessionsCreated() {
        return sessionsCreated;
    }

    public void setSessionsCreated(Set<Session> sessionsCreated) {
        this.sessionsCreated = sessionsCreated;
    }

    public Boolean getVerified() {
        return isVerified;
    }

    public void setVerified(Boolean verified) {
        isVerified = verified;
    }

    public Boolean getGuest() {
        return isGuest;
    }

    public void setGuest(Boolean guest) {
        isGuest = guest;
    }

    public void setImageId(long imageId) {
        this.imageId = imageId;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setuLanguage(String uLanguage) {
        this.uLanguage = uLanguage;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }

    public void setuId(UUID uId) {
        this.uId = uId;
    }

    public ProfileFootballStats getFootballStats() {
        return footballStats;
    }

    public void setFootballStats(ProfileFootballStats footballStats) {
        this.footballStats = footballStats;
    }

    public ProfileTennisStats getTennisStats() {
        return tennisStats;
    }

    public void setTennisStats(ProfileTennisStats tennisStats) {
        this.tennisStats = tennisStats;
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

    public Set<EventStat> getEventStats() {
        return eventStats;
    }

    public void setEventStats(Set<EventStat> eventStats) {
        this.eventStats = eventStats;
    }

    public Set<SessionStats> getSessionStats() {
        return sessionStats;
    }

    public void setSessionStats(Set<SessionStats> sessionStats) {
        this.sessionStats = sessionStats;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User user)) return false;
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
