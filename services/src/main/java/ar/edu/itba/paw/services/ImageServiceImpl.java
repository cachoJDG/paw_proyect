package ar.edu.itba.paw.services;


import ar.edu.itba.paw.interfaces.ImageService;
import ar.edu.itba.paw.persistenceinterface.ImageDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.UUID;


@Service
public class ImageServiceImpl implements ImageService {


    ImageDao imageDao;

    @Autowired
    public ImageServiceImpl(ImageDao imageDao) {
        this.imageDao = imageDao;
    }

    @Override
    public boolean uploadSessionImage(long sessionId, MultipartFile image) {
        return imageDao.uploadSessionImage(sessionId,image);
    }

    @Override
    public byte[] getSessionImage(long sessionId) {
       byte [] img = imageDao.getSessionImage(sessionId);
       return img;
    }

    @Override
    public boolean uploadUserImage(UUID userId, MultipartFile image) {
        return imageDao.uploadUserImage(userId,image);
    }

    @Override
    public byte[] getUserImage(UUID userId) {
        byte [] img = imageDao.getUserImage(userId);
        return img;
    }
}
