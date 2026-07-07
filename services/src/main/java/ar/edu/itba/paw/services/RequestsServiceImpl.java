package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.InvitationService;
import ar.edu.itba.paw.interfaces.MailService;
import ar.edu.itba.paw.interfaces.RequestsService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.interfaces.exceptions.badrequest.InvalidFriendFilters;
import ar.edu.itba.paw.interfaces.exceptions.badrequest.InvalidStatusException;
import ar.edu.itba.paw.interfaces.exceptions.conflict.*;
import ar.edu.itba.paw.interfaces.exceptions.forbidden.FriendShipNotFromUser;
import ar.edu.itba.paw.interfaces.exceptions.notfound.*;
import ar.edu.itba.paw.models.PaginatedResult;
import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.friends.Friendship;
import ar.edu.itba.paw.models.friends.FriendshipStatus;
import ar.edu.itba.paw.models.session.JoinSessionResult;
import ar.edu.itba.paw.models.session.Participation;
import ar.edu.itba.paw.models.session.ParticipationStatus;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.persistenceinterface.RequestsDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ar.edu.itba.paw.persistenceinterface.UserDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;


@Service
public class RequestsServiceImpl implements RequestsService {

    final private RequestsDao requestsDao;
    final private UserDao userDao;
    final private SessionService sessionService;
    final private MailService mailService;
    private static final Logger LOGGER = LoggerFactory.getLogger(RequestsServiceImpl.class);

    @Autowired
    public RequestsServiceImpl(RequestsDao requestsDao, UserDao userDao,
                               SessionService sessionService, MailService mailService) {
        this.requestsDao = requestsDao;
        this.userDao = userDao;
        this.sessionService = sessionService;
        this.mailService = mailService;
    }

    @Override
    @Transactional
    public Participation requestJoin(Session session, User user) {
        LOGGER.info("Request to join session {}, by user {}",session.getsId(), user.getuId());

        UUID userId = user.getuId();
        long sessionId = session.getsId();

        if(sessionService.isUserJoinedInSession(userId, sessionId)) {
            throw new UserAlreadyInSessionException();
        }

        Optional<Participation> maybeParticipation = findParticipation(sessionId, userId);

        if (maybeParticipation.isPresent() && !maybeParticipation.get().getStatus().equals(ParticipationStatus.REJECTED)) {
            throw new RequestAlreadyExistsException();
        }

        sendSessionRequestEmail(sessionId, userId);

        Participation requestParticipation = requestsDao.requestJoin(session, user);
        LOGGER.info("Join request for session {} from user {} saved successfully", sessionId, userId);
        return requestParticipation;
    }

    @Override
    @Transactional
    public Participation joinSession(long sessionId, UUID userID){
        Session session = sessionService.findByIdOptional(sessionId)
                .orElseThrow(SessionNotFoundException::new);

        int currentCount = sessionService.countParticipants(sessionId);
        if (currentCount >= session.getMaxPlayers()) {
            LOGGER.warn("Session {} is full", sessionId);
            throw new SessionFullException();
        }

        if(session.isPrivate()){
            User newMember = userDao.findById(userID)
                    .orElseThrow(UserNotFoundException::new);
            return requestJoin(session, newMember);
        }
        return sessionService.joinSession(userID, sessionId);
    }

    //Todo: está bien llamar al userDAO o sería mejor llamar al servicio?
    @Override
    @Transactional
    public Participation inviteToSession(long sessionId, String email) {
        Session session = sessionService.findSessionById(sessionId);

        //TODO: crear guest en caso de no existir usuario y agregarlo a la sesión (ver que el controller ya lo hace).
        Optional<User> maybeUser = userDao.findByEmail(email);

        if(maybeUser.isEmpty()) {
            return inviteNewUser(session, email);
        }

        User user = maybeUser.get();

        if(sessionService.isUserJoinedInSession(user.getuId(), sessionId)) {
            throw new UserAlreadyInSessionException();
        }

        //Todo: maybe a better way than bringing the whole participation to check existence
        Optional<Participation> maybeParticipation = findParticipation(sessionId, user.getuId());

        if (maybeParticipation.isPresent() && !maybeParticipation.get().getStatus().equals(ParticipationStatus.REJECTED)) {
            throw new InvitationAlreadyExists();
        }

        if(user.isGuest()) {
            return addGuestToSession(user, sessionId, session.getGroupName(), sessionService.getSessionCreator(sessionId).getMail());
        }

        Optional<Participation> invitation = requestsDao.sendInvitationToSession(sessionId, user.getuId());

        if(invitation.isPresent()) {
            Locale locale = Locale.forLanguageTag(invitation.get().getUser().getuLanguage());
            mailService.sendExistingUserInvitationEmail
                    (invitation.get().getUser().getMail(), invitation.get().getSession().getCreator().getMail(), invitation.get().getSession().getGroupName(),
                            invitation.get().getSession().getSport(), invitation.get().getSession().getLocation(),
                            invitation.get().getSession().getMaxPlayers(), invitation.get().getSession().getsId(),
                            invitation.get().getUser().getuId(), locale);
        }

        return invitation.get();
    }

