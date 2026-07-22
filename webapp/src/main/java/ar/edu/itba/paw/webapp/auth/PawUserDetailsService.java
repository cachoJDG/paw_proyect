package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.interfaces.UserService;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.exception.UserIsGuestException;
import ar.edu.itba.paw.webapp.exception.UserIsNotVerifiedException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collection;

@Component
public class PawUserDetailsService implements UserDetailsService {
    UserService us;

    @Autowired
    public PawUserDetailsService(final UserService us) {
        this.us = us;
    }

    @Override
    public UserDetails loadUserByUsername(final String s) throws UsernameNotFoundException {
        final User user = us.findByUsernameOptional(s)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with mail: " + s));

        if(user.isGuest()){
            throw new UserIsGuestException("exception.user.is.guest");
        }
//        if(!user.isVerified()){
//            throw new UserIsNotVerifiedException("User is not verified");
//        }
        final Collection<? extends GrantedAuthority> authorities = Arrays.asList(
                new SimpleGrantedAuthority("ROLE_USER"),
                new SimpleGrantedAuthority("ROLE_ADMIN")
        );
        return new PawAuthUser(s,user.getPassword(),authorities, user.getuId());
    }
}
