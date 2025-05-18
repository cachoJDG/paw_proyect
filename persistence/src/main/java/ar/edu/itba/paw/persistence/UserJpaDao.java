package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.VerifyRequestModel;
import ar.edu.itba.paw.models.profile.ProfileFootballStats;
import ar.edu.itba.paw.models.profile.ProfileStats;
import ar.edu.itba.paw.models.profile.ProfileTennisStats;
import ar.edu.itba.paw.persistence.helper.SportsDatabaseHelper;
import ar.edu.itba.paw.persistenceinterface.UserDao;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional
public class UserJpaDao implements UserDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Optional<User> create(String mail,
                                 String password,
                                 String language,
                                 String firstName,
                                 String lastName) {

        User user = new User(mail,password,firstName,lastName,language);
        em.persist(user);
        return Optional.of(user);
    }

    @Override
    public VerifyRequestModel createVerificationRequest(UUID userId) {
        // Eliminar solicitudes previas
        em.createQuery("DELETE FROM VerifyRequestModel v WHERE v.userId = :uid")
                .setParameter("uid", userId)
                .executeUpdate();

        // Crear nueva entidad y persistirla
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(10);
        VerifyRequestModel req = new VerifyRequestModel(userId, expiresAt);
        em.persist(req);
        return req;
    }

    // todo preguntar si funciona asi o hay que meterle un select v antes del createQuery y ver si esta bien lo de la excepcion y el trycatch
    @Override
    public Optional<VerifyRequestModel> getVerificationRequest(UUID requestId) {
        try {
            VerifyRequestModel v = em.createQuery("FROM VerifyRequestModel v WHERE v.requestId = :code", VerifyRequestModel.class)
                    .setParameter("code", requestId)
                    .getSingleResult();
            return Optional.of(v);
        } catch (javax.persistence.NoResultException e) {
            return Optional.empty();
        }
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
        User user = new User(email, "", email, null, "en");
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
        int updated = em.createQuery("UPDATE User u SET u.password = :pass, u.isGuest = false WHERE u.uId = :id")
                .setParameter("pass", rawPassword)
                .setParameter("id", userId)
                .executeUpdate();
        return updated == 1;
    }

    @Override
    public boolean updateUserDetails(UUID id, String password, String firstName, String lastName) {
        int updated = em.createQuery("UPDATE User u SET u.password = :pass, u.firstName = :fn, u.lastName = :ln WHERE u.uId = :id")
                .setParameter("pass", password)
                .setParameter("fn", firstName)
                .setParameter("ln", lastName)
                .setParameter("id", id)
                .executeUpdate();
        return updated == 1;
    }

    @Override
    public boolean updateUserDetailsWithoutPassword(UUID id, String firstName, String lastName, String language) {
        int updated = em.createQuery("UPDATE User u SET u.firstName = :fn, u.lastName = :ln, u.uLanguage = :lang WHERE u.uId = :id")
                .setParameter("fn", firstName)
                .setParameter("ln", lastName)
                .setParameter("lang", language)
                .setParameter("id", id)
                .executeUpdate();
        return updated == 1;
    }

    @Override
    public boolean updatePassword(UUID id, String rawPassword) {
        int updated = em.createQuery("UPDATE User u SET u.password = :pass WHERE u.uId = :id")
                .setParameter("pass", rawPassword)
                .setParameter("id", id)
                .executeUpdate();
        return updated == 1;
    }

    @Override
    public String getLanguage(UUID id) {
        User u = em.find(User.class, id);
        return u != null ? u.getuLanguage() : null;
    }

    @Override
    public boolean deleteVerificationRequest(UUID requestId) {
        int deleted = em.createQuery(
                        "DELETE FROM VerifyRequestModel v WHERE v.requestId = :code"
                )
                .setParameter("code", requestId)
                .executeUpdate();
        return deleted > 0;
    }

    @Override
    public boolean verifyUser(UUID requestId) {
        int updated = em.createQuery(
                        "UPDATE User u SET u.isVerified = true " +
                                "WHERE u.uId = (" +
                                "SELECT v.userId FROM VerifyRequestModel v WHERE v.requestId = :code" +
                                ")"
                )
                .setParameter("code", requestId)
                .executeUpdate();
        return updated > 0;
    }

    // Todo preguntar porque es muy rara la forma de hacerlo
    @Override
    public Optional<ProfileStats> getProfileStatsByUserId(UUID id, Sports sport) {
        // 1. El nombre de la vista según el deporte
        String view = SportsDatabaseHelper.forSport(sport).getProfileStatsTableName();

        // 2. Selección explícita de columnas, en el orden que luego mapearemos
        String sql;
        if (sport == Sports.FOOTBALL) {
            sql = "SELECT total_matches, win_rate, wins, defeats, goals, assists, yellow_cards, red_cards, minutes_played " +
                    "FROM " + view + " WHERE u_id = :uid";
        } else { // TENNIS
            sql = "SELECT total_matches, win_rate, wins, defeats, aces, double_faults, total_games_won, total_games_lost, total_sets_won, total_sets_lost " +
                    "FROM " + view + " WHERE u_id = :uid";
        }

        Query q = em.createNativeQuery(sql)
                .setParameter("uid", id);

        @SuppressWarnings("unchecked")
        List<Object[]> rows = q.getResultList();
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        Object[] r = rows.get(0);

        // 3. Mapeo manual, extrayendo en el mismo orden
        int idx = 0;
        int totalMatches = ((Number) r[idx++]).intValue();
        float winRate     = ((Number) r[idx++]).floatValue();
        int wins          = ((Number) r[idx++]).intValue();
        int losses        = ((Number) r[idx++]).intValue();

        if (sport == Sports.FOOTBALL) {
            int goals         = ((Number) r[idx++]).intValue();
            int assists       = ((Number) r[idx++]).intValue();
            int yellowCards   = ((Number) r[idx++]).intValue();
            int redCards      = ((Number) r[idx++]).intValue();
            int minutesPlayed = ((Number) r[idx++]).intValue();
            ProfileFootballStats stats = new ProfileFootballStats(
                    totalMatches, winRate, wins, losses,
                    goals, assists, yellowCards, redCards, minutesPlayed
            );
            return Optional.of(stats);
        } else {
            int aces           = ((Number) r[idx++]).intValue();
            int doubleFaults   = ((Number) r[idx++]).intValue();
            int gamesWon       = ((Number) r[idx++]).intValue();
            int gamesLost      = ((Number) r[idx++]).intValue();
            int setsWon        = ((Number) r[idx++]).intValue();
            int setsLost       = ((Number) r[idx++]).intValue();
            ProfileTennisStats stats = new ProfileTennisStats(
                    totalMatches, winRate, wins, losses,
                    aces, doubleFaults, gamesWon, gamesLost, setsWon, setsLost
            );
            return Optional.of(stats);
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
        return 0;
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

}