    private Participation inviteNewUser(Session session, String email) {

        int currentCount = sessionService.countParticipants(session.getsId());

        if (currentCount >= session.getMaxPlayers()) {
            LOGGER.warn("Session {} is full", session.getsId());
            throw new SessionFullException();
        }

        // Datos comunes
        User sessionCreator = sessionService.getSessionCreator(session.getsId());
        String sessionCreatorEmail = sessionCreator.getMail();
        String groupName = session.getGroupName();
        Sports sport = session.getSport();
        String location = session.getLocation();
        long sessionId = session.getsId();

        Optional<User> maybeUser = userDao.findByEmail(email);

        return createGuestUserAndAddToSession(email, sessionId, groupName, sessionCreatorEmail);
    }

    private Participation createGuestUserAndAddToSession(String email, long sessionId, String groupName, String sessionCreatorEmail) {
        Optional<User> maybeInvitedGuest = userDao.createInvitedUser(email);
        User invitedGuest = maybeInvitedGuest.get();

        Participation newGuestParticipation = sessionService.joinSessionByEmail(email, sessionId);

        if (newGuestParticipation != null) {
            LOGGER.info("User {} added to session: {}", invitedGuest.getuId(), sessionId);
            Locale locale = Locale.forLanguageTag(invitedGuest.getuLanguage());
            mailService.sendNewUserInvitationEmail(email, sessionCreatorEmail, groupName, invitedGuest.getuId(), sessionId, locale);

        } else {
            LOGGER.warn("Could not add user: {} to the session: {}", invitedGuest.getuId(), sessionId);
        }
        return newGuestParticipation;
    }

    private Participation addGuestToSession(User u, long sessionId, String groupName, String sessionCreatorEmail) {
        Participation guestParticipation = sessionService.joinSessionByEmail(u.getMail(), sessionId);
        if (guestParticipation != null) {
            LOGGER.info("Guest {} added to session: {}", u.getuId(), sessionId);
            Locale locale = Locale.forLanguageTag(u.getuLanguage());
            mailService.sendNewUserInvitationEmail(u.getMail(), sessionCreatorEmail, groupName, u.getuId(), sessionId, locale);
        } else {
            LOGGER.warn("Couldn't add guest: {} to session: {}", u.getuId(), sessionId);
        }
        return guestParticipation;
    }

    private void sendSessionRequestEmail(long sessionId, UUID userId) {
        User creator = sessionService.getSessionCreator(sessionId);
        String creatorMail = creator.getMail();
        Session session = sessionService.findSessionById(sessionId);
        String groupName = session.getGroupName();

        User user = userDao.findById(userId)
                .orElseThrow(UserNotFoundException::new);
        String userMail = user.getMail();
        Locale locale = Locale.forLanguageTag(creator.getuLanguage());
        try {
            mailService.sendSessionRequestEmail(creatorMail, groupName, userMail, sessionId, locale);
        } catch (Exception e) {
            LOGGER.error("Error sending session request email, trying one more time...", e);
            mailService.sendSessionRequestEmail(creatorMail, groupName, userMail, sessionId, locale);
        }
    }

