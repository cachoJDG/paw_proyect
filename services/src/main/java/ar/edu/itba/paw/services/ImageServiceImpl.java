package ar.edu.itba.paw.services;


import ar.edu.itba.paw.interfaces.ImageService;
import ar.edu.itba.paw.persistenceinterface.ImageDao;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;



@Service
public class ImageServiceImpl implements ImageService {

    ImageDao imageDao;

    @Override
    public boolean uploadSessionImage(long sessionId, MultipartFile image) {
        System.out.println("SERVICE");
        return imageDao.uploadSessionImage(sessionId,image);
    }

    @Override
    public Object getSessionImage(long sessionId) {
        return null;
    }
}
