package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.ImageService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.interfaces.exceptions.ImageNotFoundException;
import ar.edu.itba.paw.interfaces.exceptions.SessionNotFoundException;
import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.persistenceinterface.ImageDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;
import java.util.UUID;


@Service
public class ImageServiceImpl implements ImageService {


    private static final Logger LOGGER = LoggerFactory.getLogger(ImageServiceImpl.class);

    ImageDao imageDao;
    SessionService sessionService;

    @Autowired
    public ImageServiceImpl(ImageDao imageDao, @Lazy SessionService sessionService) {
        this.imageDao = imageDao;
        this.sessionService = sessionService;
    }

    @Override
    @Transactional
    @CacheEvict(value = "profileImage", key = "#userId")
    public void uploadProfileImage(UUID userId, byte[] image, String mimeType) {
        imageDao.uploadProfileImage(userId, image, mimeType);
        LOGGER.info("Image uploaded successfully to user {}", userId);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "profileImage", key = "#userId")
    public Optional<byte[]> getProfileImage(UUID userId) {

        return imageDao.getProfileImage(userId);
    }

    @Override
    @Transactional
    @CacheEvict(value = "sessionImage", key = "#sessionId")
    public boolean uploadSessionImage(long sessionId,  byte[] image, String mimeType) {

        Session session = sessionService.findSessionById(sessionId);
        Optional<Image> newOrUpdatedImage;
        boolean isUpdate = false;

        if(session.getImage() == null){
            newOrUpdatedImage = imageDao.uploadSessionImage(sessionId, image, mimeType);
            LOGGER.info("Image created for session {}", sessionId);
        }
        else{
            newOrUpdatedImage = imageDao.updateSessionImage(sessionId, image, mimeType);
            LOGGER.info("Image updated for session {}", sessionId);
            isUpdate = true;
        }
        return isUpdate;
    }

    @Override
    @Transactional(readOnly = true)
    //Todo: Check cache
    public Image getSessionImage(long sessionId) {
        Optional<Image> imageData = imageDao.getSessionImage(sessionId);
        if(imageData.isEmpty()) {
            LOGGER.info("No image found for session {}", sessionId);
            throw new ImageNotFoundException("Session image not found for session " + sessionId);
        }
        return imageData.get();
    }

    @Override
    @Transactional
    @CacheEvict(value = "userImage", key = "#userId")
    public void uploadUserImage(UUID userId, byte[] image, String mimeType) {
        imageDao.uploadUserImage(userId, image, mimeType);
    }

    @Override
    @Transactional(readOnly = true)
    //TODO: Check cache
    public byte[] getUserImage(UUID userId) {
        Optional<byte[]> image = imageDao.getUserImage(userId);

        if (image.isEmpty()) {
            LOGGER.info("No image found for user {}", userId);
            throw new ImageNotFoundException("User image not found for user " + userId);
        }
        return image.get();
    }
}
