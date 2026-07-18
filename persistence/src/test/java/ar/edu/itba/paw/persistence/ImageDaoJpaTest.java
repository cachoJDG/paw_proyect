package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.persistenceinterface.ImageDao;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;

import static org.junit.Assert.*;

public class ImageDaoJpaTest extends AbstractJpaTest {
    @Autowired private ImageDao imageDao;

    @Test
    public void createImagePersistsContentAndMimeType() {
        byte[] content = {1, 2, 3};
        Image image = imageDao.createImage(content, "image/png").orElseThrow();
        flushAndClear();

        Image found = em.find(Image.class, image.getImageId());
        assertArrayEquals(content, found.getContent());
        assertEquals("image/png", found.getImageType());
    }

    @Test
    public void getImageByIdReturnsEmptyWhenTheImageDoesNotExist() {
        assertFalse(imageDao.getImageById(999L).isPresent());
    }

    @Test
    public void existsReflectsPersistedImages() {
//        Image image = imageDao.createImage(new byte[] {7}, "image/jpeg").orElseThrow();
        Image img = toImageEntity(new byte[] {7});
        em.persist(img);
        flushAndClear();


        assertTrue(imageDao.exists(img.getImageId()));
        assertFalse(imageDao.exists(img.getImageId() + 1000));
    }

    private Image toImageEntity( byte[] image) {
        Image img = new Image();
        img.setContent(image);
        img.setUploadedAt(LocalDateTime.now());
        img.setImageType("image/jpeg");
        return img;
    }
}
