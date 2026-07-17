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


@Repository
public class RequestDaoJpa implements RequestsDao {
    @PersistenceContext
    private EntityManager em;

    @Override
    public Participation requestJoin(Session session, User user) {
        Optional<Participation> maybeParticipation = findParticipation(session.getsId(), user.getuId());
        if(maybeParticipation.isPresent()){
            Participation p = maybeParticipation.get();
            p.setStatus(ParticipationStatus.PENDING);
            return p;
        }
        Participation request_participation = new Participation(session, user, ParticipationStatus.PENDING);
        em.persist(request_participation);
        return request_participation;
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



    private boolean removeFriendRequestFromDatabase(User sender, User receiver) {
        TypedQuery<Friendship> query = em.createQuery(
                "SELECT f FROM Friendship f WHERE f.user.uId = :senderId AND f.friend.uId = :receiverId",
                Friendship.class
        );
        query.setParameter("senderId", sender.getuId());
        query.setParameter("receiverId", receiver.getuId());
        List<Friendship> list = query.getResultList();
        if (!list.isEmpty()) {
            em.remove(list.get(0));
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
        em.flush();
    }



    @Override
    public void removeFriend(UUID userId, UUID friendId) {
        User userOne = em.find(User.class, userId);
        User userTwo = em.find(User.class, friendId);

        TypedQuery<Friendship> queryOne = em.createQuery(
                "SELECT f FROM Friendship f WHERE f.user.uId = :userId AND f.friend.uId = :friendId",
                Friendship.class
        );
        queryOne.setParameter("userId", userId);
        queryOne.setParameter("friendId", friendId);
        List<Friendship> listOne = queryOne.getResultList();

        TypedQuery<Friendship> queryTwo = em.createQuery(
                "SELECT f FROM Friendship f WHERE f.user.uId = :friendId AND f.friend.uId = :userId",
                Friendship.class
        );
        queryTwo.setParameter("userId", userId);
        queryTwo.setParameter("friendId", friendId);
        List<Friendship> listTwo = queryTwo.getResultList();

        if (listOne.isEmpty() || listTwo.isEmpty()) {
            throw new FriendshipNotFoundException(userId, friendId);
        }

        em.remove(listOne.get(0));
        em.remove(listTwo.get(0));
        em.persist(userOne);
        em.persist(userTwo);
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
