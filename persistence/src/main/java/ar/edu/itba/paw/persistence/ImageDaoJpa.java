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
public class ImageDaoJpa implements ImageDao {

    @PersistenceContext
    private EntityManager em;

    private Image toImageEntity( byte[] image, String mimeType) {
        Image img = new Image(); // todo preguntar si esta bien q el contructor sea publico para todo
        img.setContent(image);
        img.setUploadedAt(LocalDateTime.now());
        img.setImageType(mimeType);
        return img;
    }

//    @Override
//    public boolean uploadProfileImage(UUID userId, byte[] image, String mimeType) {
//
//        User user = em.find(User.class, userId);
//        if (user == null) return false;
//
//        Image img = toImageEntity(image, mimeType);
//        em.persist(img);
//        user.setProfileImg(img);
//        return true;
//    }

//    @Override
//    public Optional<byte[]> getProfileImage(UUID userId) {
//        User user = em.find(User.class, userId);
//        if (user == null || user.getProfileImg() == null) {
//            return Optional.empty();
//        }
//        Image img = user.getProfileImg();
//        return img != null
//                ? Optional.of(img.getContent())
//                : Optional.empty();
//    }

//    @Override
//    public Optional<Image> uploadSessionImage(long sessionId,  byte[] image, String mimeType) {
//
//        Session session = em.find(Session.class, sessionId);
//
//        Image img = toImageEntity(image, mimeType);
//        em.persist(img);
//
//        session.setImage(img);
//        return Optional.of(img);
//    }

    @Override
    public Optional<Image> createImage(byte[] image, String mimeType){
        Image img = toImageEntity(image, mimeType);
        em.persist(img);
        return Optional.of(img);
    }

    @Override
    public Optional<Image> getImageById(long imageId) {
        Image img = em.find(Image.class, imageId);
        return img != null
                ? Optional.of(img)
                : Optional.empty();
    }

//    public Optional<Image> updateSessionImage(long sessionId, byte[] image, String mimeType) {
//
//        Session session = em.find(Session.class, sessionId);
//
//        Image img = session.getImage();
//
//        img.setContent(image);
//        img.setImageType(mimeType);
//        em.merge(img);
//
//        return Optional.of(img);
//    }

//    @Override
//    public Optional<Image> getSessionImage(long sessionId) {
//        Session session = em.find(Session.class, sessionId);
//        if (session == null) return Optional.empty();
//        Image img = session.getImage();
//        if (img == null) return Optional.empty();
//
//        return Optional.of(img);
//    }

//    @Override
//    public Optional<Image> uploadUserImage(UUID userId, byte[] image, String mimeType) {
//        User user = em.find(User.class, userId);
//
//        Image img = toImageEntity(image, mimeType);
//        em.persist(img);
//        user.setProfileImg(img);
//        return Optional.of(img);
//    }

//    @Override
//    public Optional<Image> updateUserImage(UUID userId, byte[] image, String mimeType) {
//        User user = em.find(User.class, userId);
//        Image img = user.getProfileImg();
//
//        img.setContent(image);
//        img.setImageType(mimeType);
//        em.merge(img);
//
//        return Optional.of(img);
//    }

//    @Override
//    public Optional<Image> getUserImage(UUID userId) {
//        User user = em.find(User.class, userId);
//        if (user == null || user.getProfileImg() == null) {
//            return Optional.empty();
//        }
//        Image img = user.getProfileImg();
//        return img != null
//                ? Optional.of(img)
//                : Optional.empty();
//    }

    public boolean exists(long imageId) {
        Long count = em.createQuery("SELECT count(i) FROM Image i WHERE i.id = :id", Long.class)
                .setParameter("id", imageId)
                .getSingleResult();
        return count > 0;
    }
}
