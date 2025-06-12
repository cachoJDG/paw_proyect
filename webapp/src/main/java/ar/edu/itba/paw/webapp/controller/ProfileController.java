package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.EventsService;
import ar.edu.itba.paw.interfaces.RequestsService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.webapp.auth.PawAuthUser;
import ar.edu.itba.paw.webapp.form.user.PasswordForm;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.form.user.UserDetailsForm;
import ar.edu.itba.paw.webapp.utils.Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.*;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_PAGE_SIZE     = 8;

    private static final String DEFAULT_PAGE_SIZE_PARAM = "8";
    private static final String DEFAULT_PAGE_PARAM = "1";


    private final UserService userService;
    private final EventsService eventsService;
    private final RequestsService requestsService;
    private final SessionService sessionService;

    @Autowired
    public ProfileController(final UserService userService, EventsService eventsService, RequestsService requestsService, SessionService sessionService) {
        this.userService = userService;
        this.eventsService = eventsService;
        this.requestsService = requestsService;
        this.sessionService = sessionService;
    }


    /// TODO meti el logged user xq lo necesito pero no se si habia mejor forma de hacerlo
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public ModelAndView showProfile(
            @PathVariable UUID id,
            @RequestParam(value="pageUpcoming", defaultValue=DEFAULT_PAGE_PARAM) int pageUpcoming,
            @RequestParam(value="pagePast",     defaultValue=DEFAULT_PAGE_PARAM) int pagePast,
            @RequestParam(value="pageUploaded",     defaultValue=DEFAULT_PAGE_PARAM) int pageUploaded,
            @RequestParam(value="pageFriends", defaultValue=DEFAULT_PAGE_PARAM) int pageFriends,
            @RequestParam(value="pagePendingFriends", defaultValue=DEFAULT_PAGE_PARAM) int pagePendingFriends,
            @RequestParam(value="pageSentFriends", defaultValue=DEFAULT_PAGE_PARAM) int pageSentFriends,
            @RequestParam(value="pageSize",     defaultValue=DEFAULT_PAGE_SIZE_PARAM) int pageSize,
            @ModelAttribute("userDetailsForm") UserDetailsForm detailsForm,
            @ModelAttribute("passForm") PasswordForm pwdForm) {
        User user = userService.findUserById(id);

        pageSize = Math.min(pageSize, DEFAULT_PAGE_SIZE);

        ModelAndView mav = new ModelAndView("profile");
        mav.addObject("user", user);


        detailsForm.setFirstName(user.getFirstName());
        detailsForm.setLastName(user.getLastName());
        detailsForm.setLanguage(user.getuLanguage());



        Optional<PawAuthUser> maybeUser = Utils.getOptionalLoggedUser();



        /// TODO PREGUNTAR aca tengo el problema de que quiero las sesiones que esta unido el owner
        /// pero quiero buscar cuales de MIS amigos estan en esas sesiones.
        if(maybeUser.isPresent()) {
            boolean isOwner = maybeUser.get().getU_id().equals(id);
            if(!isOwner) {

                Map<Session, List<User>> ownerSessionsWithMyFriends =
                        sessionService.getJoinedSessionsByAUserWithCurrentUserFriends(
                                null, null, null, null, id,
                                maybeUser.get().getU_id(), true, false, false, false,
                                null, pageUpcoming, pageSize);

                mav.addObject("ownerSessionsWithMyFriends", ownerSessionsWithMyFriends);
                mav.addObject("ownerGroups", ownerSessionsWithMyFriends.keySet());
                mav.addObject("userSessions", sessionService.getUserSessionsIDs(maybeUser.get().getU_id()));
                mav.addObject("pendingSessionRequests", requestsService.getUserPendingSessionsIDs(maybeUser.get().getU_id()));

            }
            mav.addObject("isProfileOwner", isOwner);
        }
        else{
            mav.addObject("isProfileOwner", false);
        }



        mav.addObject("FootballEvents",userService.getFootballStatsByUserId(id).orElse(null));
        mav.addObject("TennisEvents",userService.getTennisStatsByUserId(id).orElse(null));
        mav.addObject("TotalSessions",userService.getNumberOfSessionsJoined(id));
        mav.addObject("TotalEvents",userService.getNumberOfEventsJoined(id));

        mav.addObject("upcomingEvents",
                eventsService.getUpcomingEventsByUserId(id, pageUpcoming, pageSize));
        mav.addObject("pastEvents",
                eventsService.getPastEventsByUserId(id, pagePast, pageSize));
        mav.addObject("uploadedEvents",
                eventsService.getUploadedEventsByUserId(id, pagePast, pageSize));

        mav.addObject("friendList", userService.getFriends(id, pageFriends, pageSize));
        mav.addObject("pendingFriendRequests", requestsService.getFriendRequests(id, pagePendingFriends, pageSize));
        mav.addObject("sentRequests", requestsService.getSentFriendRequests(id, pageSentFriends, pageSize));

        mav.addObject("currentPageUpcoming", pageUpcoming);
        mav.addObject("currentPagePast",     pagePast);
        mav.addObject("currentPageUploaded", pageUploaded);
        mav.addObject("currentPageFriends", pageFriends);
        mav.addObject("currentPagePendingFriends", pagePendingFriends);
        mav.addObject("currentPageSentFriends", pageSentFriends);
        mav.addObject("pageSize",            pageSize);

        return mav;
    }


    @RequestMapping(value = "/{id}/password", method = RequestMethod.POST)
    public ModelAndView changePassword(@PathVariable UUID id,
            @Valid @ModelAttribute("passForm") PasswordForm form,
            BindingResult errors, RedirectAttributes redirectAttributes, @ModelAttribute ("userDetailsForm") UserDetailsForm userDetailsForm) {

        if (errors.hasErrors()) {
            ModelAndView mav = showProfile(id,DEFAULT_PAGE, DEFAULT_PAGE,DEFAULT_PAGE,DEFAULT_PAGE, DEFAULT_PAGE, DEFAULT_PAGE ,DEFAULT_PAGE_SIZE,userDetailsForm,form);
            mav.addObject("org.springframework.validation.BindingResult.userForm", errors);
            mav.addObject("openPasswordModal", true);
            return mav;
        }

        if(userService.updatePasswordWithCheck(id, form.getPassword(),form.getOldPassword())){
            return new ModelAndView("redirect:/profile/" + id);
        }
        else{
            /// TODO esto te tendria que mostrar una alerta de que la contraseña actual no es correcta
            ModelAndView mav = showProfile(id,DEFAULT_PAGE, DEFAULT_PAGE,DEFAULT_PAGE,DEFAULT_PAGE,DEFAULT_PAGE,DEFAULT_PAGE, DEFAULT_PAGE_SIZE,userDetailsForm,form);
            mav.addObject("passwordFeedback", "wrongPassword");
            mav.addObject("openPasswordModal", true);
            return mav;
        }


    }

    @RequestMapping(value = "/{id}/details", method = RequestMethod.POST)
    public ModelAndView updateDetails(@PathVariable UUID id,
            @Valid @ModelAttribute("userDetailsForm") UserDetailsForm form, BindingResult errors,
            HttpServletRequest request, @ModelAttribute ("passForm") PasswordForm pwdForm, RedirectAttributes redirectAttributes) {

        if (errors.hasErrors()) {
            ModelAndView mav = showProfile(id,DEFAULT_PAGE,DEFAULT_PAGE,DEFAULT_PAGE,DEFAULT_PAGE,DEFAULT_PAGE, DEFAULT_PAGE,DEFAULT_PAGE_SIZE,form,pwdForm);
            mav.addObject("org.springframework.validation.BindingResult.userDetailsForm", errors);
            return mav;
        }
        userService.updateUserDetailsWithoutPassword(
                id,
                form.getFirstName(),
                form.getLastName(),
                form.getLanguage());

        if (form.getLanguage() != null) {
            Locale newLocale = Locale.forLanguageTag(form.getLanguage());
            changeUserLocale(newLocale, request);
        }

        return new ModelAndView("redirect:/profile/" + id);
    }

    private void changeUserLocale(Locale newLocale, HttpServletRequest request) {
        LocaleContextHolder.setLocale(newLocale);
        request.getSession().setAttribute(SessionLocaleResolver.LOCALE_SESSION_ATTRIBUTE_NAME, newLocale);
    }
}
