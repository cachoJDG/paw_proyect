package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.ImageService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.interfaces.exceptions.notfound.ImageNotFoundException;
import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.User;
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

import java.util.Optional;
import java.util.UUID;


@Service
public class ImageServiceImpl implements ImageService {

    //TODO: check cache in images, it used to be used here!

    private static final Logger LOGGER = LoggerFactory.getLogger(ImageServiceImpl.class);

    ImageDao imageDao;
    UserService userService;

    @Autowired
    public ImageServiceImpl(ImageDao imageDao, @Lazy UserService userService) {
        this.imageDao = imageDao;
        this.userService = userService;
    }

//    @Override
//    @Transactional
//    @CacheEvict(value = "profileImage", key = "#userId")
//    public void uploadProfileImage(UUID userId, byte[] image, String mimeType) {
//        imageDao.uploadProfileImage(userId, image, mimeType);
//        LOGGER.info("Image uploaded successfully to user {}", userId);
//    }

//    @Override
//    @Transactional(readOnly = true)
//    @Cacheable(value = "profileImage", key = "#userId")
//    public Optional<byte[]> getProfileImage(UUID userId) {
//
//        return imageDao.getProfileImage(userId);
//    }

//    @Override
//    @Transactional
//    @CacheEvict(value = "sessionImage", key = "#sessionId")
//    public boolean uploadSessionImage(long sessionId,  byte[] image, String mimeType) {
//
//        Session session = sessionService.findSessionById(sessionId);
//        Optional<Image> newOrUpdatedImage;
//        boolean isUpdate = false;
//
//        if(session.getImage() == null){
//            newOrUpdatedImage = imageDao.uploadSessionImage(sessionId, image, mimeType);
//            LOGGER.info("Image created for session {}", sessionId);
//        }
//        else{
//            newOrUpdatedImage = imageDao.updateSessionImage(sessionId, image, mimeType);
//            LOGGER.info("Image updated for session {}", sessionId);
//            isUpdate = true;
//        }
//        return isUpdate;
//    }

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
            throw new ImageNotFoundException("Image not found for ID " + imageId);
        }
        return img.get();
    }

//    @Override
//    @Transactional(readOnly = true)
//    //Todo: Check cache
//    public Image getSessionImage(long sessionId) {
//        Optional<Image> imageData = imageDao.getSessionImage(sessionId);
//        if(imageData.isEmpty()) {
//            LOGGER.info("No image found for session {}", sessionId);
//            throw new ImageNotFoundException("Session image not found for session " + sessionId);
//        }
//        return imageData.get();
//    }

//    @Override
//    @Transactional
//    @CacheEvict(value = "userImage", key = "#userId")
//    public boolean uploadUserImage(UUID userId, byte[] image, String mimeType) {
//
//        User user = userService.findUserById(userId);
//        boolean isUpdate = false;
//
//        if(user.getProfileImg() == null){
//            LOGGER.info("Updating image for user {}", userId);
//            imageDao.uploadUserImage(userId, image, mimeType);
//        }
//        else{
//            LOGGER.info("Creating image for user {}", userId);
//            imageDao.updateUserImage(userId, image, mimeType);
//            isUpdate = true;
//        }
//        return isUpdate;
//    }

//    @Override
//    @Transactional(readOnly = true)
//    //TODO: Check cache
//    public Image getUserImage(UUID userId) {
//        Optional<Image> image = imageDao.getUserImage(userId);
//
//        if (image.isEmpty()) {
//            LOGGER.info("No image found for user {}", userId);
//            throw new ImageNotFoundException("User image not found for user " + userId);
//        }
//        return image.get();
//    }

    @Override
    @Transactional
    public boolean exists(long imageId){
        return imageDao.exists(imageId);
    }
}
