package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.ImageService;
import ar.edu.itba.paw.interfaces.exceptions.ImageNotFoundException;
import ar.edu.itba.paw.persistenceinterface.ImageDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;
import java.util.UUID;


@Service
public class ImageServiceImpl implements ImageService {


    private static final Logger LOGGER = LoggerFactory.getLogger(ImageServiceImpl.class);

    ImageDao imageDao;

    @Autowired
    public ImageServiceImpl(ImageDao imageDao) {
        this.imageDao = imageDao;
    }



    @Override
    @Transactional
    @CacheEvict(value = "profileImage", key = "#userId")
    public void uploadProfileImage(UUID userId, MultipartFile image) {
        if(image.isEmpty() || image.getContentType() == null || !image.getContentType().startsWith("image/")) {
            return;
        }

        imageDao.uploadProfileImage(userId, image);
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
    public void uploadSessionImage(long sessionId, MultipartFile image) {
        if(image.isEmpty() || image.getContentType() == null || !image.getContentType().startsWith("image/")){
            return;
        }
        imageDao.uploadSessionImage(sessionId, image);
        LOGGER.info("Image uploaded successfully to session {}", sessionId);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "sessionImage", key = "#sessionId")
    public byte[] getSessionImage(long sessionId) {
        Optional<byte[]> imageData = imageDao.getSessionImage(sessionId);
        if(imageData.isEmpty()) {
            LOGGER.info("No image found for session {}", sessionId);
            throw new ImageNotFoundException("Session image not found for session " + sessionId);
        }
        return imageData.get();
    }

    @Override
    @Transactional
    @CacheEvict(value = "userImage", key = "#userId")
    public void uploadUserImage(UUID userId, MultipartFile image) {
        imageDao.uploadUserImage(userId, image);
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
