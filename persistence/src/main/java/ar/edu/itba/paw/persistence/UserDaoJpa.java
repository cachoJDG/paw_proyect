package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.PaginatedResult;
import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.VerifyRequestModel;
import ar.edu.itba.paw.models.profile.ProfileFootballStats;
import ar.edu.itba.paw.models.profile.ProfileStats;
import ar.edu.itba.paw.models.profile.ProfileTennisStats;
//import ar.edu.itba.paw.persistence.helper.SportsDatabaseHelper;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.persistenceinterface.UserDao;
import org.springframework.stereotype.Repository;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Repository
public class UserDaoJpa implements UserDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public PaginatedResult<User> findUsers(int page, int pageSize) {
        PaginatedResult<User> result;

        int currentPage = Math.max(page, 1);
        int offset      = (currentPage - 1) * pageSize;

        // 1) Construir SQL nativo para obtener sólo los IDs paginados
        StringBuilder idSql = new StringBuilder(
                "SELECT select * from user_accounts ");

        List<Object> params = new ArrayList<>();
        //TODO params

        idSql.append("LIMIT ? OFFSET ?");
        params.add(pageSize);
        params.add(offset);

        Query idQuery = em.createNativeQuery(idSql.toString());
        for (int i = 0; i < params.size(); i++) {
           idQuery.setParameter(i + 1, params.get(i));
        }


        @SuppressWarnings("unchecked")
        List<Object[]> rawResults = idQuery.getResultList();

        List<Long> ids = rawResults.stream()
                .map(row -> ((Number) row[0]).longValue())
                .toList();

        TypedQuery<User> userQ = em.createQuery(
                "FROM User u WHERE u.uId IN :ids", User.class);
        userQ.setParameter("ids", ids);
        List<User> users = userQ.getResultList();


        StringBuilder countQuery = new StringBuilder("SELECT COUNT(*) FROM user_accounts ");
        params.clear();

        //TODO params for count

        TypedQuery<Long> q = em.createQuery(countQuery.toString(), Long.class);
        for (int i = 0; i < params.size(); i++) {
            idQuery.setParameter(i + 1, params.get(i));
        }
        int resultsCount = q.getSingleResult().intValue();
        int totalPages = (int) Math.ceil((double) resultsCount / pageSize);

        if (users.isEmpty()) {
            return new PaginatedResult<>(Collections.emptyList(),totalPages,pageSize,page,1);
        }
        return new PaginatedResult<>(users,totalPages,pageSize,page,1);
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
        User user = new User(email, "", "en", null, "en",true,true);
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
    public boolean updateUserDetails(UUID id, String password, String firstName, String lastName) {
        User user = em.find(User.class, id);
        if (user == null) {
            return false;
        }
        user.setPassword(password);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        return true;
    }

    @Override
    public boolean updateUserDetailsWithoutPassword(UUID id, String firstName, String lastName, String language) {
        User user = em.find(User.class, id);
        if (user == null) {
            return false;
        }
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setuLanguage(language);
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
                        "SELECT COUNT(s) FROM Session s JOIN s.participants p WHERE p.uId = :uid", Long.class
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
