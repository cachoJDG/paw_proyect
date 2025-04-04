package ar.edu.itba.paw.webapp.controller;


import ar.edu.itba.paw.interfaces.ImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import java.io.File;

@Controller
@RequestMapping("/image")
public class ImageController {

    private final ImageService imageService;
    @Autowired
    public ImageController(final ImageService imageService) {
        this.imageService = imageService;
    }

    @RequestMapping(path = "/session/{sessionId}", method = RequestMethod.POST)
    public ModelAndView addSessionImage(@PathVariable("sessionId") final long sessionId,
                                        @RequestParam("image") final MultipartFile image) {
        System.out.println("CONTROLLER");
        imageService.uploadSessionImage(sessionId,image);
        return null;
    }

    @RequestMapping(path = "/session/{sessionId}", method = RequestMethod.GET)
    public File getSessionImage(@PathVariable("sessionId") final long sessionId) {
        return null;
//        final ModelAndView mav = new ModelAndView("image");
//        mav.addObject("image", imageService.getSessionImage(sessionId));
//        return mav;
    }
}
