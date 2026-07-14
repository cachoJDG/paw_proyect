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

    public boolean exists(long imageId) {
        Long count = em.createQuery("SELECT count(i) FROM Image i WHERE i.id = :id", Long.class)
                .setParameter("id", imageId)
                .getSingleResult();
        return count > 0;
    }
}
