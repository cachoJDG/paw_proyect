package ar.edu.itba.paw.models.friends;

import ar.edu.itba.paw.models.User;
import javax.persistence.*;

@Entity
@Table(name = "friend_requests")
@IdClass(FriendRequestId.class)
public class FriendRequest {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id", referencedColumnName = "u_id", nullable = false)
    private User sender;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_id", referencedColumnName = "u_id", nullable = false)
    private User receiver;

    @Column(name = "status", nullable = false)
    private String status; // ejemplo: "PENDING", "ACCEPTED", "REJECTED"

    public FriendRequest() {}

    public FriendRequest(User sender, User receiver, String status) {
        this.sender = sender;
        this.receiver = receiver;
        this.status = status;
    }

    public User getSender() {
        return sender;
    }

    public void setSender(User sender) {
        this.sender = sender;
    }

    public User getReceiver() {
        return receiver;
    }

    public void setReceiver(User receiver) {
        this.receiver = receiver;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
