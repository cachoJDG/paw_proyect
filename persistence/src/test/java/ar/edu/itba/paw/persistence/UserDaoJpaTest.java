package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.VerifyRequestModel;
import ar.edu.itba.paw.persistenceinterface.UserDao;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.Assert.*;

public class UserDaoJpaTest extends AbstractJpaTest {

    @Autowired
    private UserDao userDao;

    @Test
    public void testCreate() {
        // Act
        User user = userDao.create("person@example.com", "encoded", "es", "First", "Last").orElseThrow();
        flushAndClear();

        // Assert: Verify directly against the database context
        User found = em.find(User.class, user.getuId());
        assertNotNull(found);
        assertEquals("person@example.com", found.getMail());
        assertEquals("es", found.getuLanguage());
        assertEquals("First", found.getFirstName());
        assertEquals("Last", found.getLastName());
    }

    @Test
    public void testFindByEmail() {
        // Arrange
        User user = persistUser("person@example.com");
        flushAndClear();

        // Act
        Optional<User> found = userDao.findByEmail("person@example.com");

        // Assert
        assertTrue(found.isPresent());
        assertEquals(user.getuId(), found.get().getuId());
    }

    @Test
    public void testCreateVerificationRequest() {
        // Arrange
        User user = persistUser("person@example.com");
        flushAndClear();

        // Act
        VerifyRequestModel request = userDao.createVerificationRequest(user.getuId()).orElseThrow();
        flushAndClear();

        // Assert
        VerifyRequestModel found = em.find(VerifyRequestModel.class, request.getRequestId());
        assertNotNull(found);
        assertEquals(user.getuId(), found.getUser().getuId());
    }

    @Test
    public void testGetVerificationRequest() {
        // Arrange
        User user = persistUser("person@example.com");
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(10);
        VerifyRequestModel request = new VerifyRequestModel(user, expiresAt);
        em.persist(request);
        flushAndClear();

        // Act
        Optional<VerifyRequestModel> found = userDao.getVerificationRequest(request.getRequestId());

        // Assert
        assertTrue(found.isPresent());
        assertEquals(request.getRequestId(), found.get().getRequestId());
    }

    @Test
    public void testDeleteVerificationRequest() {
        // Arrange
        User user = persistUser("person@example.com");
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(10);
        VerifyRequestModel request = new VerifyRequestModel(user, expiresAt);
        em.persist(request);
        flushAndClear();

        // Act
        boolean deleted = userDao.deleteVerificationRequest(request.getRequestId());
        flushAndClear();

        // Assert
        assertTrue(deleted);
        VerifyRequestModel found = em.find(VerifyRequestModel.class, request.getRequestId());
        assertNull(found); // Should no longer exist in the DB
    }

    @Test
    public void testCreateInvitedUser() {
        // Act
        User guest = userDao.createInvitedUser("guest@example.com").orElseThrow();
        flushAndClear();

        // Assert
        User found = em.find(User.class, guest.getuId());
        assertNotNull(found);
        assertEquals("guest@example.com", found.getMail());
        assertTrue(found.isGuest());
    }

    @Test
    public void testCreateInvitedUserDoesNotDuplicateAnExistingEmail() {
        // Arrange
        persistUser("guest@example.com");
        flushAndClear();

        // Act
        Optional<User> duplicate = userDao.createInvitedUser("guest@example.com");

        // Assert
        assertFalse(duplicate.isPresent());
    }

    @Test
    public void testRegisterGuest() {
        // Arrange
        User guest = new User("guest@example.com", "", "", null, "en",true,true);
        em.persist(guest);
        flushAndClear();

        // Act
        boolean success = userDao.registerGuest(guest.getuId(), "new-password");
        flushAndClear();

        // Assert
        assertTrue(success);
        User registered = em.find(User.class, guest.getuId());
        assertFalse(registered.isGuest());
        assertEquals("new-password", registered.getPassword());
    }

    @Test
    public void testUpdateUserDetailsWithoutPassword() {
        // Arrange
        User user = persistUser("person@example.com");
        Image image = new Image();
        image.setContent(new byte[] {1, 2});
        image.setImageType("image/png");
        em.persist(image);
        flushAndClear();

        // Act
        boolean success = userDao.updateUserDetailsWithoutPassword(user.getuId(), "New", "Name", "es", image.getImageId());
        flushAndClear();

        // Assert
        assertTrue(success);
        User updated = em.find(User.class, user.getuId());
        assertEquals("New", updated.getFirstName());
        assertEquals("Name", updated.getLastName());
        assertEquals("es", updated.getuLanguage());
        assertNotNull(updated.getProfileImg());
        assertEquals(image.getImageId(), updated.getProfileImg().getImageId());
    }
}