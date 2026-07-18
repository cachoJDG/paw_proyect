package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.persistenceinterface.ImageDao;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.Assert.*;

public class ImageDaoJpaTest extends AbstractJpaTest {
    @Autowired private ImageDao imageDao;

    @Test
    public void createImagePersistsContentAndMimeType() {
        byte[] content = {1, 2, 3};
        Image image = imageDao.createImage(content, "image/png").orElseThrow();
        flushAndClear();

        Image found = imageDao.getImageById(image.getImageId()).orElseThrow();
        assertArrayEquals(content, found.getContent());
        assertEquals("image/png", found.getImageType());
    }

    @Test
    public void getImageByIdReturnsEmptyWhenTheImageDoesNotExist() {
        assertFalse(imageDao.getImageById(999L).isPresent());
    }

    @Test
    public void existsReflectsPersistedImages() {
        Image image = imageDao.createImage(new byte[] {7}, "image/jpeg").orElseThrow();
        flushAndClear();

        assertTrue(imageDao.exists(image.getImageId()));
        assertFalse(imageDao.exists(image.getImageId() + 1000));
    }
}
