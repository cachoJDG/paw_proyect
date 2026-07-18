package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.MailService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.interfaces.exceptions.badrequest.InvalidRequestId;
import ar.edu.itba.paw.interfaces.exceptions.conflict.UserExistsException;
import ar.edu.itba.paw.interfaces.exceptions.conflict.UserIsNotGuestException;
import ar.edu.itba.paw.interfaces.exceptions.notfound.UserNotFoundException;
import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.VerifyRequestModel;
import ar.edu.itba.paw.persistenceinterface.UserDao;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class UserServiceImplTest {
    @Mock private UserDao userDao;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private SessionService sessionService;
    @Mock private MailService mailService;

    private UserServiceImpl service;

    @Before
    public void setUp() {
        service = new UserServiceImpl(userDao, passwordEncoder, sessionService, mailService);
        LocaleContextHolder.setLocale(Locale.ENGLISH);
    }

    @After
    public void resetLocale() {
        LocaleContextHolder.resetLocaleContext();
    }

    @Test
    public void createUserNormalizesTheEmailAndSendsAVerificationMail() {
        String email = "person@example.com";
        User created = user(email, false);
        UUID requestId = UUID.randomUUID();
        VerifyRequestModel request = request(created, requestId, LocalDateTime.now().plusHours(1));
        when(passwordEncoder.encode("plain-password")).thenReturn("encoded-password");
        when(userDao.findByEmail(email)).thenReturn(Optional.empty());
        when(userDao.create(email, "encoded-password", "en", "First", "Last")).thenReturn(Optional.of(created));
        when(userDao.createVerificationRequest(created.getuId())).thenReturn(Optional.of(request));

        assertSame(created, service.createUser("PERSON@EXAMPLE.COM", "plain-password", "First", "Last"));

        verify(userDao).findByEmail(email);
        verify(mailService).sendVerifyUserEmail(email, requestId, Locale.ENGLISH);
    }

    @Test(expected = UserExistsException.class)
    public void createUserRejectsAnExistingEmail() {
        when(userDao.findByEmail("person@example.com")).thenReturn(Optional.of(user("person@example.com", false)));

        service.createUser("PERSON@EXAMPLE.COM", "password", "First", "Last");
    }

    @Test(expected = InvalidRequestId.class)
    public void verifyUserDeletesExpiredVerificationRequests() {
        User user = user("person@example.com", false);
        UUID requestId = UUID.randomUUID();
        when(userDao.getVerificationRequest(requestId)).thenReturn(Optional.of(request(user, requestId, LocalDateTime.now().minusMinutes(1))));
        when(userDao.findById(user.getuId())).thenReturn(Optional.of(user));

        service.verifyUser(requestId, user.getuId());

        verify(userDao).deleteVerificationRequest(requestId);
        verify(userDao, never()).verifyUser(requestId);
    }

    @Test
    public void registerGuestUpdatesTheAccountAndJoinsTheSession() {
        User guest = user("guest@example.com", true);
        when(userDao.findById(guest.getuId())).thenReturn(Optional.of(guest));
        when(passwordEncoder.encode("password")).thenReturn("encoded");
        when(userDao.registerGuest(guest.getuId(), "encoded")).thenReturn(true);

        service.registerGuest(guest.getuId(), "password", 8L);

        verify(sessionService).joinSession(guest.getuId(), 8L);
    }

    @Test(expected = UserIsNotGuestException.class)
    public void registerGuestRejectsRegularUsers() {
        User user = user("member@example.com", false);
        when(userDao.findById(user.getuId())).thenReturn(Optional.of(user));

        service.registerGuest(user.getuId(), "password", 8L);
    }

    @Test
    public void updatePasswordWithCheckLeavesPasswordUntouchedWhenOldPasswordDoesNotMatch() {
        User user = user("person@example.com", false);
        when(userDao.findById(user.getuId())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", user.getPassword())).thenReturn(false);

        assertFalse(service.updatePasswordWithCheck(user.getuId(), "new", "wrong"));
        verify(userDao, never()).updatePassword(any(UUID.class), anyString());
    }

    @Test(expected = UserNotFoundException.class)
    public void findUserByIdSignalsANotFoundUser() {
        UUID userId = UUID.randomUUID();
        when(userDao.findById(userId)).thenReturn(Optional.empty());

        service.findUserById(userId);
    }

    @Test
    public void footballStatsAreRequestedWithTheFootballSport() {
        UUID userId = UUID.randomUUID();

        service.getFootballStatsByUserId(userId);

        verify(userDao).getProfileStatsByUserId(userId, Sports.FOOTBALL);
    }

    private static User user(String email, boolean guest) {
        User user = new User(email, "stored-password", "first", "last", "en", guest, false);
        user.setuId(UUID.randomUUID());
        return user;
    }

    private static VerifyRequestModel request(User user, UUID requestId, LocalDateTime expiration) {
        VerifyRequestModel request = new VerifyRequestModel(user, expiration);
        request.setRequestId(requestId);
        return request;
    }
}
