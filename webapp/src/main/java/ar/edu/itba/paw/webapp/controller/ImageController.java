package ar.edu.itba.paw.webapp.controller;


import ar.edu.itba.paw.interfaces.ImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import java.io.File;
import java.util.Arrays;
import java.util.UUID;

@Controller
@RequestMapping("/images")
public class ImageController {

    private final ImageService imageService;

    @Autowired
    public ImageController(final ImageService imageService) {
        this.imageService = imageService;
    }

    @RequestMapping(path = "/session/{sessionId}", method = RequestMethod.POST)
    public ModelAndView addSessionImage(@PathVariable("sessionId") final long sessionId,
            @RequestParam("image") final MultipartFile image) {
        imageService.uploadSessionImage(sessionId, image);
        return new ModelAndView("redirect:/session/" + sessionId + "/events/");
    }

    // ResponseEntity<T> te permite basicamente devolver una custom HTTP response
    // vos le podes meter los headers que quieras, el content que quieras y el
    // status code que quieras.
    // aca la estoy usando con T = byte[] para agarrar la imagen que es un byte[]
    // si lo lees se explica solo mas o menos, al final yo te devuelvo una
    // responseEntity con el content (imageBytes), los headers y un httpStatus

    @RequestMapping(path = "/session/{sessionId}", method = RequestMethod.GET)
    public ResponseEntity<byte[]> getSessionImage(@PathVariable("sessionId") final long sessionId) {

        final byte[] imageBytes = imageService.getSessionImage(sessionId);
        if (imageBytes == null) {
            return ResponseEntity.notFound().build();
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_JPEG);
        return new ResponseEntity<>(imageBytes, headers, HttpStatus.OK);
    }

    @RequestMapping(path = "/profile/{userId}", method = RequestMethod.POST)
    public ModelAndView addUserImage(@PathVariable("userId") final UUID userId,
                                     @RequestParam("image") final MultipartFile image) {
        imageService.uploadUserImage(userId,image);
        return new ModelAndView("redirect:/profile/" + userId);
    }

    @RequestMapping(path = "/profile/{userId}", method = RequestMethod.GET)
    public ResponseEntity<byte[]> getUserImage(@PathVariable("userId") final UUID userId) {
        final byte[] imageBytes = imageService.getUserImage(userId);
        if (imageBytes == null) {
            return ResponseEntity.notFound().build();
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_JPEG);
        return new ResponseEntity<>(imageBytes, headers, HttpStatus.OK);
    }

    @RequestMapping(path = "/users/{userId}", method = RequestMethod.POST)
    public ModelAndView addUserProfileImage(@PathVariable("userId") final String userId,
            @RequestParam("image") final MultipartFile image) {
        try {
            UUID userUUID = UUID.fromString(userId);
            if (image.isEmpty()) {
                return new ModelAndView("redirect:/profile/" + userId);
            }
            imageService.uploadProfileImage(userUUID, image);
            return new ModelAndView("redirect:/profile/" + userId);
        } catch (IllegalArgumentException e) {
            return new ModelAndView("redirect:/profile/" + userId);
        }
    }

    @RequestMapping(path = "/users/{userId}", method = RequestMethod.GET)
    public ResponseEntity<byte[]> getUserProfileImage(@PathVariable("userId") final String userId) {
        try {
            UUID userUUID = UUID.fromString(userId);
            final byte[] imageBytes = imageService.getProfileImage(userUUID);
            if (imageBytes == null) {
                return ResponseEntity.notFound().build();
            }
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.IMAGE_JPEG);
            return new ResponseEntity<>(imageBytes, headers, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
