package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.persistenceinterface.ImageDao;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional
public class ImageDaoJpa implements ImageDao {

    @PersistenceContext
    private EntityManager em;

    private Image toImageEntity(MultipartFile file) {
        try {
            Image img = new Image(); // todo preguntar si esta bien q el contructor sea publico para todo
            img.setContent(file.getBytes());
            img.setUploadedAt(LocalDateTime.now());
            return img;
        } catch (IOException e) {
            throw new RuntimeException("Failed to read image bytes", e);
        }
    }

    @Override
    public boolean uploadProfileImage(UUID userId, MultipartFile file) {

        User user = em.find(User.class, userId);
        if (user == null) return false;

        Image img = toImageEntity(file);
        em.persist(img);
        user.setImageId(img.getImageId());
        return true;
    }

    @Override
    public Optional<byte[]> getProfileImage(UUID userId) {
        User user = em.find(User.class, userId);
        if (user == null || user.getImageId() == 0) {
            return Optional.empty();
        }
        Image img = em.find(Image.class, user.getImageId());
        return img != null
                ? Optional.of(img.getContent())
                : Optional.empty();
    }

    @Override
    public boolean uploadSessionImage(long sessionId, MultipartFile file) {

        Session session = em.find(Session.class, sessionId);
        if (session == null) return false;

        Image img = toImageEntity(file);
        em.persist(img);

        session.setImage(img);
        return true;
    }

    @Override
    public Optional<byte[]> getSessionImage(long sessionId) {
        Session session = em.find(Session.class, sessionId);
        if (session == null) return Optional.empty();
        Image img = session.getImage();
        if (img == null) return Optional.empty();

        return Optional.ofNullable(img.getContent());
    }

    @Override
    public boolean uploadUserImage(UUID userId, MultipartFile file) {
        User user = em.find(User.class, userId);
        if (user == null) return false;

        Image img = toImageEntity(file);
        em.persist(img);

        user.setImageId(img.getImageId());
        return true;
    }

    @Override
    public Optional<byte[]> getUserImage(UUID userId) {
        User user = em.find(User.class, userId);
        if (user == null || user.getImageId() == 0) {
            return Optional.empty();
        }
        Image img = em.find(Image.class, user.getImageId());
        return img != null
                ? Optional.of(img.getContent())
                : Optional.empty();
    }
}
