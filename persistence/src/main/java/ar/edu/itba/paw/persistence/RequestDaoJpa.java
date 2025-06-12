package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.friends.FriendRequest;
import ar.edu.itba.paw.models.friends.FriendRequestId;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.persistenceinterface.RequestsDao;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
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
        /// TODO esto por las dudas para que no explote agregue este chequeo pero no se si es necesario
        if(s.getParticipants().contains(u)){
            return false;
        }


        /// TODO esto esta mal seguro. no se xq usar el modelo java me esta tirando un dataIntegrity exception
        /// Y no me deja hacer el insert.
        Query query = em.createNativeQuery("INSERT INTO session_invitations (s_id, u_id) VALUES (?, ?)");
        query.setParameter(1, sessionId);
        query.setParameter(2, userId);
        query.executeUpdate();

//        // Luego creamos la nueva invitación
//        SessionInvitation invitation = new SessionInvitation(s,u);
//        em.persist(invitation);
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

    /// note, even if hibernate will automatically update the getSentFriendRequests and getReceivedFriendRequests
    /// sets, it wont update for the current transaction, so it is safe to update it manually.
    /// hibernate will update the database, and the sets will be updated next time the entity is fetched.
    /// but it wont have them ready for the current transaction, unless we add them manually.
    @Override
    public void sendFriendRequest(UUID sender, UUID receiver) {
        User senderUser = em.find(User.class, sender);
        User receiverUser = em.find(User.class, receiver);
        FriendRequest fr = new FriendRequest(senderUser, receiverUser);
        senderUser.getSentFriendRequests().add(fr);
        receiverUser.getReceivedFriendRequests().add(fr);
        em.persist(fr);
        em.persist(senderUser);
        em.persist(receiverUser);

    }
    @Override
    public void cancelFriendRequest(UUID userId, UUID friendId) {
        removeFriendRequestFromDatabase(userId, friendId);
    }

    private boolean removeFriendRequestFromDatabase(User sender, User receiver) {
        FriendRequest request = em.find(FriendRequest.class, new FriendRequestId(sender, receiver));
        if (request != null) {
            sender.getSentFriendRequests().remove(request);
            receiver.getReceivedFriendRequests().remove(request);
            em.remove(request);
            em.persist(sender);
            em.persist(receiver);
            return true;
        }
        return false;
    }
    private boolean removeFriendRequestFromDatabase(UUID sender, UUID receiver) {
        User senderUser = em.find(User.class, sender);
        User receiverUser = em.find(User.class, receiver);
        return removeFriendRequestFromDatabase(senderUser, receiverUser);
    }

    @Override
    public void rejectFriendRequest(UUID userId, UUID friendId) {
        removeFriendRequestFromDatabase(userId, friendId);
    }

    //TODO MODULARIZAR (?)
    @Override
    public void acceptFriendRequest(UUID userId, UUID friendId) {
        User receiver = em.find(User.class, userId);
        User sender = em.find(User.class, friendId);

        removeFriendRequestFromDatabase(sender, receiver);

        receiver.getFriends().add(sender);
        sender.getFriends().add(receiver);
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
    public List<FriendRequest> getFriendRequests(UUID uId, int page, int pageSize) {
        // Calcular el offset basado en la página y tamaño
        int offset = (page - 1) * pageSize;

        // Consulta SQL nativa para obtener solicitudes de amistad recibidas
        String sql = "SELECT fr.* FROM friend_requests fr " +
                "WHERE fr.receiver_id = :receiverId " +
                "LIMIT :pageSize OFFSET :offset";

        // Crear la consulta nativa mapeando los resultados a la entidad FriendRequest
        Query query = em.createNativeQuery(sql, FriendRequest.class);
        query.setParameter("receiverId", uId);
        query.setParameter("pageSize", pageSize);
        query.setParameter("offset", offset);

        // Ejecutar la consulta y obtener los resultados
        @SuppressWarnings("unchecked")
        List<FriendRequest> requests = query.getResultList();

        return requests;
    }

    @Override
    public List<FriendRequest> getSentFriendRequests(UUID uId, int page, int pageSize) {
        // Calcular el offset para la paginación
        int offset = (page - 1) * pageSize;

        // Consulta SQL nativa para obtener las solicitudes de amistad enviadas
        String sql = "SELECT fr.* FROM friend_requests fr " +
                "WHERE fr.sender_id = :senderId " +
                "LIMIT :pageSize OFFSET :offset";

        // Crear y configurar la consulta nativa
        Query query = em.createNativeQuery(sql, FriendRequest.class);
        query.setParameter("senderId", uId);
        query.setParameter("pageSize", pageSize);
        query.setParameter("offset", offset);

        // Ejecutar la consulta
        @SuppressWarnings("unchecked")
        List<FriendRequest> requests = query.getResultList();

        return requests;
    }


    @Override
    public boolean existsFriendRequestOrFriendship(UUID senderId, UUID receiverId) {
        return existsFriendRequest(senderId, receiverId) || existsFriendship(senderId, receiverId);
    }

    @Override
    public boolean existsFriendRequest(UUID senderId, UUID receiverId) {
        User sender = em.find(User.class, senderId);
        User receiver = em.find(User.class, receiverId);
        return em.find(FriendRequest.class, new FriendRequestId(sender, receiver)) != null ||
                em.find(FriendRequest.class, new FriendRequestId(receiver, sender)) != null;
    }

    @Override
    public boolean existsFriendship(UUID senderId, UUID receiverId) {
        User sender = em.find(User.class, senderId);
        User receiver = em.find(User.class, receiverId);
        return receiver.getFriends().contains(sender);
    }

    @Override
    public List<User> getSessionInvitations(long sessionId) {
        return em.find(Session.class, sessionId).getInvitations().stream()
                .map(SessionInvitation::getUser)
                .toList();
    }


}
