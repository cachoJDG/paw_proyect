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
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

@Component
public class PawUserDetailsService implements UserDetailsService {
    UserService us;

    @Autowired
    public PawUserDetailsService(final UserService us) {
        this.us = us;
    }

    @Override
    public UserDetails loadUserByUsername(final String s) throws UsernameNotFoundException {

        /// Estoy usando optional xq necesito que sean las authentication Exception, y no las que usamos siempre
        /// entonces la tengo que tirar desde aca
        final User user = us.findByUsernameOptional(s)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with mail: " + s));

        if(user.isGuest()){
            throw new UserIsGuestException("User is guest");
        }
        if(!user.isVerified()){
            throw new UserIsNotVerifiedException("User is not verified");
        }



        //esto tiene que ser cargado dinamicamente con la info de la database y el usuario
        //siempre aca va con ROLE_
        final Collection<? extends GrantedAuthority> authorities = Arrays.asList(
                new SimpleGrantedAuthority("ROLE_USER"),
                new SimpleGrantedAuthority("ROLE_ADMIN")
        );

        //el User de spring este, puede tomar mas parametros en el constructor si es necesario
        //cosas como
        //enabled, accountNotExpired, credentialsNotExpired, accountNonLocked
        return new PawAuthUser(s,user.getPassword(),authorities, user.getU_id());
    }
}
