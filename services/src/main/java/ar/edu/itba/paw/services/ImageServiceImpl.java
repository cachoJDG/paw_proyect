package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.ImageService;
import ar.edu.itba.paw.persistenceinterface.ImageDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.UUID;


@Service
public class ImageServiceImpl implements ImageService {

    //TODO LOGGER
    private static final Logger LOGGER = LoggerFactory.getLogger(ImageServiceImpl.class);

    ImageDao imageDao;

    @Autowired
    public ImageServiceImpl(ImageDao imageDao) {
        this.imageDao = imageDao;
    }


    @Override
    public void uploadProfileImage(UUID userId, MultipartFile image) {
        if(image.isEmpty()){
            return;
        }
        imageDao.uploadProfileImage(userId, image);
    }

    @Override
    public byte[] getProfileImage(UUID userId) {

        byte[] user_img = imageDao.getProfileImage(userId);
        return user_img;
    }

    @Override
    public void uploadSessionImage(long sessionId, MultipartFile image) {
        imageDao.uploadSessionImage(sessionId, image);
    }

    @Override
    public byte[] getSessionImage(long sessionId) {

        return imageDao.getSessionImage(sessionId);
    }

    @Override
    public void uploadUserImage(UUID userId, MultipartFile image) {
        imageDao.uploadUserImage(userId, image);
    }

    @Override
    public byte[] getUserImage(UUID userId) {
        return imageDao.getUserImage(userId);
    }
}
