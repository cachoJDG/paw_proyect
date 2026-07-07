package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.PaginatedResult;
import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.VerifyRequestModel;
import ar.edu.itba.paw.models.profile.ProfileStats;
//import ar.edu.itba.paw.persistence.helper.SportsDatabaseHelper;
import ar.edu.itba.paw.persistence.query.QueryParts;
import ar.edu.itba.paw.persistence.query.UserQueryParts;
import ar.edu.itba.paw.persistenceinterface.UserDao;
import org.springframework.stereotype.Repository;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.*;

@Repository
public class UserDaoJpa implements UserDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public PaginatedResult<User> findUsers(
            String firstName,
            String lastName,
            String mail,
            UUID userId,
            Long joinedInSessionId,
            UUID friendsWithUserId,
            UUID friendRequestSentByUserId,
            UUID friendRequestReceivedByUserId,
            Long eventId,
            int page, int pageSize) {


        int currentPage = Math.max(page, 1);
        int offset      = (currentPage - 1) * pageSize;

        QueryParts queryParts = new UserQueryParts(firstName, lastName, mail, userId,
                joinedInSessionId, friendsWithUserId, friendRequestSentByUserId,
                friendRequestReceivedByUserId,eventId);


        String countSql = "select count(distinct user_accounts.u_id) from user_accounts " +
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
        String idsSql = "select distinct CAST(user_accounts.u_id AS text) from user_accounts " +
                queryParts.getJoins() + queryParts.getWhere() +
                " LIMIT ? OFFSET ?";

        Query idQuery = em.createNativeQuery(idsSql);
        queryParts.applyParameters(idQuery, queryParts.getParameters());

        idQuery.setParameter(queryParts.getParameters().size() + 1, pageSize);
        idQuery.setParameter(queryParts.getParameters().size() + 2, offset);


        @SuppressWarnings("unchecked")
        List<String> rawResults = idQuery.getResultList();

        List<UUID> ids = rawResults.stream()
                .map(UUID::fromString)
                .toList();


        List<User> users = new ArrayList<>();
        if (!ids.isEmpty()) {
            TypedQuery<User> userQ = em.createQuery(
                    "FROM User u WHERE u.uId IN :ids", User.class);
            userQ.setParameter("ids", ids);
            users = userQ.getResultList();
        }


        return new PaginatedResult<>(users,totalPages,pageSize,page,currentPage);
    }

    @Override
    public Optional<User> create(String mail, String password, String language,
                                 String firstName,
                                 String lastName) {

        User user = new User(mail,password,firstName,lastName,language,false,false);
        em.persist(user);
        return Optional.of(user);
    }

    @Override
    public Optional<VerifyRequestModel> createVerificationRequest(UUID userId) {
        // 1) Borro anteriores
        em.createQuery("DELETE FROM VerifyRequestModel v WHERE v.user.uId = :uid")
                .setParameter("uid", userId)
                .executeUpdate();

        // 2) Creo el proxy user sin cargar sus stats
        User userProxy = em.getReference(User.class, userId);

        // 3) Persisto sólo la VerifyRequestModel
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(10);
        VerifyRequestModel req = new VerifyRequestModel(userProxy, expiresAt);
        em.persist(req);
        return Optional.of(req);
    }

    @Override
    public Optional<VerifyRequestModel> getVerificationRequest(UUID requestId) {
        VerifyRequestModel req = em.find(VerifyRequestModel.class, requestId);
        return Optional.ofNullable(req);
    }


    @Override
    public Optional<User> findByEmail(String email) {
        final TypedQuery<User> q = em.createQuery("FROM User u WHERE u.mail = :mail", User.class);
        q.setParameter("mail", email);
//        User r = em.find(User.class, email);
        return q.getResultList().stream().findFirst();
    }

    @Override
    public Optional<User> createInvitedUser(String email) {
        if (findByEmail(email).isPresent()) {
            return Optional.empty();
        }
        // Fix the parameter order to match the constructor
        User user = new User(email, "", "", null, "en",true,true);
        em.persist(user);
        return Optional.of(user);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return Optional.ofNullable(em.find(User.class, id));
    }

    @Override
    public Optional<User> findGuestByMail(String mail) {
        final TypedQuery<User> q = em.createQuery("FROM User u WHERE u.mail = :mail AND u.isGuest = true", User.class);
        q.setParameter("mail", mail);
        return q.getResultList().stream().findFirst();
    }

    @Override
    public boolean registerGuest(UUID userId, String rawPassword) {
        User user = em.find(User.class, userId);
        if (user == null) {
            return false;
        }
        user.setPassword(rawPassword);
        user.setGuest(false);
        return true;
    }

    @Override
    public boolean updateUserDetails(UUID id, String password, String firstName, String lastName, String language) {
        User user = em.find(User.class, id);
        if (user == null) {
            return false;
        }
        user.setPassword(password);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setuLanguage(language);
        return true;
    }

    @Override
    public boolean updateUserDetailsWithoutPassword(UUID id, String firstName, String lastName, String language, Long imageId) {
        User user = em.find(User.class, id);
        if (user == null) {
            return false;
        }
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setuLanguage(language);
        if (imageId != null) {
            Image image = em.find(Image.class, imageId);
            user.setProfileImg(image);
        }
        return true;
    }

    @Override
    public boolean updatePassword(UUID id, String rawPassword) {
        User user = em.find(User.class, id);
        if (user == null) {
            return false;
        }
        user.setPassword(rawPassword);
        return true;
    }

    @Override
    public String getLanguage(UUID id) {
        User u = em.find(User.class, id);
        return u != null ? u.getuLanguage() : null;
    }

    @Override
    public String getFirstName(UUID id) {
        User u = em.find(User.class, id);
        return u != null ? u.getFirstName() : null;
    }

    // Todo preguntar si esta bien esta forma de hacer las cosas
