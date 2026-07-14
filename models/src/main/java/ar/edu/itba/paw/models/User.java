package ar.edu.itba.paw.models;

import ar.edu.itba.paw.models.event.FootballEventStat;
import ar.edu.itba.paw.models.event.TennisEventStat;

import ar.edu.itba.paw.models.friends.Friendship;
import ar.edu.itba.paw.models.friends.FriendshipStatus;
import ar.edu.itba.paw.models.profile.ProfileFootballStats;
import ar.edu.itba.paw.models.profile.ProfileTennisStats;
import ar.edu.itba.paw.models.session.Participation;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.models.session.SessionFootballStats;
import ar.edu.itba.paw.models.session.SessionTennisStats;

import javax.persistence.*;
import java.io.Serial;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;


@Entity
@Table(name = "user_accounts")
public class User implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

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


    @Column(name = "is_guest", nullable = false)
    private Boolean isGuest;

    @Column(name = "is_verified", nullable = false)
    private Boolean isVerified;



    @OneToMany(mappedBy = "creator", fetch = FetchType.LAZY)
    private Set<Session> sessionsCreated;

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private Set<FootballEventStat> eventFootballStats;


    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private Set<TennisEventStat> eventTennisStats;

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private Set<SessionFootballStats> sessionFootballStats;

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private Set<SessionTennisStats> sessionTennisStats;

    @OneToOne(mappedBy = "user", fetch = FetchType.LAZY)
    private ProfileFootballStats footballStats;

    @OneToOne(mappedBy = "user", fetch = FetchType.LAZY)
    private ProfileTennisStats tennisStats;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "image_id")
    private Image profileImg;

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private Set<VerifyRequestModel> verifyRequestModel;


    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private Set<Participation> participations = new HashSet<>();



    @OneToMany(mappedBy = "user")
    private Set<Friendship> sentFriendships;


    @OneToMany(mappedBy = "friend")
    private Set<Friendship> receivedFriendships;

    public User() {

    }


    public User(String mail,
                String password,
                String firstName,
                String lastName,
                String uLanguage,
                Boolean isGuest,
                Boolean isVerified) {
        this.mail = mail;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.uLanguage = uLanguage;
        this.isGuest = isGuest;
        this.isVerified = isVerified;
    }


    public User(UUID userId) {
        this.uId = userId;
    }


    @PrePersist
    private void generateUuid() {
        if (uId == null) {
            uId = UUID.randomUUID();
        }
        if (isGuest == null)    isGuest    = false;
        if (isVerified == null) isVerified = false;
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

    public Set<VerifyRequestModel> getVerifyRequestModel() {
        return verifyRequestModel;
    }

    public void setVerifyRequestModel(Set<VerifyRequestModel> verifyRequestModel) {
        this.verifyRequestModel = verifyRequestModel;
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

    public boolean isGuest() {
        return isGuest;
    }

    public boolean isVerified() {
        return isVerified;
    }

    public Set<FootballEventStat> getEventFootballStats() {
        return eventFootballStats;
    }

    public void setEventFootballStats(Set<FootballEventStat> eventFootballStats) {
        this.eventFootballStats = eventFootballStats;
    }

    public Set<TennisEventStat> getEventTennisStats() {
        return eventTennisStats;
    }

    public void setEventTennisStats(Set<TennisEventStat> eventTennisStats) {
        this.eventTennisStats = eventTennisStats;
    }

    public Set<SessionFootballStats> getSessionFootballStats() {
        return sessionFootballStats;
    }

    public void setSessionFootballStats(Set<SessionFootballStats> sessionFootballStats) {
        this.sessionFootballStats = sessionFootballStats;
    }

    public Set<SessionTennisStats> getSessionTennisStats() {
        return sessionTennisStats;
    }

    public void setSessionTennisStats(Set<SessionTennisStats> sessionTennisStats) {
        this.sessionTennisStats = sessionTennisStats;
    }



    public Set<Participation> getParticipations() {
        return participations;
    }

    public void setParticipations(Set<Participation> participations) {
        this.participations = participations;
    }

    public Image getProfileImg() {
        return profileImg;
    }

    public void setProfileImg(Image profileImg) {
        this.profileImg = profileImg;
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

    //TODO: check fields OLIVE
    public String eTagHasCode(){
        int hash = Objects.hash(uId, mail, firstName, lastName, uLanguage, isGuest, isVerified, profileImg);
        return Integer.toHexString(hash);
    }

    @Override
    public String toString() {
        return "User{" +
                "mail='" + mail + '\'' +
                '}';
    }

    public Set<Friendship> getSentFriendships() {
        return sentFriendships;
    }

    public void setSentFriendships(Set<Friendship> friendRequests) {
        this.sentFriendships = friendRequests;
    }

    public Set<Friendship> getReceivedFriendships() {
        return receivedFriendships;
    }

    public void setReceivedFriendships(Set<Friendship> receivedFriendRequests) {
        this.receivedFriendships = receivedFriendRequests;
    }





}
