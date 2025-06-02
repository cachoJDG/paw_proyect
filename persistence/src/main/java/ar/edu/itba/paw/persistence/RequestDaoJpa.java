package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.friends.FriendRequest;
import ar.edu.itba.paw.models.friends.FriendRequestId;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.persistenceinterface.RequestsDao;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import java.util.List;
import java.util.Set;
import java.util.UUID;


//TODO handle error?
/// TODO para mi usar queries es innecesario y no es la idea
@Repository
public class RequestDaoJpa implements RequestsDao {
    @PersistenceContext
    private EntityManager em;

    @Override
    public void requestJoin(long sessionId, UUID user){
        RequestModel request = new RequestModel(sessionId, user);
        em.persist(request);
    }

    @Override
    public void cleanUpRequest(long sessionId, UUID userId){

        RequestModel request = em.find(RequestModel.class, new RequestModelId(sessionId, userId));
        if (request != null) {
            em.remove(request);
        }
    }

    @Override
    public List<User> getRequests(long sessionId) {
        TypedQuery<User> query = em.createQuery(
                "SELECT u FROM User u JOIN RequestModel r ON u.uId = r.uId WHERE r.sId = :sessionId",
                User.class);
        query.setParameter("sessionId", sessionId);
        return query.getResultList();
    }

    @Override
    public Long findRequest(long sessionId, UUID userId) {
        RequestModel request = em.find(RequestModel.class, new RequestModelId(sessionId, userId));
        return request != null ? request.getsId() : null;
    }

    @Override
    public List<Long> getUserPendingSessionRequests(UUID uId) {
        TypedQuery<Long> query = em.createQuery(
                "SELECT r.sId FROM RequestModel r WHERE r.uId = :userId",
                Long.class);
        query.setParameter("userId", uId);
        return query.getResultList();
    }

    @Override
    public boolean createInvitation(long sessionId, UUID userId) {
        // Primero eliminamos cualquier invitación existente
        Session s = em.find(Session.class, sessionId);
        User u = em.find(User.class, userId);
        SessionInvitation existingInvitation = em.find(SessionInvitation.class, new SessionInvitationId(s, u));
        if (existingInvitation != null) {
            em.remove(existingInvitation);
        }
        // Luego creamos la nueva invitación
        SessionInvitation invitation = new SessionInvitation(s,u);
        em.persist(invitation);
        return true;
    }

    @Override
    public boolean acceptInvitation(long sessionId, UUID userId) {
        // Buscamos la invitación usando la clave compuesta
        Session s = em.find(Session.class, sessionId);
        User u = em.find(User.class, userId);
        SessionInvitation invitation = em.find(SessionInvitation.class, new SessionInvitationId(s,u));

        if (invitation != null) {
            em.remove(invitation);
            return true;
        }

        return false;
    }

    //TODO es igual al de arriba pero es cierto que representan cosas diferentes.
    @Override
    public boolean deleteInvitation(long sessionId, UUID userId) {
        Session s = em.find(Session.class, sessionId);
        User u = em.find(User.class, userId);
        SessionInvitation invitation = em.find(SessionInvitation.class, new SessionInvitationId(s,u));

        if (invitation != null) {
            em.remove(invitation);
            return true;
        }

        return false;
    }

    //Friends requests:

    @Override
    public void sendFriendRequest(UUID sender, UUID receiver) {
        User senderUser = em.find(User.class, sender);
        User receiverUser = em.find(User.class, receiver);
        senderUser.getSentFriendRequests().add(new FriendRequest(senderUser, receiverUser));
        receiverUser.getReceivedFriendRequests().add(new FriendRequest(receiverUser, senderUser));
        em.persist(senderUser);
        em.persist(receiverUser);
    }
    @Override
    public void cancelFriendRequest(UUID userId, UUID friendId) {
        User sender = em.find(User.class, userId);
        User receiver = em.find(User.class, friendId);

        FriendRequest request = em.find(FriendRequest.class, new FriendRequestId(sender, receiver));

        sender.getSentFriendRequests().remove(sentRequest);
        receiver.getReceivedFriendRequests().remove(receivedRequest);
        em.persist(sender);
        em.persist(receiver);
    }

    @Override
    public void rejectFriendRequest(UUID userId, UUID friendId) {
        cancelFriendRequest(userId, friendId);
    }

    //TODO MODULARIZAR (?)
    @Override
    public void acceptFriendRequest(UUID userId, UUID friendId) {
        User receiver = em.find(User.class, userId);
        User sender = em.find(User.class, friendId);

        receiver.getFriends().add(sender);
        sender.getFriends().add(receiver);

        FriendRequest request = em.find(FriendRequest.class, new FriendRequestId(sender, receiver));

        receiver.getReceivedFriendRequests().remove(request);
        sender.getSentFriendRequests().remove(request);
        em.persist(receiver);
        em.persist(sender);
    }

    @Override
    public void removeFriend(UUID userId, UUID friendId) {
        User receiver = em.find(User.class, userId);
        User sender = em.find(User.class, friendId);

        receiver.getFriends().remove(sender);
        sender.getFriends().remove(receiver);
        em.persist(receiver);
        em.persist(sender);
    }

    @Override
    public Set<FriendRequest> getFriendRequests(UUID uId) {
        User user = em.find(User.class, uId);
        return user.getReceivedFriendRequests();
    }

    @Override
    public Set<FriendRequest> getSentFriendRequests(UUID uId) {
        User user = em.find(User.class, uId);
        return user.getSentFriendRequests();
    }

    //TODO: Se puede separar en dos distinatas que chequeen si existe una solicitud o una amistad y en el service hacer un OR
    //para no hacer dos queries si no hiciera falta.
    /// TODO esto hay que usar users.getFriends o users.getFriendsRequests
    @Override
    public boolean existsFriendRequestOrFriendship(UUID senderId, UUID receiverId) {
        User receiver = em.find(User.class, senderId);
        User sender = em.find(User.class, receiverId);

        boolean isFriend = receiver.getFriends().contains(sender);
        boolean hasSentRequest = receiver.getSentFriendRequests().contains(sender);

        return isFriend || hasSentRequest;
    }


}
