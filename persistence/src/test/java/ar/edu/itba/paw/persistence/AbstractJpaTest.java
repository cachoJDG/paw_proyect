package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Location;
import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.event.Events;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.persistence.config.TestConfig;
import org.junit.runner.RunWith;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Transactional
@Rollback
public abstract class AbstractJpaTest {
    @PersistenceContext
    protected EntityManager em;

    protected User persistUser(String email) {
        User user = new User(email, "password", "first", "last", "en", false, true);
        user.setuId(UUID.randomUUID());
        em.persist(user);
        return user;
    }

    protected Session persistSession(User creator, Sports sport) {
        Session session = new Session(sport, creator, "description", Location.PALERMO, LocalDate.now(), 8, "group", false);
        em.persist(session);
        return session;
    }

    protected Events persistEvent(Session session, boolean finished) {
        Events event = new Events(session, LocalDateTime.now().plusHours(1), "court", 4, 0, finished, false, false);
        em.persist(event);
        return event;
    }

    protected void flushAndClear() {
        em.flush();
        em.clear();
    }
}
