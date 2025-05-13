package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.VerifyRequestModel;
import ar.edu.itba.paw.models.profile.ProfileStats;
import ar.edu.itba.paw.persistenceinterface.UserDao;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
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

        User user = new User(
                mail,
                password,
                firstName,
                lastName,
                language
        );

        em.persist(user);

        return Optional.of(user);
    }

    @Override
    public VerifyRequestModel createVerificationRequest(UUID userId) {
        return null;
    }

    @Override
    public Optional<VerifyRequestModel> getVerificationRequest(UUID requestId) {
        return Optional.empty();
    }

    @Override
    public void deleteVerificationRequest(UUID requestId) {

    }

    @Override
    public void verifyUser(UUID requestId) {

    }

    @Override
    public Optional<User> findByEmail(String email) {
        return Optional.empty();
    }

    @Override
    public Optional<User> createInvitedUser(String email) {
        return Optional.empty();
    }

    @Override
    public Optional<User> findById(UUID id) {
        return Optional.ofNullable(em.find(User.class, id));
    }

    @Override
    public Optional<User> findByUsername(String mail) {
        final TypedQuery<User> query = em.createQuery("FROM User u WHERE u.mail = :mail", User.class);
        query.setParameter("mail", mail);
        return query.getResultList().stream().findFirst();
    }

    @Override
    public Optional<User> findGuestByMail(String mail) {
        return Optional.empty();
    }

    @Override
    public boolean registerGuest(UUID userId, String rawPassword) {
        return false;
    }

    @Override
    public boolean updateUserDetails(UUID id, String encode, String firstName, String lastName) {
        return false;
    }

    @Override
    public boolean updateUserDetailsWithoutPassword(UUID id, String firstName, String lastName, String language) {
        return false;
    }

    @Override
    public boolean updatePassword(UUID id, String encode) {
        return false;
    }

    @Override
    public String getLanguage(UUID id) {
        return "";
    }

    @Override
    public Optional<ProfileStats> getProfileStatsByUserId(UUID id, Sports sport) {
        return Optional.empty();
    }

    @Override
    public int getNumberOfSessionsJoined(UUID id) {
        return 0;
    }

    @Override
    public int getNumberOfEventsJoined(UUID id) {
        return 0;
    }

    @Override
    public List<VerifyRequestModel> getAllMailRequests() {
        return List.of();
    }

}