    @Override
    @Transactional
    public List<JoinSessionResult> getParticipantsWithStatus(long sessionId, String status) {
        //Todo: chequear excepciones si no existe la session o el status no es valido
        //Todo: Estoy usando esta clase JoinSessionResult porque me sirve pero por ahi habria que crear una clase nueva para esto.
        List<User> participants = sessionService.getSesionParticipants(sessionId);
        List<User> pendingUsers = getRequests(sessionId);
        if (status != null && status.equalsIgnoreCase("pending")) {
            return pendingUsers.stream()
                    .map(JoinSessionResult::requestSent)
                    .toList();
        }
        //Todo: chequear si no es mejor devolver vacío si el status no es válido o algo así, capaz es un poco raro devolver los aceptados ante casos no tolerados.
        else{
            return participants.stream()
                    .filter(user -> !pendingUsers.contains(user))
                    .map(JoinSessionResult::joined)
                    .toList();
        }
    }

    private void sendAcceptedRequestEmail(long sessionId, UUID userId) {
        User creator = sessionService.getSessionCreator(sessionId);
        String creatorMail = creator.getMail();
        Session session = sessionService.findSessionById(sessionId);
        String groupName = session.getGroupName();

        User user = userDao.findById(userId)
                .orElseThrow(UserNotFoundException::new);
        String userMail = user.getMail();

        Sports sport = sessionService.getSessionSport(sessionId);
        String location = sessionService.findSessionById(sessionId).getLocation();
        int maxPlayers = sessionService.getSessionMaxPlayers(sessionId);
        Locale locale = Locale.forLanguageTag(user.getuLanguage());
        try {
            mailService.sendAcceptedRequestEmail(userMail, groupName, creatorMail, sport, location, maxPlayers, sessionId, locale);
        } catch (Exception e) {
            LOGGER.error("Error sending accepted request email", e);
        }
    }

    private void sendRejectedRequestEmail(long sessionId, UUID userId) {
        User creator = sessionService.getSessionCreator(sessionId);
        String creatorMail = creator.getMail();
        Session session = sessionService.findSessionById(sessionId);
        String groupName = session.getGroupName();

        User user = userDao.findById(userId)
                .orElseThrow(UserNotFoundException::new);
        String userMail = user.getMail();
        Locale locale = Locale.forLanguageTag(user.getuLanguage());
        try {
            mailService.sendRejectedRequestEmail(userMail, groupName, creatorMail, locale);
        } catch (Exception e) {
            LOGGER.error("Error sending rejected request email", e);
        }
    }

    private void sendFriendRequestEmail(User receiver, String sender, UUID receiverId) {
        String receiverMail = receiver.getMail();
        Locale locale = Locale.forLanguageTag(receiver.getuLanguage());
        try {
            mailService.sendFriendRequestEmail(receiverMail, sender, receiverId, locale);
        } catch (Exception e) {
            LOGGER.error("Error sending friend request email, trying one more time...", e);
            mailService.sendFriendRequestEmail(receiverMail, sender, receiverId, locale);
        }
    }

    private Participation acceptJoin(long sessionId, UUID userId) {
        Optional<Participation> participation = requestsDao.acceptSessionRequest(sessionId, userId);
        sendAcceptedRequestEmail(sessionId, userId);
        if(participation.isEmpty()) {
            LOGGER.warn("Join request for session {} from user {} does not exist", sessionId, userId);
            throw new SessionRequestNotExistsException("Session request does not exist");
        }
        //requestsDao.cleanUpRequest(sessionId, userId);
        LOGGER.info("Join request for session {} from user {} marked as handled", sessionId, userId);
        return participation.get();
    }

    public Participation rejectJoin(long sessionId, UUID userId) {
        sendRejectedRequestEmail(sessionId, userId);
        Optional<Participation> participation = requestsDao.rejectJoinRequest(sessionId, userId);
        LOGGER.info("Join request for session {} from user {} marked as rejected", sessionId, userId);
        if (participation.isEmpty()) {
            throw new SessionRequestNotExistsException("Session request does not exist");
        }
        return participation.get();
    }

