package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.friends.FriendRequest;
import ar.edu.itba.paw.models.friends.Friendship;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.persistenceinterface.RequestsDao;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import java.util.List;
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
        FriendRequest friendRequest = new FriendRequest(senderUser, receiverUser, "Pending");
        em.persist(friendRequest);
    }

    @Override
    public List<User> getFriendRequests(UUID uId) {
        TypedQuery<User> query = em.createQuery(
                "SELECT fr.sender FROM FriendRequest fr WHERE fr.receiver.uId = :userId AND fr.status = 'Pending'",
                User.class);
        query.setParameter("userId", uId);
        return query.getResultList();
    }

    @Override
    public List<User> getSentFriendRequests(UUID uId) {
        TypedQuery<User> query = em.createQuery(
                "SELECT fr.receiver FROM FriendRequest fr WHERE fr.sender.uId = :userId AND fr.status = 'Pending'",
                User.class);
        query.setParameter("userId", uId);
        return query.getResultList();
    }

    @Override
    public void cancelFriendRequest(UUID userId, UUID friendId) {
        TypedQuery<FriendRequest> query = em.createQuery(
                "SELECT fr FROM FriendRequest fr WHERE fr.sender.uId = :userId AND fr.status = 'Pending' AND fr.receiver.uId = :friendId",
                FriendRequest.class);
        query.setParameter("userId", userId);
        query.setParameter("friendId", friendId);
        List<FriendRequest> requests = query.getResultList();

        for (FriendRequest request : requests) {
            em.remove(request);
        }
    }

    @Override
    public void rejectFriendRequest(UUID userId, UUID friendId) {
        TypedQuery<FriendRequest> query = em.createQuery(
                "SELECT fr FROM FriendRequest fr WHERE fr.sender.uId = :friendId AND fr.status = 'Pending' AND fr.receiver.uId = :userId",
                FriendRequest.class);
        query.setParameter("userId", userId);
        query.setParameter("friendId", friendId);
        List<FriendRequest> requests = query.getResultList();

        for (FriendRequest request : requests) {
            em.remove(request);
        }
    }

    @Override
    public void acceptFriendRequest(UUID userId, UUID friendId) {
        User receiver = em.find(User.class, userId);
        User sender = em.find(User.class, friendId);

        //Todo no se si lo mejor es hacerlo así pero lo charlamos.
        Friendship friendship = new Friendship(sender, receiver);
        Friendship friendship1 = new Friendship(receiver, sender);
        em.persist(friendship);
        em.persist(friendship1);
    }

    @Override
    public void removeFriend(UUID userId, UUID friendId) {
        TypedQuery<Friendship> query = em.createQuery(
                "SELECT f FROM Friendship f WHERE (f.user.uId = :userId AND f.friend.uId = :friendId) OR (f.friend.uId = :userId AND f.user.uId = :friendId)",
                Friendship.class);
        query.setParameter("userId", userId);
        query.setParameter("friendId", friendId);
        List<Friendship> friendships = query.getResultList();

        for (Friendship friendship : friendships) {
            em.remove(friendship);
        }
    }

    //TODO: Se puede separar en dos distinatas que chequeen si existe una solicitud o una amistad y en el service hacer un OR
    //para no hacer dos queries si no hiciera falta.
    /// TODO esto hay que usar users.getFriends o users.getFriendsRequests
    @Override
    public boolean existsFriendRequestOrFriendship(UUID senderId, UUID receiverId) {
        // Verificar si ya existe una solicitud en cualquier dirección
        TypedQuery<Long> requestQuery = em.createQuery(
                "SELECT COUNT(fr) FROM FriendRequest fr WHERE " +
                        "((fr.sender.uId = :senderId AND fr.receiver.uId = :receiverId) OR " +
                        "(fr.sender.uId = :receiverId AND fr.receiver.uId = :senderId))",
                Long.class);
        requestQuery.setParameter("senderId", senderId);
        requestQuery.setParameter("receiverId", receiverId);

        // Verificar si ya son amigos
        TypedQuery<Long> friendshipQuery = em.createQuery(
                "SELECT COUNT(f) FROM Friendship f WHERE " +
                        "(f.user.uId = :senderId AND f.friend.uId = :receiverId) OR " +
                        "(f.user.uId = :receiverId AND f.friend.uId = :senderId)",
                Long.class);
        friendshipQuery.setParameter("senderId", senderId);
        friendshipQuery.setParameter("receiverId", receiverId);

        return requestQuery.getSingleResult() > 0 || friendshipQuery.getSingleResult() > 0;
    }


}
