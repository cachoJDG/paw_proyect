package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.ImageService;
import ar.edu.itba.paw.interfaces.exceptions.notfound.ImageNotFoundException;
import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.persistenceinterface.ImageDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Service
public class ImageServiceImpl implements ImageService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ImageServiceImpl.class);

    public ImageDao imageDao;

    @Autowired
    public ImageServiceImpl(ImageDao imageDao) {
        this.imageDao = imageDao;
    }

    @Override
    @Transactional
    public Image createImage(byte[] image, String mimeType) {
        Optional<Image> maybeImage = imageDao.createImage(image, mimeType);
        if(maybeImage.isEmpty()) {
            LOGGER.error("Failed to create image");
            throw new RuntimeException("Failed to create image");
        }
        return maybeImage.get();
    }

    @Override
    @Transactional
    public Image getImageById(long imageId) {
        Optional<Image> img = imageDao.getImageById(imageId);
        if(img.isEmpty()) {
            LOGGER.error("Image not found for ID {}", imageId);
            throw new ImageNotFoundException();
        }
        return img.get();
    }

    @Override
    @Transactional
    public boolean exists(long imageId){
        return imageDao.exists(imageId);
    }
}
