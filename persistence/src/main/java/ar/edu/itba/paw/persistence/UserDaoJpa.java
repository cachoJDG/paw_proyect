package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.VerifyRequestModel;
import ar.edu.itba.paw.models.profile.ProfileFootballStats;
import ar.edu.itba.paw.models.profile.ProfileStats;
import ar.edu.itba.paw.models.profile.ProfileTennisStats;
//import ar.edu.itba.paw.persistence.helper.SportsDatabaseHelper;
import ar.edu.itba.paw.persistenceinterface.UserDao;
import org.springframework.stereotype.Repository;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public class UserDaoJpa implements UserDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Optional<User> create(String mail, String password, String language,
                                 String firstName,
                                 String lastName) {

        User user = new User(mail,password,firstName,lastName,language,false,false);
        em.persist(user);
        return Optional.of(user);
    }

    @Override
    public VerifyRequestModel createVerificationRequest(UUID userId) {
        // Eliminar solicitudes previas
        em.createQuery("DELETE FROM VerifyRequestModel v WHERE v.user.uId = :uid")
                .setParameter("uid", userId)
                .executeUpdate();

        // Crear nueva entidad y persistirla
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(10);
        VerifyRequestModel req = new VerifyRequestModel(em.find(User.class,userId), expiresAt);
        em.persist(req);
        return req;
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


    @Override
    public boolean deleteVerificationRequest(UUID requestId) {
        VerifyRequestModel req = em.find(VerifyRequestModel.class, requestId);
        if (req == null) {
            return false;
        }
        em.remove(req);
        return true;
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

//    // Todo preguntar porque es muy rara la forma de hacerlo
//    @Override
//    public Optional<ProfileStats> getProfileStatsByUserId(UUID id, Sports sport) {
////        String view = SportsDatabaseHelper.forSport(sport).getProfileStatsTableName();
//
//        String sql;
//        if (sport == Sports.FOOTBALL) {
//            sql = "SELECT total_matches, win_rate, wins, defeats, goals, assists, yellow_cards, red_cards, minutes_played " +
//                    "FROM " + "user_futbol_stats" + " WHERE u_id = :uid";
//        } else { // TENNIS
//            sql = "SELECT total_matches, win_rate, wins, defeats, aces, double_faults, total_games_won, total_games_lost, total_sets_won, total_sets_lost " +
//                    "FROM " + "user_tennis_stats" + " WHERE u_id = :uid";
//        }
//
//        Query q = em.createNativeQuery(sql)
//                .setParameter("uid", id);
//
//        @SuppressWarnings("unchecked")
//        List<Object[]> rows = q.getResultList();
//        if (rows.isEmpty()) {
//            return Optional.empty();
//        }
//        Object[] r = rows.get(0);
//
//        int idx = 0;
//        int totalMatches = ((Number) r[idx++]).intValue();
//        float winRate     = ((Number) r[idx++]).floatValue();
//        int wins          = ((Number) r[idx++]).intValue();
//        int losses        = ((Number) r[idx++]).intValue();
//
//        if (sport == Sports.FOOTBALL) {
//            int goals         = ((Number) r[idx++]).intValue();
//            int assists       = ((Number) r[idx++]).intValue();
//            int yellowCards   = ((Number) r[idx++]).intValue();
//            int redCards      = ((Number) r[idx++]).intValue();
//            int minutesPlayed = ((Number) r[idx++]).intValue();
//            ProfileFootballStats stats = new ProfileFootballStats(
//                    totalMatches, winRate, wins, losses,
//                    goals, assists, yellowCards, redCards, minutesPlayed
//            );
//            return Optional.of(stats);
//        } else {
//            int aces           = ((Number) r[idx++]).intValue();
//            int doubleFaults   = ((Number) r[idx++]).intValue();
//            int gamesWon       = ((Number) r[idx++]).intValue();
//            int gamesLost      = ((Number) r[idx++]).intValue();
//            int setsWon        = ((Number) r[idx++]).intValue();
//            int setsLost       = ((Number) r[idx++]).intValue();
//            ProfileTennisStats stats = new ProfileTennisStats(
//                    totalMatches, winRate, wins, losses,
//                    aces, doubleFaults, gamesWon, gamesLost, setsWon, setsLost
//            );
//            return Optional.of(stats);
//        }
//    }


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

    // TODO preguntar como hacer con el e.uid y los COUNT
//    @Override
//    public int getNumberOfEventsJoined(UUID id) {
//        Long tennisCount = em.createQuery("SELECT COUNT(e) FROM TennisEventStat e WHERE e.uId = :uid", Long.class)
//                .setParameter("uid", id)
//                .getSingleResult();
//        Long futbolCount = em.createQuery("SELECT COUNT(e) FROM FootballEventStat e WHERE e.uid = :uid", Long.class)
//                .setParameter("uid", id)
//                .getSingleResult();
//        return tennisCount.intValue() + futbolCount.intValue();
//    }

    @Override
    public List<VerifyRequestModel> getAllMailRequests() {
        TypedQuery<VerifyRequestModel> q = em.createQuery("FROM VerifyRequestModel v", VerifyRequestModel.class);
        return q.getResultList();
    }

    /* Acá comienza la magia de la paginación de SALINI */

    @Override
    public List<User> getFriends(UUID id, int page, int pageSize) {
        int startIndex = (page - 1) * pageSize;

        // Consulta nativa para obtener IDs de amigos paginados
        String sql = "SELECT u.* FROM user_accounts u " +
                "JOIN friendships f ON u.u_id = f.friend_id " +
                "WHERE f.user_id = :userId " +
                "LIMIT :pageSize OFFSET :startIndex";

        Query query = em.createNativeQuery(sql, User.class);
        query.setParameter("userId", id);
        query.setParameter("pageSize", pageSize);
        query.setParameter("startIndex", startIndex);

        @SuppressWarnings("unchecked")
        List<User> friends = query.getResultList();

        return friends;
    }

}
