//package ar.edu.itba.paw.persistence;
//
//import ar.edu.itba.paw.models.User;
//import ar.edu.itba.paw.models.session.Session;
//import ar.edu.itba.paw.persistence.config.TestConfig;
//import ar.edu.itba.paw.persistenceinterface.RequestsDao;
//import org.junit.Before;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.test.annotation.Rollback;
//import org.springframework.test.context.ContextConfiguration;
//import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
//import org.springframework.test.jdbc.JdbcTestUtils;
//import org.springframework.transaction.annotation.Transactional;
//
//import javax.persistence.EntityManager;
//import javax.persistence.PersistenceContext;
//import javax.sql.DataSource;
//import java.sql.Timestamp;
//import java.util.List;
//import java.util.Optional;
//import java.util.UUID;
//
//import static org.junit.Assert.*;
//
//@RunWith(SpringJUnit4ClassRunner.class)
//@ContextConfiguration(classes = TestConfig.class)
//@Transactional
//@Rollback
//public class RequestDaoJpaTest {
//
//    private static final long SESSION_ID           = 1L;
//    private static final UUID USER_ID              = UUID.fromString("00000000-0000-0000-0000-000000000003");
//    private static final String USER_MAIL          = "testrequest@example.com";
//    private static final String USER_LANGUAGE      = "en";
//
//    private static final UUID SEEDED_USER_ID       = UUID.fromString("00000000-0000-0000-0000-000000000001");
//    private static final UUID SEEDED_GUEST_ID      = UUID.fromString("00000000-0000-0000-0000-000000000002");
//
//    @Autowired
//    private DataSource ds;
//
//    @Autowired
//    private RequestsDao requestsDao;
//
//    @PersistenceContext
//    private EntityManager em;
//
//    private JdbcTemplate jdbc;
//
//    @Before
//    public void setUp() {
//        jdbc = new JdbcTemplate(ds);
//
//        // Limpiar todas las tablas relevantes
//        JdbcTestUtils.deleteFromTables(jdbc,
//                "session_requests",
//                "session_invitations",
//                "friendships",
//                "friend_requests",
//                "sport_session",
//                "user_accounts"
//        );
//
//        // 1) Persistir el usuario principal (para join requests & invitations)
//        User principal = new User(USER_ID);
//        principal.setuId(USER_ID);
//        principal.setMail(USER_MAIL);
//        principal.setPassword("");
//        principal.setFirstName("");
//        principal.setLastName("");
//        principal.setuLanguage(USER_LANGUAGE);
//        principal.setGuest(false);
//        principal.setVerified(true);
//        em.persist(principal);
//
//        // 2) Persistir dos usuarios para testing de friend requests
//        User u1 = new User(SEEDED_USER_ID);
//        u1.setuId(SEEDED_USER_ID);
//        u1.setMail("seed1@example.com");
//        u1.setPassword("");
//        u1.setFirstName("Seed");
//        u1.setLastName("One");
//        u1.setuLanguage("en");
//        u1.setGuest(false);
//        u1.setVerified(true);
//        em.persist(u1);
//
//        User u2 = new User(SEEDED_GUEST_ID);
//        u2.setuId(SEEDED_GUEST_ID);
//        u2.setMail("seed2@example.com");
//        u2.setPassword("");
//        u2.setFirstName("Seed");
//        u2.setLastName("Two");
//        u2.setuLanguage("en");
//        u2.setGuest(false);
//        u2.setVerified(true);
//        em.persist(u2);
//
//        em.flush();
//
//        // 3) Sembrar la sesión con JDBC
//        jdbc.update(
//                "INSERT INTO sport_session (s_id, sport, creator_id, description, max_participants, date_created, group_name, is_private, location) " +
//                        "VALUES (?, ?, ?, ?, ?, CURRENT_DATE, ?, FALSE, ?)",
//                SESSION_ID,
//                "FOOTBALL",
//                USER_ID,
//                "Seeded session",
//                20,
//                "SeedGroup",
//                "SeedLocation"
//        );
//    }
//
//    @Test
//    public void testRequestJoin() {
//        Session session = em.find(Session.class, SESSION_ID);
//        User u = em.find(User.class, USER_ID);
//        requestsDao.requestJoin(session,u);
//        em.flush();  // forzar que JPA escriba en la base antes de chequear
//
//        int count = JdbcTestUtils.countRowsInTableWhere(
//                jdbc,
//                "session_requests",
//                "s_id = " + SESSION_ID + " AND u_id = '" + USER_ID + "'"
//        );
//        assertEquals(1, count);
//    }
//
//    @Test
//    public void testCleanUpRequestRemoves() {
//        jdbc.update(
//                "INSERT INTO session_requests (s_id, u_id) VALUES (?, ?)",
//                SESSION_ID, USER_ID
//        );
//        em.flush();
//        requestsDao.cleanUpRequest(SESSION_ID, USER_ID);
//        em.flush();
//        int count = JdbcTestUtils.countRowsInTableWhere(
//                jdbc,
//                "session_requests",
//                "s_id = " + SESSION_ID + " AND u_id = '" + USER_ID + "'"
//        );
//        assertEquals(0, count);
//    }
//
//    @Test
//    public void testGetRequestsReturnsUserList() {
//        jdbc.update(
//                "INSERT INTO session_requests (s_id, u_id) VALUES (?, ?)",
//                SESSION_ID, USER_ID
//        );
//        em.flush();
//        List<User> users = requestsDao.getRequests(SESSION_ID);
//        assertEquals(1, users.size());
//        User user = users.get(0);
//        assertEquals(USER_ID, user.getuId());
//        assertEquals(USER_MAIL, user.getMail());
//        assertEquals(USER_LANGUAGE, user.getuLanguage());
//        assertFalse(user.isGuest());
//        assertTrue(user.isVerified());
//    }
//
//
//    @Test
//    public void testGetRequestsEmpty() {
//        List<User> users = requestsDao.getRequests(SESSION_ID);
//        assertTrue(users.isEmpty());
//    }
////
////    @Test
////    public void testFindRequestExists() {
////        jdbc.update(
////                "INSERT INTO session_requests (s_id, u_id) VALUES (?, ?)",
////                SESSION_ID, USER_ID
////        );
////        em.flush();
////        Long found = requestsDao.findRequest(SESSION_ID, USER_ID);
////        assertNotNull(found);
////        assertEquals(SESSION_ID, found.longValue());
////    }
//
//
////    @Test
////    public void testFindRequestNotExists() {
////        // Sin inserciones previas
////        Long found = requestsDao.findRequest(SESSION_ID, USER_ID);
////        assertNull(found);
////    }
//
//    @Test
//    public void testGetUserPendingSessionRequests() {
//        long otherSession = 798L;
//        jdbc.update(
//                "INSERT INTO sport_session (s_id, sport, creator_id, description, max_participants, date_created, group_name, is_private, location) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
//                otherSession, "FOOTBALL", USER_ID, "Seed2", 20,
//                new Timestamp(System.currentTimeMillis()), "Seed2", false, "Loc2"
//        );
//        jdbc.update("INSERT INTO session_requests (s_id, u_id) VALUES (?, ?)", SESSION_ID, USER_ID);
//        jdbc.update("INSERT INTO session_requests (s_id, u_id) VALUES (?, ?)", otherSession, USER_ID);
//        em.clear();
//        List<Long> pending = requestsDao.getUserPendingSessionRequests(USER_ID);
//        assertEquals(2, pending.size());
//        assertTrue(pending.contains(SESSION_ID));
//        assertTrue(pending.contains(otherSession));
//    }
//
//    /// Test de amigos
//
//    @Test
//    public void testCreateInvitationPersists() {
//        boolean ok = requestsDao.createInvitation(SESSION_ID, USER_ID);
//        assertTrue(ok);
//        em.flush();
//
//        int count = JdbcTestUtils.countRowsInTableWhere(
//                jdbc, "session_invitations", "s_id = " + SESSION_ID + " AND u_id = '" + USER_ID + "'"
//        );
//        assertEquals(1, count);
//    }
//
//    @Test
//    public void testAcceptInvitationRemoves() {
//        jdbc.update(
//                "INSERT INTO session_invitations (s_id, u_id) VALUES (?, ?)",
//                SESSION_ID, USER_ID
//        );
//        boolean removed = requestsDao.acceptInvitation(SESSION_ID, USER_ID);
//        assertTrue("Se esperaba que acceptInvitation devolviera true al encontrar la invitación", removed);
//
//        em.flush();
//
//        int count = JdbcTestUtils.countRowsInTableWhere(
//                jdbc,
//                "session_invitations",
//                "s_id = " + SESSION_ID + " AND u_id = '" + USER_ID + "'"
//        );
//        assertEquals("La invitación debería haber sido removida de la tabla", 0, count);
//    }
//
//    @Test
//    public void testDeleteInvitationRemoves() {
//        jdbc.update("INSERT INTO session_invitations (s_id, u_id) VALUES (?, ?)", SESSION_ID, USER_ID);
//        em.flush();
//        boolean ok = requestsDao.deleteInvitation(SESSION_ID, USER_ID);
//        assertTrue(ok);
//        em.flush();
//        int count = JdbcTestUtils.countRowsInTableWhere(
//                jdbc,
//                "session_invitations",
//                "s_id = " + SESSION_ID + " AND u_id = '" + USER_ID + "'"
//        );
//        assertEquals(0, count);
//    }
//
//
//
//    @Test
//    public void testGetSessionInvitationsPage1() {
//        jdbc.update("INSERT INTO session_invitations (s_id, u_id) VALUES (?, ?)", SESSION_ID, USER_ID);
//        jdbc.update("INSERT INTO session_invitations (s_id, u_id) VALUES (?, ?)", SESSION_ID, SEEDED_USER_ID);
//        em.flush();
//        List<User> page1 = requestsDao.getSessionInvitations(SESSION_ID, 1, 1);
//        assertEquals(1, page1.size());
//    }
//
//    @Test
//    public void testGetSessionInvitationsPage2() {
//        jdbc.update("INSERT INTO session_invitations (s_id, u_id) VALUES (?, ?)", SESSION_ID, USER_ID);
//        jdbc.update("INSERT INTO session_invitations (s_id, u_id) VALUES (?, ?)", SESSION_ID, SEEDED_USER_ID);
//        em.flush();
//        List<User> page2 = requestsDao.getSessionInvitations(SESSION_ID, 2, 1);
//        assertEquals(1, page2.size());
//    }
//
//
//    @Test
//    public void testGetSessionInvitationsContent() {
//        jdbc.update("INSERT INTO session_invitations (s_id, u_id) VALUES (?, ?)", SESSION_ID, USER_ID);
//        jdbc.update("INSERT INTO session_invitations (s_id, u_id) VALUES (?, ?)", SESSION_ID, SEEDED_USER_ID);
//        em.flush();
//        List<User> all = requestsDao.getSessionInvitations(SESSION_ID, 1, 2);
//        List<UUID> ids = all.stream().map(User::getuId).toList();
//        assertTrue(ids.contains(USER_ID));
//        assertTrue(ids.contains(SEEDED_USER_ID));
//    }
//
//
//    @Test
//    public void testGetInvitationBySessionIdAndUserIdFound() {
//        jdbc.update("INSERT INTO session_invitations (s_id, u_id) VALUES (?, ?)", SESSION_ID, SEEDED_GUEST_ID);
//        em.flush();
//        Optional<User> opt = requestsDao.getInvitationBySessionIdAndUserId(SESSION_ID, SEEDED_GUEST_ID);
//        assertTrue(opt.isPresent());
//        assertEquals(SEEDED_GUEST_ID, opt.get().getuId());
//    }
//
//    @Test
//    public void testGetInvitationBySessionIdAndUserIdNotFound() {
//        em.flush();
//        Optional<User> none = requestsDao.getInvitationBySessionIdAndUserId(SESSION_ID, USER_ID);
//        assertFalse(none.isPresent());
//    }
//
//    @Test
//    public void testSendFriendRequestPersists() {
//        requestsDao.sendFriendRequest(SEEDED_USER_ID, SEEDED_GUEST_ID);
//        em.flush();
//        int count = JdbcTestUtils.countRowsInTableWhere(
//                jdbc,
//                "friend_requests",
//                "sender_id = '" + SEEDED_USER_ID + "' AND receiver_id = '" + SEEDED_GUEST_ID + "'"
//        );
//        assertEquals(1, count);
//    }
//
//
//    @Test
//    public void testCancelFriendRequestRemoves() {
//        jdbc.update(
//                "INSERT INTO friend_requests (sender_id, receiver_id) VALUES (?, ?)",
//                SEEDED_USER_ID, SEEDED_GUEST_ID
//        );
//        em.flush();
//        requestsDao.cancelFriendRequest(SEEDED_USER_ID, SEEDED_GUEST_ID);
//        em.flush();
//        int count = JdbcTestUtils.countRowsInTableWhere(
//                jdbc,
//                "friend_requests",
//                "sender_id = '" + SEEDED_USER_ID + "' AND receiver_id = '" + SEEDED_GUEST_ID + "'"
//        );
//        assertEquals(0, count);
//    }
//
//    @Test
//    public void testRejectFriendRequestRemoves() {
//        jdbc.update(
//                "INSERT INTO friend_requests (sender_id, receiver_id) VALUES (?, ?)",
//                SEEDED_USER_ID, SEEDED_GUEST_ID
//        );
//        em.flush();
//        requestsDao.rejectFriendRequest(SEEDED_USER_ID, SEEDED_GUEST_ID);
//        em.flush();
//        int count = JdbcTestUtils.countRowsInTableWhere(
//                jdbc,
//                "friend_requests",
//                "sender_id = '" + SEEDED_USER_ID + "' AND receiver_id = '" + SEEDED_GUEST_ID + "'"
//        );
//        assertEquals(0, count);
//    }
//
//
//
//    @Test
//    public void testRemoveFriendDeletesBothSides() {
//        jdbc.update("INSERT INTO friendships (user_id, friend_id) VALUES (?, ?)", SEEDED_USER_ID, SEEDED_GUEST_ID);
//        jdbc.update("INSERT INTO friendships (user_id, friend_id) VALUES (?, ?)", SEEDED_GUEST_ID, SEEDED_USER_ID);
//        int countBefore1 = JdbcTestUtils.countRowsInTableWhere(
//                jdbc,
//                "friendships",
//                "user_id = '" + SEEDED_USER_ID + "' AND friend_id = '" + SEEDED_GUEST_ID + "'"
//        );
//        int countBefore2 = JdbcTestUtils.countRowsInTableWhere(
//                jdbc,
//                "friendships",
//                "user_id = '" + SEEDED_GUEST_ID + "' AND friend_id = '" + SEEDED_USER_ID + "'"
//        );
//        assertEquals(1, countBefore1);
//        assertEquals(1, countBefore2);
//
//        requestsDao.removeFriend(SEEDED_USER_ID, SEEDED_GUEST_ID);
//        em.flush();
//
//        int countAfter1 = JdbcTestUtils.countRowsInTableWhere(
//                jdbc,
//                "friendships",
//                "user_id = '" + SEEDED_USER_ID + "' AND friend_id = '" + SEEDED_GUEST_ID + "'"
//        );
//        int countAfter2 = JdbcTestUtils.countRowsInTableWhere(
//                jdbc,
//                "friendships",
//                "user_id = '" + SEEDED_GUEST_ID + "' AND friend_id = '" + SEEDED_USER_ID + "'"
//        );
//        assertEquals(0, countAfter1);
//        assertEquals(0, countAfter2);
//    }
//
//
//
//    @Test
//    public void testExistsFriendRequestSenderToReceiver() {
//        jdbc.update(
//                "INSERT INTO friend_requests (sender_id, receiver_id) VALUES (?, ?)",
//                SEEDED_GUEST_ID, SEEDED_USER_ID
//        );
//        em.flush();
//        assertTrue(requestsDao.existsFriendRequest(SEEDED_GUEST_ID, SEEDED_USER_ID));
//    }
//
//    @Test
//    public void testExistsFriendRequestReceiverToSender() {
//        jdbc.update(
//                "INSERT INTO friend_requests (sender_id, receiver_id) VALUES (?, ?)",
//                SEEDED_GUEST_ID, SEEDED_USER_ID
//        );
//        em.flush();
//        assertTrue(requestsDao.existsFriendRequest(SEEDED_USER_ID, SEEDED_GUEST_ID));
//    }
//
//
//
//    @Test
//    public void testExistsFriendshipUserToGuest() {
//        jdbc.update(
//                "INSERT INTO friendships (user_id, friend_id) VALUES (?, ?)",
//                SEEDED_USER_ID, SEEDED_GUEST_ID
//        );
//        em.flush();
//        em.clear();
//        assertTrue(requestsDao.existsFriendship(SEEDED_USER_ID, SEEDED_GUEST_ID));
//    }
//
//    @Test
//    public void testExistsFriendshipGuestToUser() {
//        jdbc.update(
//                "INSERT INTO friendships (user_id, friend_id) VALUES (?, ?)",
//                SEEDED_USER_ID, SEEDED_GUEST_ID
//        );
//        em.flush();
//        em.clear();
//        assertFalse(requestsDao.existsFriendship(SEEDED_GUEST_ID, SEEDED_USER_ID));
//    }
//
//}
