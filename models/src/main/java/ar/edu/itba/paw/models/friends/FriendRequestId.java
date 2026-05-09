//package ar.edu.itba.paw.models.friends;
//
//import ar.edu.itba.paw.models.User;
//
//import java.io.Serializable;
//import java.util.Objects;
//import java.util.UUID;
//
////TODO kill
//
//public class FriendRequestId implements Serializable {
//    private User sender;
//    private User receiver;
//
//    public FriendRequestId() {}
//
//    public FriendRequestId(User sender, User receiver) {
//        this.sender = sender;
//        this.receiver = receiver;
//    }
//
//    @Override
//    public boolean equals(Object o) {
//        if (this == o) return true;
//        if (!(o instanceof FriendRequestId)) return false;
//        FriendRequestId that = (FriendRequestId) o;
//        return Objects.equals(sender, that.sender) &&
//                Objects.equals(receiver, that.receiver);
//    }
//
//    @Override
//    public int hashCode() {
//        return Objects.hash(sender, receiver);
//    }
//}
