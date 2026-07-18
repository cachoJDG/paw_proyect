package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.exceptions.notfound.ImageNotFoundException;
import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.persistenceinterface.ImageDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class ImageServiceImplTest {
    @Mock private ImageDao imageDao;
    private ImageServiceImpl service;

    @Before
    public void setUp() {
        service = new ImageServiceImpl(imageDao);
    }

    @Test
    public void createImageReturnsTheImageCreatedByTheDao() {
        byte[] content = {1, 2, 3};
        Image image = new Image();
        when(imageDao.createImage(content, "image/png")).thenReturn(Optional.of(image));

        assertSame(image, service.createImage(content, "image/png"));
    }

    @Test(expected = RuntimeException.class)
    public void createImageFailsWhenTheDaoCannotCreateIt() {
        when(imageDao.createImage(any(byte[].class), anyString())).thenReturn(Optional.empty());

        service.createImage(new byte[0], "image/png");
    }

    @Test(expected = ImageNotFoundException.class)
    public void getImageByIdSignalsANotFoundImage() {
        when(imageDao.getImageById(3L)).thenReturn(Optional.empty());

        service.getImageById(3L);
    }

    @Test
    public void existsDelegatesToTheDao() {
        when(imageDao.exists(3L)).thenReturn(true);

        assertTrue(service.exists(3L));
    }
}
