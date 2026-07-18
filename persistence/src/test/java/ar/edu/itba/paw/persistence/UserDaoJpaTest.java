package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.VerifyRequestModel;
import ar.edu.itba.paw.persistenceinterface.UserDao;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

import static org.junit.Assert.*;

public class UserDaoJpaTest extends AbstractJpaTest {
    @Autowired private UserDao userDao;

    @Test
    public void createPersistsAUserThatCanBeFoundByEmail() {
        User user = userDao.create("person@example.com", "encoded", "es", "First", "Last").orElseThrow();
        flushAndClear();

        User found = userDao.findByEmail("person@example.com").orElseThrow();
        assertEquals(user.getuId(), found.getuId());
        assertEquals("es", found.getuLanguage());
    }

    @Test
    public void createVerificationRequestCanBeReadAndDeleted() {
        User user = persistUser("person@example.com");
        VerifyRequestModel request = userDao.createVerificationRequest(user.getuId()).orElseThrow();
        flushAndClear();

        assertTrue(userDao.getVerificationRequest(request.getRequestId()).isPresent());
        assertTrue(userDao.deleteVerificationRequest(request.getRequestId()));
        flushAndClear();
        assertFalse(userDao.getVerificationRequest(request.getRequestId()).isPresent());
    }

    @Test
    public void registerGuestConvertsTheGuestAccountAndStoresItsPassword() {
        User guest = userDao.createInvitedUser("guest@example.com").orElseThrow();

        assertTrue(userDao.registerGuest(guest.getuId(), "new-password"));
        flushAndClear();

        User registered = userDao.findById(guest.getuId()).orElseThrow();
        assertFalse(registered.isGuest());
        assertEquals("new-password", registered.getPassword());
    }

    @Test
    public void updateUserDetailsAssociatesTheRequestedProfileImage() {
        User user = persistUser("person@example.com");
        Image image = new Image();
        image.setContent(new byte[] {1, 2});
        image.setImageType("image/png");
        em.persist(image);
        flushAndClear();

        assertTrue(userDao.updateUserDetailsWithoutPassword(user.getuId(), "New", "Name", "es", image.getImageId()));
        flushAndClear();

        User updated = userDao.findById(user.getuId()).orElseThrow();
        assertEquals("New", updated.getFirstName());
        assertEquals("Name", updated.getLastName());
        assertEquals("es", updated.getuLanguage());
        assertEquals(image.getImageId(), updated.getProfileImg().getImageId());
    }

    @Test
    public void createInvitedUserDoesNotDuplicateAnExistingEmail() {
        assertTrue(userDao.createInvitedUser("guest@example.com").isPresent());

        Optional<User> duplicate = userDao.createInvitedUser("guest@example.com");

        assertFalse(duplicate.isPresent());
    }
}
