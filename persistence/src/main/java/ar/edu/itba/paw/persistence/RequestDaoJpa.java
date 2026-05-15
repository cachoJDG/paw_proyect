package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.friends.FriendRequest;
import ar.edu.itba.paw.models.friends.FriendRequestId;
import ar.edu.itba.paw.models.session.Participation;
import ar.edu.itba.paw.models.session.ParticipationStatus;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.persistenceinterface.RequestsDao;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


//TODO handle error?
/// TODO para mi usar queries es innecesario y no es la idea
@Repository
public class RequestDaoJpa implements RequestsDao {
    @PersistenceContext
    private EntityManager em;

    @Override
    public Participation requestJoin(Session session, User user) {
        Optional<Participation> maybeParticipation = findParticipation(session.getsId(), user.getuId());
        if(maybeParticipation.isPresent() && maybeParticipation.get().getStatus() == ParticipationStatus.REJECTED){
            Participation p = maybeParticipation.get();
            p.setStatus(ParticipationStatus.PENDING);
            em.persist(p);
            return p;
        }
        Participation request_participation = new Participation(session, user, ParticipationStatus.PENDING);
        em.persist(request_participation);
        return request_participation;
    }

    @Override
    public Optional<Participation> cleanUpRequest(long sessionId, UUID userId){
        Optional<Participation> participation = findParticipation(sessionId, userId);
        if(participation.isPresent()){
            em.remove(participation.get());
            return participation;
        } else {
            return Optional.empty();
        }
    }

    @Override
    public Optional<Participation> rejectJoinRequest(long sessionId, UUID userId){
        Optional<Participation> participation = findParticipation(sessionId, userId);
        if(participation.isPresent()){
            Participation p = participation.get();
            p.setStatus(ParticipationStatus.REJECTED);
            em.persist(p);
            return Optional.of(p);
        } else {
            return Optional.empty();
        }
    }

    @Override
    public Optional<Participation> acceptSessionRequest(long sessionId, UUID userId) {
        Optional<Participation> participation = findParticipation(sessionId, userId);
        if(participation.isPresent()){
            Participation p = participation.get();
            p.setStatus(ParticipationStatus.ACCEPTED);
            em.persist(p);
            return Optional.of(p);
        } else {
            return Optional.empty();
        }
    }

    @Override
    public Optional<Participation> handleParticipation(long sessionId, UUID userId, ParticipationStatus status) {
        Optional<Participation> participation = findParticipation(sessionId, userId);
        if(participation.isPresent()){
            Participation p = participation.get();
            p.setStatus(status);
            em.persist(p);
            return Optional.of(p);
        } else {
            return Optional.empty();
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
    public boolean findRequest(long sessionId, UUID userId) {
        String query = "SELECT COUNT(p) FROM Participation p WHERE p.session.sId = :sessionId AND p.user.uId = :userId";

        Long count = em.createQuery(query, Long.class)
                .setParameter("sessionId", sessionId)
                .setParameter("userId", userId)
                .getSingleResult();

        return count > 0;
    }

    @Override
    public Optional<Participation> findParticipation(long sessionId, UUID userId) {
        String jpql = "SELECT p FROM Participation p WHERE p.session.sId = :sessionId AND p.user.uId = :userId";

        return em.createQuery(jpql, Participation.class)
                .setParameter("sessionId", sessionId)
                .setParameter("userId", userId)
                .getResultList()
                .stream()
                .findFirst();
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
        if(s.getParticipations().contains(u)){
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
            em.remove(request);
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

        // Verificar si la relación ya existe antes de insertar
        if (!existsFriendship(userId, friendId)) {
            Query addFriendQuery1 = em.createNativeQuery(
                    "INSERT INTO friendships (user_id, friend_id) VALUES (?, ?)"
            );
            addFriendQuery1.setParameter(1, userId);
            addFriendQuery1.setParameter(2, friendId);
            addFriendQuery1.executeUpdate();
        }

        // Verificar si la relación inversa ya existe antes de insertar
        if (!existsFriendship(friendId, userId)) {
            Query addFriendQuery2 = em.createNativeQuery(
                    "INSERT INTO friendships (user_id, friend_id) VALUES (?, ?)"
            );
            addFriendQuery2.setParameter(1, friendId);
            addFriendQuery2.setParameter(2, userId);
            addFriendQuery2.executeUpdate();
        }

        em.flush();
    }

    @Override
    public void removeFriend(UUID userId, UUID friendId) {
        User receiver = em.find(User.class, userId);
        User sender = em.find(User.class, friendId);

        Query removeFriendQuery1 = em.createNativeQuery(
                "DELETE FROM friendships WHERE user_id = :userId AND friend_id = :friendId"
        );
        removeFriendQuery1.setParameter("userId", userId);
        removeFriendQuery1.setParameter("friendId", friendId);
        removeFriendQuery1.executeUpdate();


        Query removeFriendQuery2 = em.createNativeQuery(
                "DELETE FROM friendships WHERE user_id = :userId AND friend_id = :friendId"
        );
        removeFriendQuery2.setParameter("userId", friendId);
        removeFriendQuery2.setParameter("friendId", userId);
        removeFriendQuery2.executeUpdate();

        em.persist(receiver);
        em.persist(sender);
    }

    @Override
    public List<FriendRequest> getFriendRequests(UUID uId, int page, int pageSize) {
        int offset = (page - 1) * pageSize;

        // Usamos JPQL para paginar directamente sobre la entidad
        TypedQuery<FriendRequest> query = em.createQuery(
                "SELECT fr FROM FriendRequest fr WHERE fr.receiver.id = :receiverId",
                FriendRequest.class
        );
        query.setParameter("receiverId", uId);
        query.setFirstResult(offset);
        query.setMaxResults(pageSize);

        return query.getResultList();
    }


    @Override
    public List<FriendRequest> getSentFriendRequests(UUID uId, int page, int pageSize) {
        int offset = (page - 1) * pageSize;

        // Usamos JPQL para paginar directamente sobre la entidad
        TypedQuery<FriendRequest> query = em.createQuery(
                "SELECT fr FROM FriendRequest fr WHERE fr.sender.id = :senderId",
                FriendRequest.class
        );
        query.setParameter("senderId", uId);
        query.setFirstResult(offset);
        query.setMaxResults(pageSize);

        return query.getResultList();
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
        Query query = em.createNativeQuery(
                "SELECT COUNT(*) FROM friendships WHERE user_id = :userId AND friend_id = :friendId"
        );
        query.setParameter("userId", senderId);
        query.setParameter("friendId", receiverId);

        return ((Number) query.getSingleResult()).intValue() > 0;
    }

    @Override
    public List<User> getSessionInvitations(long sessionId, int page, int pageSize) {
        int offset = (page - 1) * pageSize;

        // Usamos JPQL para paginar directamente sobre la entidad
        TypedQuery<SessionInvitation> query = em.createQuery(
                "SELECT si FROM SessionInvitation si WHERE si.session.id = :sessionId",
                SessionInvitation.class
        );
        query.setParameter("sessionId", sessionId);
        query.setFirstResult(offset);
        query.setMaxResults(pageSize);

        return query.getResultList().stream()
                .map(SessionInvitation::getUser)
                .toList();
    }

    @Override
    public Optional<User> getInvitationBySessionIdAndUserId(long sessionId, UUID userId) {
        Session session = em.find(Session.class, sessionId);
        User user = em.find(User.class, userId);
        SessionInvitation s = em.find(SessionInvitation.class, new SessionInvitationId(session, user));
        return Optional.ofNullable(s != null ? s.getUser() : null);
    }


}