    @Transactional
    public Participation handleParticipation(long sessionId, UUID userId, ParticipationStatus status, UUID loggedUser) {
        Participation existing = findParticipation(sessionId, userId)
                .orElseThrow(() -> new SessionRequestNotExistsException("Session request does not exist"));

        User owner = sessionService.getSessionCreator(sessionId);

        if(status.equals(ParticipationStatus.PENDING)){
            throw new InvalidStatusException("Cannot change status to PENDING");
        }

        if(!loggedUser.equals(owner.getuId()) && !loggedUser.equals(userId)) {
            //TODO hacer custom Forbidden / BAD REQUEST?
            throw new AccessDeniedException("Only the owner of the session or the user can handle this request");
        }

        if(existing.getStatus() == ParticipationStatus.INVITED && loggedUser.equals(owner.getuId())){
            throw new IllegalArgumentException("Please wait until user accepts or rejects the invitation");
        }

        if (existing.getStatus() == ParticipationStatus.INVITED && existing.getUser().getuId().equals(loggedUser)) {
            Participation invitationAnswer = requestsDao.handleParticipation(sessionId, userId, status)
                    .orElseThrow(() -> new SessionRequestNotExistsException("Session request does not exist"));

            return invitationAnswer;
        }

        if (existing.getStatus() != ParticipationStatus.PENDING) {
            throw new RequestAlreadyHandledException("Session request has already been handled");
        }

        Participation updated = requestsDao.handleParticipation(sessionId, userId, status)
                .orElseThrow(() -> new SessionRequestNotExistsException("Session request does not exist"));

        if (updated.getStatus() == ParticipationStatus.ACCEPTED) {
            sendAcceptedRequestEmail(sessionId, userId);
        } else if (updated.getStatus() == ParticipationStatus.REJECTED) {
            sendRejectedRequestEmail(sessionId, userId);
        }

        return updated;
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getRequests(long sessionId) {
        return requestsDao.getRequests(sessionId);
    }

    @Transactional
    @Override
    public Friendship sendFriendRequest(UUID sender, String receiver) {
        User senderUser = userDao.findById(sender)
                .orElseThrow(() -> new UserNotFoundException("Sender user not found"));
        User receiverUser = userDao.findByEmail(receiver)
                .orElseThrow(() -> new ReceiverNotFoundException(receiver, sender));
        if (receiverUser.isGuest()){
            throw new ReceiverIsGuestException(receiver, sender);
        }

        if (senderUser.equals(receiverUser)) {
            throw new InvitationToSelfException(senderUser.getuId());
        }

        if (existsFriendRequestOrFriendship(sender, receiverUser.getuId())) {
            throw new AlreadySentFriendRequestException(sender, receiverUser.getuId());
        }

        //check if other side has a pending friend request, and create friendship instead of request
        if(requestsDao.existsFriendRequest(receiverUser.getuId(), sender)) {
            sendFriendRequestAcceptedEmail(sender, receiverUser.getuId());
           requestsDao.acceptFriendRequest(sender, receiverUser.getuId());
           return new Friendship(senderUser,receiverUser,FriendshipStatus.ACCEPTED);

        }

        String senderMail = senderUser.getMail();
        sendFriendRequestEmail(receiverUser, senderMail, receiverUser.getuId());

        return requestsDao.sendFriendRequest(sender, receiverUser.getuId());
    }

    @Transactional
    public boolean existsFriendRequestOrFriendship(UUID sender, UUID receiver) {
        return requestsDao.existsFriendRequestOrFriendship(sender, receiver);
     }

    @Transactional(readOnly = true)
    @Override
    public PaginatedResult<Friendship> getFriendships(FriendshipStatus status,Long id, UUID sentBy, UUID sentTo, String sentByMail, String sentToMail, int page, int pageSize) {
        if(sentBy == null && sentByMail == null &&
                sentTo == null && sentToMail == null){
            throw new InvalidFriendFilters("At least one filter is required");
        }


        return requestsDao.getFriendships(status,id,sentBy,sentTo,sentByMail,sentToMail,page,pageSize);
    }

    @Transactional
    @Override
    public boolean findRequest(long sessionId, UUID userId) {
        return requestsDao.findRequest(sessionId, userId);
    }

    @Transactional
    @Override
    public Optional<Participation> findParticipation(long sessionId, UUID userId) {
        return requestsDao.findParticipation(sessionId, userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> getUserPendingSessionsIDs(UUID uId) {
        return requestsDao.getUserPendingSessionRequests(uId);
    }

    @Override
    @Transactional
    public List<Friendship> getSentFriendRequests(UUID uId, int page, int pageSize) {
        return requestsDao.getSentFriendRequests(uId, page, pageSize);
    }

    @Transactional
    @Override
    public boolean cancelFriendship(UUID userOrFriendId, long friendshipId) {
            Optional<Friendship> f1Opt = requestsDao.getFriendship(friendshipId);
            if (f1Opt.isEmpty()) {
                throw new FriendshipNotFoundException(friendshipId);
            }
            Friendship f1 = f1Opt.get();

            if(!f1.getUser().getuId().equals(userOrFriendId) && !f1.getFriend().getuId().equals(userOrFriendId))
            {
                throw new FriendShipNotFromUser("Friendsip is not from user");
            }

            //Check if friendship is accepted, find second friendship
            if(f1.getStatus() == FriendshipStatus.ACCEPTED) {
                requestsDao.removeFriend(f1.getUser().getuId(), f1.getFriend().getuId());
            }
            //else, this is a pending request that should get deleted
            else
            {
                //if endpoint is hit by FRIENDID, send rejected friend request email to userId
                if(f1.getFriend().getuId().equals(userOrFriendId))
                {
                    sendFriendRequestRejectedEmail(f1.getUser().getuId(), f1.getFriend().getuId());
                }
                requestsDao.rejectFriendRequest(f1.getUser().getuId(), f1.getFriend().getuId());

            }




        return false;
    }

    @Transactional
    @Override
    public boolean cancelFriendship(UUID userId, UUID friendId) {
        if(!existsFriendRequestOrFriendship(userId, friendId)) {
            throw new FriendshipNotFoundException(userId, friendId);
        }
        requestsDao.removeFriend(friendId, userId);

        return true;
    }

    @Override
    @Transactional
    public void cancelFriendRequest(UUID userId, UUID friendId) {
        requestsDao.cancelFriendRequest(userId, friendId);
        LOGGER.info("Friend request for user {} has been deleted", userId);
    }

    @Transactional
    public void deleteReceivedFriendRequest(UUID userId, UUID friendId) {
        requestsDao.rejectFriendRequest(userId, friendId);
        LOGGER.info("Friend request from user {} has been deleted", userDao.findById(friendId));
    }


    @Override
    @Transactional
    public void rejectFriendRequest(UUID userId, UUID friendId) {
        requestsDao.rejectFriendRequest(userId, friendId);
        sendFriendRequestRejectedEmail(userId, friendId);
    }

    private void sendFriendRequestRejectedEmail(UUID userId, UUID friendId) {
        User user = userDao.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        String userMail = user.getMail();

        User friend = userDao.findById(friendId)
                .orElseThrow(() -> new IllegalArgumentException("Friend user not found"));
        String friendMail = friend.getMail();
        Locale locale = Locale.forLanguageTag(friend.getuLanguage());

        try {
            mailService.sendFriendRequestRejectedEmail(userMail, friendMail, userId, locale);
        } catch (Exception e) {
            LOGGER.error("Error sending friend request rejected email", e);
        }
    }

    @Override
    @Transactional
    public void acceptFriendRequest(UUID userId, UUID friendId) {
        requestsDao.acceptFriendRequest(userId, friendId);
        sendFriendRequestAcceptedEmail(userId, friendId);
    }

    @Override
    public boolean acceptFriendRequest(UUID friendId, long requestId) {
        Optional<Friendship> friendOpt = requestsDao.getFriendship(requestId);
        if (friendOpt.isEmpty()) {
            throw new FriendshipNotFoundException(requestId);
        }
        Friendship f = friendOpt.get();
        if(!f.getFriend().getuId().equals(friendId))
        {
            //todo check if exception
            return false;
        }
        requestsDao.acceptFriendRequest(f.getUser().getuId(), friendId);
        return true;
    }

    private void sendFriendRequestAcceptedEmail(UUID userId, UUID friendId) {
        User user = userDao.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        String userMail = user.getMail();
        String userFirstName = user.getFirstName();

        User friend = userDao.findById(friendId)
                .orElseThrow(() -> new IllegalArgumentException("Friend user not found"));
        String friendMail = friend.getMail();
        Locale locale = Locale.forLanguageTag(friend.getuLanguage());

        try {
            mailService.sendFriendRequestAcceptedEmail(friendMail, userMail, userFirstName, friendId, locale);
        } catch (Exception e) {
            LOGGER.error("Error sending friend request accepted email", e);
        }
    }

    @Override
    @Transactional
    public void removeFriend(UUID userId, UUID friendId) {
        requestsDao.removeFriend(userId, friendId);
    }

}
