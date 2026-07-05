package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.exceptions.notfound.FriendshipNotFoundException;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.friends.Friendship;
import ar.edu.itba.paw.models.friends.FriendshipId;
import ar.edu.itba.paw.models.friends.FriendshipStatus;
import ar.edu.itba.paw.models.session.Participation;
import ar.edu.itba.paw.models.session.ParticipationStatus;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.persistence.query.FriendshipQueryParts;
import ar.edu.itba.paw.persistence.query.QueryParts;
import ar.edu.itba.paw.persistenceinterface.RequestsDao;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import java.util.*;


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
    public Optional<Participation> sendInvitationToSession(long sessionId, UUID userId) {
        Session session = em.find(Session.class, sessionId);
        User user = em.find(User.class, userId);
        if (session == null || user == null){
            return Optional.empty();
        }
        Participation participation = findParticipation(sessionId, userId).orElse(null);
        if (participation != null) {
            participation.setStatus(ParticipationStatus.INVITED);
            em.persist(participation);
            return Optional.of(participation);
        }
        else {
            participation = new Participation(session, user, ParticipationStatus.INVITED);
            boolean added = session.getParticipations().add(participation);
            if (added) {
                em.persist(participation);
                return Optional.of(participation);
            }
            return Optional.empty();
        }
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
    ///

    @Override
    public Friendship sendFriendRequest(UUID sender, UUID receiver) {
        User senderUser = em.find(User.class, sender);
        User receiverUser = em.find(User.class, receiver);
        Friendship fr = new Friendship(senderUser, receiverUser, FriendshipStatus.PENDING);
        em.persist(fr);
        em.persist(senderUser);
        em.persist(receiverUser);

        return fr;
    }

    @Override
    public Optional<Friendship> getFriendship(long friendshipId) {
        return Optional.ofNullable(em.find(Friendship.class, friendshipId));
    }

    @Override
    public Optional<Friendship> getFriendship(UUID userId, UUID friendId) {
        return em.createQuery(
                "SELECT fr FROM Friendship fr WHERE fr.user.id = :userId AND fr.friend.id = :friendId",
                Friendship.class)
                .setParameter("userId", userId)
                .setParameter("friendId", friendId)
                .getResultList()
                .stream()
                .findFirst();
    }

    @Override
    public void cancelFriendRequest(UUID userId, UUID friendId) {
        removeFriendRequestFromDatabase(userId, friendId);
    }

    private boolean removeFriendRequestFromDatabase(User sender, User receiver) {
        Friendship request = em.find(Friendship.class, new FriendshipId(sender, receiver));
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
    public void rejectFriendRequest(UUID senderId, UUID receiverId) {
        removeFriendRequestFromDatabase(senderId, receiverId);
    }

    //TODO MODULARIZAR (?)
    @Override
    public void acceptFriendRequest(UUID receiverId, UUID senderId) {
        User receiver = em.find(User.class, receiverId);
        User sender = em.find(User.class, senderId);
        if (!existsFriendship(senderId, receiverId)) {
            Friendship newFriendshipTwo = new Friendship(receiver,sender, FriendshipStatus.ACCEPTED);

            TypedQuery<Friendship> query = em.createQuery(
                    "SELECT fr FROM Friendship fr WHERE fr.friend.id = :receiverId and " +
                            " fr.user.id = :senderId and fr.status = :status ",
                    Friendship.class
            );
            query.setParameter("receiverId", receiverId);
            query.setParameter("senderId", senderId);
            query.setParameter("status", FriendshipStatus.PENDING);
            Friendship friendshipOne = query.getSingleResult();
            friendshipOne.setStatus(FriendshipStatus.ACCEPTED);


            em.persist(friendshipOne);
            em.persist(newFriendshipTwo);
            em.persist(sender);
            em.persist(receiver);
        }

//        removeFriendRequestFromDatabase(sender, receiver);
//
//        // Verificar si la relación ya existe antes de insertar
//        if (!existsFriendship(userId, friendId)) {
//            Query addFriendQuery1 = em.createNativeQuery(
//                    "INSERT INTO friendships (user_id, friend_id) VALUES (?, ?)"
//            );
//            addFriendQuery1.setParameter(1, userId);
//            addFriendQuery1.setParameter(2, friendId);
//            addFriendQuery1.executeUpdate();
//        }
//
//        // Verificar si la relación inversa ya existe antes de insertar
//        if (!existsFriendship(friendId, userId)) {
//            Query addFriendQuery2 = em.createNativeQuery(
//                    "INSERT INTO friendships (user_id, friend_id) VALUES (?, ?)"
//            );
//            addFriendQuery2.setParameter(1, friendId);
//            addFriendQuery2.setParameter(2, userId);
//            addFriendQuery2.executeUpdate();
//        }

        em.flush();
    }



    @Override
    public void removeFriend(UUID userId, UUID friendId) {
        User userOne = em.find(User.class, userId);
        User userTwo = em.find(User.class, friendId);

        Friendship friendshipOne = em.find(Friendship.class, new FriendshipId(userOne,userTwo));
        Friendship friendshipTwo = em.find(Friendship.class, new FriendshipId(userTwo,userOne));

        if(friendshipOne == null){
            throw new FriendshipNotFoundException(userId,friendId);
        }
        if(friendshipTwo == null){
            throw new FriendshipNotFoundException(userId,friendId);
        }
        em.remove(friendshipOne);
        em.remove(friendshipTwo);
        em.persist(userOne);
        em.persist(userTwo);

    }

    @Override
    public List<Friendship> getFriendRequests(UUID receiverId, int page, int pageSize) {
        int offset = (page - 1) * pageSize;

        // Usamos JPQL para paginar directamente sobre la entidad
        TypedQuery<Friendship> query = em.createQuery(
                "SELECT fr FROM Friendship fr WHERE fr.friend.id = :receiverId",
                Friendship.class
        );
        query.setParameter("receiverId", receiverId);
        query.setFirstResult(offset);
        query.setMaxResults(pageSize);

        return query.getResultList();
    }


    @Override
    public List<Friendship> getSentFriendRequests(UUID uId, int page, int pageSize) {
        int offset = (page - 1) * pageSize;

        // Usamos JPQL para paginar directamente sobre la entidad
        TypedQuery<Friendship> query = em.createQuery(
                "SELECT fr FROM Friendship fr WHERE fr.user.id = :senderId",
                Friendship.class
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
        Query query = em.createNativeQuery(
                "SELECT COUNT(*) FROM friendships WHERE user_id = :userId" +
                        " AND friend_id = :friendId AND status = :pendingStatus"
        );
        query.setParameter("userId", senderId);
        query.setParameter("friendId", receiverId);
        query.setParameter("pendingStatus", FriendshipStatus.PENDING.name());
        return ((Number) query.getSingleResult()).intValue() > 0;
    }

    @Override
    public boolean existsFriendship(UUID senderId, UUID receiverId) {
        Query query = em.createNativeQuery(
                "SELECT COUNT(*) FROM friendships WHERE user_id = :userId" +
                        " AND friend_id = :friendId AND status = :acceptedStatus"
        );
        query.setParameter("userId", senderId);
        query.setParameter("friendId", receiverId);
        query.setParameter("acceptedStatus", FriendshipStatus.ACCEPTED.name());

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

    @Override
    public PaginatedResult<Friendship> getFriendships(FriendshipStatus status,Long id, UUID sentBy, UUID sentTo, String sentByMail, String sentToMail, int page, int pageSize) {
        int currentPage = Math.max(page, 1);
        int offset      = (currentPage - 1) * pageSize;

        QueryParts queryParts = new FriendshipQueryParts(status,id, sentBy,sentTo,sentByMail,sentToMail);

        String countSql = "select count(f.id) from friendships f " +
                queryParts.getJoins() + queryParts.getWhere();

        Query countQuery = em.createNativeQuery(countSql);
        queryParts.applyParameters(countQuery, queryParts.getParameters());

        int totalCount = ((Number) countQuery.getSingleResult()).intValue();



        int totalPages = (int) Math.ceil((double) totalCount / pageSize);

        if (totalCount == 0) {
            return new PaginatedResult<>(Collections.emptyList(), 0, totalPages, pageSize, 1);
        }

        // ---------------------------------------------------------
        // Obtener los IDs paginados con los mismos filtros (en la página solicitada)
        // ---------------------------------------------------------
        String idsSql = "select f.id from friendships f " +
                queryParts.getJoins() + queryParts.getWhere() +
                " LIMIT ? OFFSET ?";

        Query idQuery = em.createNativeQuery(idsSql);
        queryParts.applyParameters(idQuery, queryParts.getParameters());

        idQuery.setParameter(queryParts.getParameters().size() + 1, pageSize);
        idQuery.setParameter(queryParts.getParameters().size() + 2, offset);


        @SuppressWarnings("unchecked")
        List<Number> rawResults = idQuery.getResultList();

        List<Long> ids = rawResults.stream()
                .map(Number::longValue)
                .toList();

        List<Friendship> friendships = new ArrayList<>();
        if (!ids.isEmpty()) {
            TypedQuery<Friendship> friendshipQ = em.createQuery(
                    "FROM Friendship f WHERE f.id IN :ids", Friendship.class);
            friendshipQ.setParameter("ids", ids);
            friendships = friendshipQ.getResultList();
        }


        return new PaginatedResult<>(friendships,totalPages,pageSize,page,currentPage);




    }


}