//    @Override
//    public boolean deleteVerificationRequest(UUID requestId) {
//        VerifyRequestModel req = em.find(VerifyRequestModel.class, requestId);
//        if (req == null) {
//            return false;
//        }
//        em.remove(req);
//        return true;
//    }

    @Override
    public boolean deleteVerificationRequest(UUID requestId) {
        int deleted = em.createQuery(
                        "DELETE FROM VerifyRequestModel v WHERE v.requestId = :rid")
                .setParameter("rid", requestId)
                .executeUpdate();
        return deleted > 0;
    }


    @Override
    public boolean verifyUser(UUID requestId) {
        Optional<VerifyRequestModel> maybeReq = getVerificationRequest(requestId);
        if (maybeReq.isEmpty()) {
            return false;
        }
        User user = maybeReq.get().getUser();
        if (user == null) {
            return false;
        }
        user.setVerified(true);
        return true;
    }

    // TOdo Preguntar si es mejor asi con otro llamado a funcion
//    @Override
//    public boolean verifyUser(UUID requestId) {
//        return getVerificationRequest(requestId)
//                .map(req -> {
//                    int updated = em.createQuery(
//                                    "UPDATE User u SET u.isVerified = true WHERE u.uId = :id"
//                            )
//                            .setParameter("id", req.getUserId())
//                            .executeUpdate();
//                    return updated > 0;
//                })
//                .orElse(false);
//    }

    @Override
    public Optional<ProfileStats> getProfileStatsByUserId(UUID id, Sports sport) {
        User u = em.find(User.class, id);
        if(sport == Sports.FOOTBALL){
            return Optional.ofNullable(u.getFootballStats());
        }
        else {
            return Optional.ofNullable(u.getTennisStats());
        }
    }


    @Override
    public int getNumberOfSessionsJoined(UUID id) {
        Long count = em.createQuery(
                        "SELECT COUNT(s) FROM Session s JOIN s.participations p WHERE p.uId = :uid", Long.class
                )
                .setParameter("uid", id)
                .getSingleResult();
        return count.intValue();
    }

    @Override
    public int getNumberOfEventsJoined(UUID id) {
            Long count = em.createQuery(
                            "SELECT COUNT(e) FROM EventStat e WHERE e.user.uId = :uid", Long.class)
                    .setParameter("uid", id)
                    .getSingleResult();
            return count.intValue();
    }

    @Override
    public List<VerifyRequestModel> getAllMailRequests() {
        TypedQuery<VerifyRequestModel> q = em.createQuery("FROM VerifyRequestModel v", VerifyRequestModel.class);
        return q.getResultList();
    }

    /* Acá comienza la magia de la paginación de SALINI */

    @Override
    public List<User> getFriends(UUID userId, int page, int pageSize) {
        int offset = (page - 1) * pageSize;

        String idSql =
                "SELECT CAST(f.friend_id AS text) AS fid " +
                        "FROM friendships f " +
                        "WHERE f.user_id = :userId " +
                        "LIMIT :limit OFFSET :offset";
        Query idQ = em.createNativeQuery(idSql);
        idQ.setParameter("userId", userId);
        idQ.setParameter("limit", pageSize);
        idQ.setParameter("offset", offset);

        @SuppressWarnings("unchecked")
        List<String> idsText = idQ.getResultList();
        if (idsText.isEmpty()) {
            return List.of();
        }

        List<UUID> friendIds = idsText.stream()
                .map(UUID::fromString)
                .toList();

        // 2) Cargar entidades User con JPQL
        List<User> users = em.createQuery(
                        "SELECT u FROM User u WHERE u.id IN :ids", User.class)
                .setParameter("ids", friendIds)
                .getResultList();

        return users;
    }

    @Override
    public List<User> getFriendsInSession(UUID userId, long sessionId, int page, int pageSize) {
        int offset = (page - 1) * pageSize;

        // Using native SQL to get friends who are also in the session
        Query query = em.createNativeQuery(
                "SELECT DISTINCT u.* FROM user_accounts u " +
                        "JOIN friendships f ON u.u_id = f.friend_id " +
                        "JOIN users_per_session ups ON u.u_id = ups.u_id " +
                        "WHERE f.user_id = :userId AND ups.s_id = :sessionId " +
                        "ORDER BY u.mail " +
                        "LIMIT :pageSize OFFSET :offset",
                User.class
        );

        query.setParameter("userId", userId);
        query.setParameter("sessionId", sessionId);
        query.setParameter("pageSize", pageSize);
        query.setParameter("offset", offset);

        return query.getResultList();
    }







}
